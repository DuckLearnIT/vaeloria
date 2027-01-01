package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.rules.WorldRules;
import io.github.ducklearnit.vaeloria.story.Quests;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Luật chung của mọi thứ bay ra từ người chơi, dù là mũi tên hay phép. */
final class Shots {
    private Shots() {}

    static void fire(ServerPlayer player, String id, Element self, float power, float speed, float shake) {
        fire(player, id, self, power, speed, shake, 0);
    }

    /**
     * @param speed phần tốc độ bay, 1 là hết cỡ
     * @param shake độ lệch ngẫu nhiên
     * @param turn  lệch sang bên bao nhiêu độ
     */
    static void fire(ServerPlayer player, String id, Element self, float power, float speed, float shake, float turn) {
        CombatData.Shot shot = CombatData.SHOTS.get(id);
        Element element = "self".equals(shot.element()) ? self : Element.of(shot.element());
        // Ngắm vào đúng chỗ tâm màn hình chỉ tới, dù đạn bay ra từ thấp hơn mắt một chút.
        Vec3 look = player.getLookAngle().yRot((float) Math.toRadians(-turn)), eye = player.getEyePosition(), from = eye.add(look.scale(0.5)).add(0, -0.12, 0);
        Vec3 dir = eye.add(look.scale(24)).subtract(from);
        float force = power * (shot.power() > 0 ? shot.power() : 1);
        if (shot.look().equals("arrow")) {
            PlayerArrow.shoot(player, shot, element, force, speed >= 1, from, dir, shot.speed() * speed, shake);
        } else {
            SpellEntity.shoot(player, flight(shot, element, shot.speed() * speed), new SpellEntity.Impact() {
                @Override
                public boolean entity(LivingEntity target, Vec3 at) {
                    land(player, shot, element, force, true, target, at);
                    return shot.pierce();
                }

                @Override
                public void block(BlockPos pos, Vec3 at) {
                    hitBlock(player, shot, element, force, pos, at);
                }

                @Override
                public void end(Vec3 at) {
                    hitBlock(player, shot, element, force, BlockPos.containing(at), at);
                }
            }, from, dir, shake);
        }
        if (shot.sound() != null) {
            player.level().playSound(null, player.blockPosition(), SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse(shot.sound())), SoundSource.PLAYERS, 0.7f, 0.8f + speed * 0.5f);
        }
    }

    private static SpellEntity.Flight flight(CombatData.Shot shot, Element element, float speed) {
        return new SpellEntity.Flight(shot.look().equals("self") && element != null ? element.id() : shot.look(), shot.trail(), element, shot.size(), speed, shot.life(), shot.gravity(), 0, false);
    }

    /** Treo một hình để nhìn. */
    static void hang(ServerPlayer player, String id, Vec3 at, Vec3 drift, int life) {
        SpellEntity.hang(player, flight(CombatData.SHOTS.get(id), null, 0), at, drift, life);
    }

    /** Trúng một mục tiêu. {@code full} là phát đủ lực nên được Vân. */
    static boolean land(ServerPlayer player, CombatData.Shot shot, Element element, float power, boolean full, LivingEntity target, Vec3 at) {
        if (shot.burst() > 0) {
            Skills.burst(player, at, element, shot.burst(), Strike.of(power).poise(shot.poise()).element(element), shot.push());
            return true;
        }
        boolean weak = shot.weak() && at.y >= target.getEyeY() - Math.max(0.22, target.getBbHeight() * 0.12);
        Strike strike = Strike.of(power).poise(shot.poise() * (weak ? 1.7f : 1)).element(element).weak(weak).van(full ? PlayerCombat.rangedVan(player, target, 8) : 0);
        if (!strike.hit(player, target, shot.push())) {
            return false;
        }
        if (shot.mend() > 0) {
            Care.heal(player, player, shot.mend());
            Care.party(player.serverLevel(), player.position(), 9).stream().filter(p -> p != player)
                    .min(java.util.Comparator.comparingDouble(p -> p.getHealth() / p.getMaxHealth())).ifPresent(p -> Care.heal(player, p, shot.mend() * 1.5));
        }
        return true;
    }

    static void hitBlock(ServerPlayer player, CombatData.Shot shot, Element element, float power, BlockPos pos, Vec3 at) {
        if (WorldRules.dummy(player.level(), pos)) {
            WorldRules.struckDummy(player, pos);
            if (element != null) {
                Quests.event(player, "element", element.id());
            }
        }
        if (shot.burst() > 0) {
            Skills.burst(player, at, element, shot.burst(), Strike.of(power).poise(shot.poise()).element(element), shot.push());
        }
    }
}
