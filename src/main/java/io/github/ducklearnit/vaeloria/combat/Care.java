package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;

/** Hồi máu và gỡ trạng thái xấu cho người chơi. */
public final class Care {
    private Care() {}

    /** Người thi triển và mọi đồng đội còn sống trong bán kính. */
    public static List<ServerPlayer> party(ServerLevel level, Vec3 at, double radius) {
        return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.position().distanceToSqr(at) <= radius * radius);
    }

    /** @param part phần của máu tối đa; nội tại "heal" làm hồi mạnh hơn */
    public static void heal(ServerPlayer healer, ServerPlayer target, double part) {
        double wanted = target.getMaxHealth() * part * Training.trait(healer, "heal", 1);
        float given = (float) Math.min(wanted, target.getMaxHealth() - target.getHealth());
        if (given < 0.5f) {
            return;
        }
        target.heal(given);
        io.github.ducklearnit.vaeloria.magic.Fx.at(target.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.PUFF, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, target.position().add(0, 1, 0), 0.8);
        VaeloriaNetwork.sendNear(target, new VaeloriaNetwork.Effect("heal", target.getId(), given));
        Quests.event(healer, "heal", "any", Math.round(given));
    }

    public static void cleanse(ServerPlayer target) {
        for (MobEffect effect : target.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(e -> e.getCategory() == MobEffectCategory.HARMFUL).toList()) {
            target.removeEffect(effect);
        }
        target.clearFire();
        target.setTicksFrozen(0);
    }
}
