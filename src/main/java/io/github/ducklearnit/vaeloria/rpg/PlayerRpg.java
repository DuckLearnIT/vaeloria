package io.github.ducklearnit.vaeloria.rpg;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Gắn {@link RpgData} vào người chơi, lưu cùng người chơi và gửi về máy khách mỗi khi đổi. */
public final class PlayerRpg implements ICapabilitySerializable<CompoundTag> {
    private static final Capability<PlayerRpg> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    /**
     * Không gọi invalidate cho ô này: lệnh đó không đảo ngược được, còn {@link Events#onClone}
     * vẫn phải đọc nó sau khi người chơi chết. Forge đã tự chặn việc đọc từ người chơi đã bị xóa.
     */
    private final LazyOptional<PlayerRpg> self = LazyOptional.of(() -> this);
    private final RpgData data = new RpgData();

    private PlayerRpg() {}

    public static RpgData get(Player player) {
        return player.getCapability(CAPABILITY).map(holder -> holder.data).orElseGet(RpgData::new);
    }

    /** Gửi lại dữ liệu và chỉnh máu tối đa. Gọi sau mỗi lần sửa {@link RpgData}. */
    public static void changed(ServerPlayer player) {
        RpgData data = get(player);
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getBaseValue() != Balance.health(data.level)) {
            health.setBaseValue(Balance.health(data.level));
        }
        VaeloriaNetwork.sendData(player, data);
    }

    public static void addXp(ServerPlayer player, int amount) {
        RpgData data = get(player);
        int gained = data.addXp(amount);
        changed(player);
        if (gained > 0) {
            player.setHealth(player.getMaxHealth());
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 0.8f);
            VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.level", data.level), Component.translatable("toast.vaeloria.level.detail", Balance.health(data.level)));
        }
    }

    public static void addCopper(ServerPlayer player, int amount) {
        get(player).copper = Math.max(0, get(player).copper + amount);
        changed(player);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        return CAPABILITY.orEmpty(capability, self);
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.save();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        data.load(tag);
    }

    @Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {}

        @SubscribeEvent
        public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
            event.register(PlayerRpg.class);
        }
    }

    @Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void onAttach(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                event.addCapability(Vaeloria.id("progress"), new PlayerRpg());
            }
        }

        /** Khi hồi sinh game tạo người chơi mới, nên phải chép tiến trình sang. */
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onClone(PlayerEvent.Clone event) {
            event.getOriginal().reviveCaps();
            CompoundTag old = get(event.getOriginal()).save();
            event.getOriginal().invalidateCaps();
            get(event.getEntity()).load(old);
        }

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                boolean fresh = player.getMaxHealth() < 100;
                changed(player);
                if (fresh) {
                    player.setHealth(player.getMaxHealth());
                }
            }
        }

        @SubscribeEvent
        public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                changed(player);
                player.setHealth(player.getMaxHealth());
            }
        }

        @SubscribeEvent
        public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                changed(player);
            }
        }
    }
}
