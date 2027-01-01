package io.github.ducklearnit.vaeloria.city;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.item.LoreItem;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Trade;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Ba cổ vật của Aurelia mà Học Viện Mạch Thuật phục chế được. Mang theo người là có tác dụng, chỉ món đầu tiên trong túi được tính. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Relics {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Vaeloria.MOD_ID);
    static final RegistryObject<Item> EMBER = relic("ember_charm");
    static final RegistryObject<Item> RING = relic("river_ring");
    static final RegistryObject<Item> FEATHER = relic("north_feather");

    private record Work(RegistryObject<Item> item, int copper, String effect, List<String> cost) {}

    private static final List<Work> WORKS = List.of(
            new Work(EMBER, 120, "Món ăn hồi thêm 8% máu", List.of("vaeloria:maple_resin*8", "vaeloria:solbrook_iron*6", "vaeloria:moss_bone*4")),
            new Work(RING, 180, "Gần nước thì hồi Thể lực nhanh hơn 15%", List.of("vaeloria:whitestone_ingot*4", "vaeloria:crawler_shell*8", "vaeloria:mist_sac*1")),
            new Work(FEATHER, 220, "Né đỡ tốn Thể lực hơn 10%", List.of("vaeloria:iron_feather*2", "vaeloria:reed_fiber*10", "vaeloria:maple_resin*4")));

    private Relics() {}

    private static RegistryObject<Item> relic(String id) {
        return ITEMS.register(id, () -> new LoreItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private static boolean carries(Player player, RegistryObject<Item> relic) {
        for (ItemStack stack : player.getInventory().items) {
            for (Work work : WORKS) {
                if (stack.is(work.item.get())) {
                    return work.item == relic;
                }
            }
        }
        return false;
    }

    static void open(ServerPlayer player) {
        Board.open(player, "Bàn phục chế cổ vật", (p, tiles) -> {
            for (int i = 0; i < WORKS.size(); i++) {
                Work work = WORKS.get(i);
                ItemStack icon = new ItemStack(work.item.get());
                boolean can = PlayerRpg.get(p).copper >= work.copper && Trade.has(p, work.cost);
                String cost = work.cost.stream().map(Quests::parse).map(s -> s.getCount() + " " + s.getHoverName().getString()).collect(Collectors.joining(", "));
                tiles.put(11 + i * 2, new Board.Tile(Board.icon(icon, icon.getHoverName().getString(), ChatFormatting.AQUA, work.effect, "Cần: " + cost, "Công: " + work.copper + " đồng",
                        can ? "Bấm để làm" : "Chưa đủ đồ"), !can ? null : q -> {
                    if (Trade.has(q, work.cost) && City.pay(q, work.copper)) {
                        work.cost.forEach(entry -> Quests.takeItem(q, entry));
                        ItemStack made = new ItemStack(work.item.get());
                        if (!q.getInventory().add(made)) {
                            q.drop(made, false);
                        }
                        q.level().playSound(null, q.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1, 1);
                        City.toast(q, "Phục chế xong", work.item.get().getDescription().getString());
                        Quests.event(q, "relic", "any");
                    }
                }));
            }
        });
    }

    // ---- tác dụng

    @SubscribeEvent
    public static void onEat(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getItem().isEdible() && carries(player, EMBER)) {
            player.heal(player.getMaxHealth() * 0.08f);
        }
    }

    private static final String SAFE = "vaeloria_relic_safe";

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        PlayerCombat.State state = PlayerCombat.state(player);
        int before = player.getPersistentData().getInt(SAFE);
        if (state.safeUntil != before) { // vừa né
            player.getPersistentData().putInt(SAFE, state.safeUntil);
            if (state.safeUntil > before && carries(player, FEATHER)) {
                state.stamina = Math.min(PlayerCombat.MAX_STAMINA, state.stamina + 2);
            }
        }
        if (player.tickCount % 10 == 0 && state.stamina < PlayerCombat.MAX_STAMINA && carries(player, RING) && nearWater(player)) {
            state.stamina = Math.min(PlayerCombat.MAX_STAMINA, state.stamina + 2.25f);
        }
    }

    private static boolean nearWater(Player player) {
        BlockPos at = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-5, -3, -5), at.offset(5, 1, 5))) {
            if ((pos.getX() + pos.getZ()) % 2 == 0 && player.level().getFluidState(pos).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }
}
