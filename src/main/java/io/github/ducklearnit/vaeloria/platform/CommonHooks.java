package io.github.ducklearnit.vaeloria.platform;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Nối sự kiện của Fabric API vào {@link EventBus}. Chỗ nào Fabric API không có thì mixin gọi thẳng. */
public final class CommonHooks {
    private CommonHooks() {}

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> EventBus.post(new ServerStoppedEvent(server)));
        ServerTickEvents.START_SERVER_TICK.register(server -> EventBus.post(new TickEvent.ServerTickEvent(TickEvent.Phase.START, server)));
        ServerTickEvents.END_SERVER_TICK.register(server -> EventBus.post(new TickEvent.ServerTickEvent(TickEvent.Phase.END, server)));
        ServerTickEvents.START_WORLD_TICK.register(level -> EventBus.post(new TickEvent.LevelTickEvent(TickEvent.Phase.START, level)));
        ServerTickEvents.END_WORLD_TICK.register(level -> EventBus.post(new TickEvent.LevelTickEvent(TickEvent.Phase.END, level)));
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> EventBus.post(new ChunkLoadEvent(level, chunk.getPos())));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, from, to) -> EventBus.post(new PlayerEvent.PlayerChangedDimensionEvent(player)));
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> EventBus.post(new RegisterCommandsEvent(dispatcher)));
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> !EventBus.post(new BlockEvent.BreakEvent(level, pos, player)).isCanceled());
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> answer(EventBus.post(new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos()))));
        UseItemCallback.EVENT.register((player, level, hand) -> new InteractionResultHolder<>(answer(EventBus.post(new PlayerInteractEvent.RightClickItem(player, hand))), player.getItemInHand(hand)));
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> answer(EventBus.post(new PlayerInteractEvent.EntityInteract(player, hand, entity))));
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                EventBus.post(new PlayerInteractEvent.LeftClickBlock(player, pos)).isCanceled() ? InteractionResult.SUCCESS : InteractionResult.PASS); // SUCCESS để máy khách vẫn báo cú đánh về máy chủ
    }

    private static InteractionResult answer(PlayerInteractEvent event) {
        return event.isCanceled() ? event.getCancellationResult() : InteractionResult.PASS;
    }

    /** Sát thương sau khi các hàm nhận {@link LivingHurtEvent} đã sửa; 0 là không đau. */
    public static float hurt(LivingEntity entity, DamageSource source, float amount) {
        LivingHurtEvent event = EventBus.post(new LivingHurtEvent(entity, source, amount));
        return event.isCanceled() ? 0 : event.getAmount();
    }

    public static float damage(LivingEntity entity, DamageSource source, float amount) {
        LivingDamageEvent event = EventBus.post(new LivingDamageEvent(entity, source, amount));
        return event.isCanceled() ? 0 : event.getAmount();
    }
}
