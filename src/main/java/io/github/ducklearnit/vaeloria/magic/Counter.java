package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.combat.Skills;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Phá phép: quái pháp sư cũng phải vẽ. Vẽ xong nét khắc hệ trước nó thì phép của nó tan. */
public final class Counter {
    private static final String COUNT = "pha_phep";
    private static final double RANGE = 18;
    private static final float BACK = 10;

    private Counter() {}

    /** Ghi lại khi chạy thử, bình thường không in gì. */
    private static void note(String text) {
        if (Boolean.getBoolean("vaeloria.meter")) {
            com.mojang.logging.LogUtils.getLogger().info("KHAC {}", text);
        }
    }

    /** Hệ khắc được hệ này trong vòng ba hệ gốc. */
    public static Element answer(Element drawn) {
        for (Element element : Element.values()) {
            if (element.against(drawn) > 1) {
                return element;
            }
        }
        return null;
    }

    /** Vài lần đầu thì nhắc pháp sư nên vẽ gì, quen rồi thì thôi. */
    public static void warn(RpgMob mob) {
        if (mob.drawing() != null) {
            note("VE " + mob.drawing().id());
        }
        if (mob.getTarget() instanceof ServerPlayer player && mob.drawing() != null) {
            RpgData data = PlayerRpg.get(player);
            if (Magic.canDraw(data, Magic.staff(player)) && data.mastery.getOrDefault(COUNT, 0) < 3) {
                player.displayClientMessage(Component.literal("Nó đang vẽ nét " + mob.drawing().title + "! Vẽ nét " + answer(mob.drawing()).title + " trước khi nó xong thì phép tan."), true);
            }
        }
    }

    /** @return true nếu nét vừa vẽ phá được phép của một con quái trước mặt */
    static boolean answer(ServerPlayer player, Glyph glyph, Magic.State state) {
        Element mine = Element.of(glyph.id());
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        RpgMob best = null;
        double closest = 0.55;
        for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(RANGE))) {
            Element drawn = mob.drawing();
            double facing = mob.position().add(0, mob.getBbHeight() * 0.6, 0).subtract(eye).normalize().dot(look);
            if (drawn != null && mob.distanceTo(player) < 5) {
                facing += 0.35; // đứng sát thì nó dễ lọt ra rìa tầm nhìn
            }
            if (drawn != null && mine.against(drawn) > 1 && facing > closest && player.hasLineOfSight(mob)) {
                best = mob;
                closest = facing;
            }
        }
        if (best == null) {
            return false;
        }
        Element drawn = best.drawing();
        best.unravel();
        note("PHA " + drawn.id() + " bang " + mine.id());
        state.mana += BACK;
        PlayerRpg.get(player).mastery.merge(COUNT, 1, Integer::sum);
        player.displayClientMessage(Component.literal(mine.title + " khắc " + drawn.title + ", phép của nó tan rồi!"), true);
        Vec3 at = best.position().add(0, best.getBbHeight() * 0.75, 0);
        Fx.at(player.serverLevel(), Fx.Kind.CLASH, mine, drawn, at, 1);
        PlayerCombat.sound(player, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2f, 0.7f);
        PlayerCombat.sound(player, SoundEvents.SHIELD_BREAK, 0.6f, 1.5f);
        Quests.event(player, "counter", drawn.id());
        return true;
    }
}
