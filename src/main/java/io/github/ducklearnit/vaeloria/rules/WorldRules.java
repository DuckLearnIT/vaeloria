package io.github.ducklearnit.vaeloria.rules;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.world.BakedWorld;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Luật thay cho game gốc: công trình không phá được, không có đói, máu tự hồi khi yên ổn. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class WorldRules {
    private static final int CALM = 160;

    private WorldRules() {}

    /** Trong khu dân cư, gần khối của công trình dựng sẵn, hoặc trên rào chắn giữa các vùng. */
    public static boolean locked(BlockPos pos) {
        WorldMap map = WorldMap.get();
        if (map.townAt(pos.getX(), pos.getZ(), 26) != null || map.barrier(pos.getX(), pos.getZ())) {
            return true;
        }
        for (int dx = -2; dx <= 2; dx += 2) {
            for (int dz = -2; dz <= 2; dz += 2) {
                if (BakedWorld.built(pos.getX() + dx, pos.getZ() + dz)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean guarded(LevelAccessor level, Entity who, BlockPos pos) {
        boolean free = who instanceof Player player && player.isCreative() && player.hasPermissions(2);
        return !free && level instanceof net.minecraft.world.level.Level world && world.dimension() == net.minecraft.world.level.Level.OVERWORLD && locked(pos);
    }

    private static void tell(Entity who) {
        if (who instanceof ServerPlayer player && io.github.ducklearnit.vaeloria.combat.Blade.held(player) == null && io.github.ducklearnit.vaeloria.combat.Hunt.held(player) == null && io.github.ducklearnit.vaeloria.combat.Bulwark.held(player) == null) { // vung kiếm trúng tường thì không phải đang đào
            player.displayClientMessage(Component.translatable("rule.vaeloria.locked"), true);
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (guarded(event.getLevel(), event.getPlayer(), event.getPos())) {
            event.setCanceled(true);
            tell(event.getPlayer());
        }
    }

    /** Chạy ở cả hai phía để khối trong làng không hiện vết nứt khi bị đập. */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        event.getPosition().filter(pos -> guarded(event.getEntity().level(), event.getEntity(), pos)).ifPresent(pos -> {
            event.setCanceled(true);
            if (event.getEntity().tickCount % 20 == 0) {
                tell(event.getEntity());
            }
        });
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        Block placed = event.getPlacedBlock().getBlock();
        if (guarded(event.getLevel(), event.getEntity(), event.getPos()) && placed != Blocks.TORCH && placed != Blocks.WALL_TORCH) {
            event.setCanceled(true);
            tell(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onTool(BlockEvent.BlockToolModificationEvent event) {
        if (event.getPlayer() != null && guarded(event.getLevel(), event.getPlayer(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (guarded(event.getLevel(), null, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        event.getAffectedBlocks().removeIf(WorldRules::locked);
    }

    @SubscribeEvent
    public static void onPiston(PistonEvent.Pre event) {
        if (guarded(event.getLevel(), null, event.getPos().relative(event.getDirection(), 2))) {
            event.setCanceled(true);
        }
    }

    /** Xô, bật lửa và chậu hoa đi vòng qua sự kiện đặt khối nên phải chặn ở đây. */
    @SubscribeEvent
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        var item = event.getItemStack().getItem();
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if ((state.is(BlockTags.ANVIL) || state.is(Blocks.SMITHING_TABLE)) && !event.getEntity().isSecondaryUseActive()) {
            // Đe nào cũng mở lò rèn của mod, vì đồ của mod không sửa bằng đe gốc.
            if (event.getEntity() instanceof ServerPlayer player && event.getHand() == InteractionHand.MAIN_HAND) {
                VaeloriaNetwork.send(player, new VaeloriaNetwork.Open("forge", ""));
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
            return;
        }
        boolean risky = item instanceof BucketItem || item instanceof FlintAndSteelItem || item instanceof HoeItem || item instanceof AxeItem || item instanceof ShovelItem
                || state.getBlock() instanceof FlowerPotBlock || state.is(Blocks.CAKE) || refit(state, event.getItemStack());
        if (risky && guarded(event.getLevel(), event.getEntity(), event.getPos())) {
            event.setUseItem(Event.Result.DENY);
            event.setUseBlock(Event.Result.DENY);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    /** Bàn ghế của Handcrafted cho thay mặt bàn, đệm và kiểu dáng bằng món đang cầm, nên trong làng chỉ dùng được bằng tay không hoặc vũ khí. */
    private static boolean refit(BlockState state, net.minecraft.world.item.ItemStack held) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("handcrafted")
                && (held.getItem() instanceof net.minecraft.world.item.BlockItem || net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem()).getNamespace().equals("handcrafted"));
    }

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getItemStack().getItem() instanceof BucketItem && guarded(event.getLevel(), event.getEntity(), event.getEntity().blockPosition())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    private static boolean decor(Entity target) {
        return (target instanceof HangingEntity || target instanceof ArmorStand) && target.getTags().contains(io.github.ducklearnit.vaeloria.world.BakedFeature.TAG);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (decor(event.getTarget()) && guarded(event.getEntity().level(), event.getEntity(), event.getTarget().blockPosition())) {
            event.setCanceled(true);
        }
    }

    /** Chém hình nhân tập: khối không vỡ, chỉ tính nhịp cho bài học và rơi vài cọng rơm. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public static void onDummy(PlayerInteractEvent.LeftClickBlock event) {
        if (!dummy(event.getLevel(), event.getPos())) {
            return;
        }
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            var style = PlayerCombat.style(player);
            if (style == null || style.melee()) {
                struckDummy(player, event.getPos());
            }
        }
    }

    public static boolean dummy(net.minecraft.world.level.Level level, BlockPos pos) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath().equals("training_dummy");
    }

    /** Một đòn trúng hình nhân tập, sự kiện mang mã nhánh vũ khí đang cầm. */
    public static void struckDummy(ServerPlayer player, BlockPos pos) {
        if (dummy(player.level(), pos)) {
            player.level().playSound(null, pos, net.minecraft.sounds.SoundEvents.ARMOR_STAND_HIT, net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.9f);
            player.serverLevel().sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.HAY_BLOCK.defaultBlockState()),
                    pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 12, 0.2, 0.3, 0.2, 0.05);
            io.github.ducklearnit.vaeloria.story.Quests.event(player, "hit", "dummy");
            io.github.ducklearnit.vaeloria.story.Quests.event(player, "hit", "dummy_" + (player.getMainHandItem().getItem() instanceof io.github.ducklearnit.vaeloria.item.GearItem gear && gear.weapon() ? gear.styleId() : "hand"));
        }
    }

    @SubscribeEvent
    public static void onTouch(PlayerInteractEvent.EntityInteractSpecific event) {
        if (decor(event.getTarget()) && guarded(event.getLevel(), event.getEntity(), event.getTarget().blockPosition())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTouch(PlayerInteractEvent.EntityInteract event) {
        if (decor(event.getTarget()) && guarded(event.getLevel(), event.getEntity(), event.getTarget().blockPosition())) {
            event.setCanceled(true);
        }
    }

    /** Thanh đói đứng yên ở mức vẫn chạy nhanh và vẫn ăn được nhưng không tự hồi máu kiểu gốc. */
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 10 != 0) {
            return;
        }
        player.getFoodData().setFoodLevel(17);
        player.getFoodData().setSaturation(0);
        player.getFoodData().setExhaustion(0);
        if (player.tickCount - player.getLastHurtByMobTimestamp() > CALM && player.hurtTime == 0 && !PlayerCombat.fighting(player) && player.getHealth() < player.getMaxHealth()) {
            player.heal(player.getMaxHealth() * 0.01f);
        }
    }

    /** Thế giới mới mở đầu ở cổng làng Solbrook, giữ đồ khi chết. */
    @SubscribeEvent
    public static void onSpawn(LevelEvent.CreateSpawnPosition event) {
        double[] start = NpcData.anchor("start");
        if (event.getLevel() instanceof ServerLevel level && start != null) {
            level.setDefaultSpawnPos(BlockPos.containing(start[0], start[1], start[2]), (float) start[3]);
            GameRules rules = level.getGameRules();
            rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true, level.getServer());
            rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0, level.getServer());
            rules.getRule(GameRules.RULE_MOBGRIEFING).set(false, level.getServer());
            rules.getRule(GameRules.RULE_DO_PATROL_SPAWNING).set(false, level.getServer());
            rules.getRule(GameRules.RULE_DO_TRADER_SPAWNING).set(false, level.getServer());
            rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, level.getServer());
            rules.getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false, level.getServer());
            event.setCanceled(true);
        }
    }
}
