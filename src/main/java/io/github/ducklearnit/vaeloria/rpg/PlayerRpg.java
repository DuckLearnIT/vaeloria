package io.github.ducklearnit.vaeloria.rpg;

import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.platform.EventPriority;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/** {@link RpgData} gắn trên người chơi, lưu cùng người chơi và gửi về máy khách mỗi khi đổi. */
public final class PlayerRpg {
    private static final String KEY = "vaeloria:progress";
    /** Chỗ bản Forge 1.20.1 từng cất tiến trình. */
    private static final String OLD = "ForgeCaps";

    /** Mixin của người chơi cài cái này. */
    public interface Holder {
        RpgData vaeloria$data();
    }

    private PlayerRpg() {}

    public static RpgData get(Player player) {
        return ((Holder) player).vaeloria$data();
    }

    public static void save(Player player, CompoundTag tag) {
        tag.put(KEY, get(player).save());
    }

    public static void load(Player player, CompoundTag tag) {
        if (tag.contains(KEY, Tag.TAG_COMPOUND)) {
            get(player).load(tag.getCompound(KEY));
        } else if (tag.getCompound(OLD).contains(KEY, Tag.TAG_COMPOUND)) {
            get(player).load(tag.getCompound(OLD).getCompound(KEY));
        }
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

    public static final class Events {
        private Events() {}

        /** Khi hồi sinh game tạo người chơi mới, nên phải chép tiến trình sang. */
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onClone(PlayerEvent.Clone event) {
            get(event.getEntity()).load(get(event.getOriginal()).save());
        }

        /** Chạy trước các phần khác, vì chúng gọi {@link #changed} làm máu tối đa tăng trước khi kịp biết đây là người mới. */
        @SubscribeEvent(priority = EventPriority.HIGH)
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
