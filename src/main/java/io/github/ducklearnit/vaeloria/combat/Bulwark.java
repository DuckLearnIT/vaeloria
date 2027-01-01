package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.item.RpgWeaponBase;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.mob.BoltEntity;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lối đánh của Tiên Phong: bốn thế chân lúc đỡ, lực dồn lại từ đòn chặn được, rồi xả ra theo từng loại vũ khí. Số liệu ở holds.json. */
@Mod.EventBusSubscriber(modid = io.github.ducklearnit.vaeloria.Vaeloria.MOD_ID)
public final class Bulwark {
    /** GUARD, DROP: giữ và thả chuột phải. LEAN: phím đi đang giữ. PRESS, RELEASE: chuột trái, RELEASE kèm số tick đã giữ. */
    public enum Act { GUARD, DROP, LEAN, PRESS, RELEASE }

    public static final String HAMMER = "khien_bua";
    public static final String TOWER = "khien_giao";
    public static final String FIST = "gang_sat";
    public static final String FLAIL = "xich_chuy";
    public static final String AXE = "riu_chien";
    /** Phím đi đang giữ: đứng yên, tiến, lùi, trái, phải. */
    public static final int STILL = 0;
    public static final int AHEAD = 1;
    public static final int BACK = 2;
    public static final int LEFT = 3;
    public static final int RIGHT = 4;
    public static final float FULL = 5;
    private static final int STUDY = 3;
    private static final int SIDE_ARTS = 3;
    private static final int WINDOW = 5;
    private static final int WARM = 90;

    /** Việc báo cho máy khách diễn, xem {@link VaeloriaNetwork.Stand}. */
    public enum Show { GUARD, DROP, SWING, CHARGE, HEAVY, BASH, THROW, CATCH, GRAB, TOSS, SPIN, STOP, ROAR, JOLT, LOAD, ART, BROKEN, SLAM, SWEEP, ROOT }

    public static final class State {
        int guardAt = -1;
        int lean;
        int leanAt;
        public float load;
        int loadAt;
        int pressAt = -1;
        int place;
        int placeUntil;
        int readyAt;
        int brokenUntil;
        int dodgedAt = -100;
        boolean lunged;
        int ranAt = -100;
        int stillSince;
        int hotUntil;
        int moveUntil;
        float last;
        Vec3 step = Vec3.ZERO;
        Vec3 was;
        RpgMob grabbed;
        int grabAt;
        int whirlUntil;
        int spinAt = -1;
        int turned = 1;
        int fireUntil;
        Vec3 flung;
        int flungUntil;
        int mountainUntil;
        int bloodUntil;
        boolean blooded;
        float bled;
        int bledAt;
        final Map<String, Integer> rest = new HashMap<>();
        int sent = -1;
    }

    private record Wall(ServerLevel level, ServerPlayer by, Vec3 at, Vec3 out, double half, long until) {
        /** Lệch sang bên nào của tường, dương là phía quái. */
        double side(Vec3 p) {
            return p.subtract(at).dot(out);
        }

        boolean spans(Vec3 p, double more) {
            return Math.abs(p.subtract(at).dot(new Vec3(-out.z, 0, out.x))) < half + more && p.y > at.y - 1.5 && p.y < at.y + 3.2;
        }

        boolean cuts(Vec3 from, Vec3 to) {
            double a = side(from), b = side(to);
            return a * b < 0 && spans(from.lerp(to, a / (a - b)), 0.2);
        }
    }

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();
    private static final List<Wall> WALLS = new ArrayList<>();

    private Bulwark() {}

    public static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    public static boolean is(String style) {
        CombatData.Style s = style == null ? null : CombatData.STYLES.get(style);
        return s != null && s.kind().equals("hold");
    }

    /** @return mã vũ khí Tiên Phong đang cầm, null nếu không phải */
    public static String held(Player player) {
        return player.getMainHandItem().getItem() instanceof RpgWeaponBase weapon && is(weapon.styleId()) ? weapon.styleId() : null;
    }

    /** Loại vũ khí có khiên hay giáp tay, đỡ nhiều thì móp. */
    public static boolean dents(String style) {
        return is(style);
    }

    private static boolean guest(RpgData data, String style) {
        return data.flags.contains(Blade.YARD) && (FIST.equals(style) || FLAIL.equals(style) || AXE.equals(style));
    }

    public static boolean guarding(Player player) {
        return held(player) != null && state(player).guardAt >= 0;
    }

    /** Đang gồng hay thủ thì đòn không xô đi được. */
    static boolean rooted(Player player) {
        State s = state(player);
        return held(player) != null && (s.guardAt >= 0 && s.lean != BACK || player.tickCount < s.mountainUntil || player.tickCount < s.bloodUntil);
    }

    // ---- chiêu đã biết

    public static Set<String> usable(RpgData data, String style) {
        Set<String> known = new HashSet<>();
        List<Art> arts = Art.of(style);
        for (int i = 0; i < arts.size(); i++) {
            if (guest(data, style) || data.arts.containsKey(arts.get(i).id()) && allowed(data, style, i)) {
                known.add(arts.get(i).id());
            }
        }
        return known;
    }

    private static boolean allowed(RpgData data, String style, int index) {
        Training.Rank rank = Training.rank(data, CombatData.STYLES.get(style));
        return rank == Training.Rank.MAIN || rank == Training.Rank.SIDE && index < SIDE_ARTS;
    }

    private static Art art(String id) {
        return Art.ALL.get(id);
    }

    /** Biết chiêu này rồi thì dùng được; chưa biết mà gặp đúng tình huống vài lần thì tự ngộ ra. */
    private static boolean knows(ServerPlayer player, String id) {
        RpgData data = PlayerRpg.get(player);
        Art art = art(id);
        if (usable(data, art.style()).contains(id)) {
            return true;
        }
        if (!data.arts.containsKey(id) && allowed(data, art.style(), Art.of(art.style()).indexOf(art)) && data.studies.merge("hold:" + id, 1, Integer::sum) >= STUDY) {
            Blade.learn(player, art, "Làm mãi rồi người tự nhớ.");
        }
        return false;
    }

    /** Ra được chiêu này không: đã biết, hết nghỉ và đủ lực. Ra được thì trừ lực luôn. */
    private static boolean art(ServerPlayer player, State s, String id) {
        Art art = art(id);
        if (player.tickCount < s.rest.getOrDefault(id, 0) || !knows(player, id)) {
            return false;
        }
        float load = art.arg("load", 0);
        if (s.load < load) {
            return false;
        }
        s.load -= load;
        if (art.args().containsKey("rest")) {
            s.rest.put(id, player.tickCount + art.ticks("rest", 0));
        }
        Blade.practise(player, art);
        Quests.event(player, "skill", id);
        show(player, Show.ART, new ArrayList<>(Art.ALL.keySet()).indexOf(id));
        sync(player, s);
        return true;
    }

    private static float skilled(ServerPlayer player, String id) {
        return art(id).arg("power", 1) * (1 + 0.02f * Blade.rank(player, art(id)));
    }

    /** Hệ số cân bằng giữa năm loại, chỉnh theo số đo của Guarder. */
    private static float tune(String style) {
        return switch (style) {
            case TOWER -> 1.1f;
            case FIST -> 1.05f;
            case FLAIL -> 0.62f;
            case AXE -> 0.72f;
            default -> 1;
        };
    }

    /** Nhát thường của mỗi loại. */
    private static float base(String style) {
        return switch (style) {
            case TOWER -> 0.95f;
            case FIST -> 0.62f;
            case FLAIL -> 0.9f;
            case AXE -> 1.15f;
            default -> 1.05f;
        };
    }

    public static int beat(Player player, String style) {
        float beat = switch (style) {
            case FIST -> 8;
            case FLAIL -> 15;
            case TOWER -> 13;
            case AXE -> 15 * (1 - 0.3f * (1 - player.getHealth() / player.getMaxHealth())) * (player.tickCount < state(player).bloodUntil ? 1 - art("mau_nong").arg("fast", 0.25f) : 1);
            default -> 14;
        };
        return Math.round(beat);
    }

    private static float force(ServerPlayer player, String style) {
        return base(style) * tune(style) * Edge.factor(player.getMainHandItem()) * Training.power(player, CombatData.STYLES.get(style));
    }

    private static float reach(String style) {
        return CombatData.STYLES.get(style).reach() + 0.3f;
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        PlayerCombat.sound(player, sound, volume, pitch);
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    private static void show(ServerPlayer player, Show what, int value) {
        VaeloriaNetwork.sendNear(player, new VaeloriaNetwork.Stand(player.getId(), (byte) what.ordinal(), value));
    }

    private static void sync(ServerPlayer player, State s) {
        int now = Math.round(s.load * 10);
        if (now != s.sent) {
            s.sent = now;
            show(player, Show.LOAD, now);
        }
    }

    /** Dồn thêm lực. Nghề chính và tay quen thì giữ được lâu hơn. */
    private static void gain(ServerPlayer player, State s, float amount) {
        int before = (int) s.load;
        s.load = Math.min(FULL, s.load + amount);
        s.loadAt = player.tickCount;
        if ((int) s.load > before) {
            sound(player, SoundEvents.ANVIL_LAND, 0.16f, 0.8f + 0.18f * s.load);
        }
        sync(player, s);
    }

    private static int mastery(Player player, String style) {
        return Math.min(4, PlayerRpg.get(player).mastery.getOrDefault(style, 0) / 120);
    }

    // ---- việc tay

    public static void act(ServerPlayer player, Act act, int value) {
        String style = held(player);
        if (style == null || player.isSpectator() || player.isPassenger()) {
            return;
        }
        State s = state(player);
        int now = player.tickCount;
        switch (act) {
            case LEAN -> {
                int lean = Mth.clamp(value, STILL, RIGHT);
                if (lean != s.lean) {
                    s.lean = lean;
                    s.leanAt = now;
                }
            }
            case GUARD -> guard(player, s, style);
            case DROP -> drop(player, s);
            case PRESS -> press(player, s, style);
            case RELEASE -> {
                if (s.pressAt >= 0) {
                    int real = now - s.pressAt, held = Mth.clamp(value, real - 4, real + 4);
                    s.pressAt = -1;
                    release(player, s, style, held);
                }
            }
        }
    }

    private static void guard(ServerPlayer player, State s, String style) {
        int now = player.tickCount;
        if (s.guardAt >= 0 || now < s.brokenUntil) {
            return;
        }
        if (style.equals(FLAIL) && s.spinAt >= 0) { // đổi chiều
            if (art(player, s, "doi_chieu")) {
                s.turned = -s.turned;
                show(player, Show.SPIN, s.turned);
                lash(player, s, skilled(player, "doi_chieu"), wide(s, now));
            }
            return;
        }
        s.guardAt = now;
        s.stillSince = now;
        show(player, Show.GUARD, 0);
        sound(player, style.equals(FIST) || style.equals(AXE) ? SoundEvents.ARMOR_EQUIP_LEATHER : SoundEvents.ARMOR_EQUIP_IRON, 0.5f, style.equals(TOWER) ? 0.7f : 1);
        if (style.equals(HAMMER) && now - s.ranAt < 5 && art(player, s, "huc_khien")) {
            charge(player, s);
        } else if (style.equals(TOWER) && player.isCrouching() && art(player, s, "cam_khien")) {
            Art art = art("cam_khien");
            Vec3 look = PlayerCombat.flat(player);
            wall(player, player.position().add(look.scale(1.1)), look, art.arg("half", 1.2f), art.ticks("time", 160), 0);
            drop(player, s);
        }
    }

    private static void drop(ServerPlayer player, State s) {
        if (s.guardAt >= 0) {
            s.guardAt = -1;
            show(player, Show.DROP, 0);
        }
    }

    private static boolean sideways(State s) {
        return s.lean == LEFT || s.lean == RIGHT;
    }

    private static boolean tired(ServerPlayer player, float cost) {
        PlayerCombat.State body = PlayerCombat.state(player);
        boolean tired = body.stamina < cost;
        body.stamina = Math.max(0, body.stamina - cost);
        body.restAt = Math.max(body.restAt, player.tickCount + 5);
        if (tired) {
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("tired", player.getId(), 0));
        }
        return tired;
    }

    private static void press(ServerPlayer player, State s, String style) {
        int now = player.tickCount;
        if (s.pressAt >= 0) {
            return;
        }
        if (s.flung != null) { // giật giáo về
            if (now >= s.readyAt) {
                recall(player, s, style);
            }
            return;
        }
        if (s.grabbed != null) {
            return;
        }
        s.pressAt = now;
        if (style.equals(FLAIL) && s.guardAt < 0) {
            s.spinAt = now;
            s.turned = 1;
            show(player, Show.SPIN, 1);
            return;
        }
        if (now < s.readyAt) {
            return;
        }
        boolean up = !player.onGround() && !player.isInWater() && s.guardAt < 0;
        if (s.guardAt >= 0) {
            s.pressAt = -1;
            unload(player, s, style);
        } else if (up && style.equals(HAMMER) && art(player, s, "dong_coc")) {
            Art art = art("dong_coc");
            s.pressAt = -1;
            plunge(player, s, style, skilled(player, "dong_coc"), art.arg("radius", 2.2f), 24, mob -> mob.woes().root(art.ticks("root", 30)));
        } else if (up && style.equals(FIST) && art(player, s, "nen_dat")) {
            Art art = art("nen_dat");
            s.pressAt = -1;
            plunge(player, s, style, skilled(player, "nen_dat"), art.arg("radius", 4), 22, mob -> mob.woes().lift(art.ticks("lift", 16), 0.42));
        } else {
            swing(player, s, style);
        }
    }

    /** Chuột trái trong lúc đang thủ: xả lực theo phím đi đang giữ. */
    private static void unload(ServerPlayer player, State s, String style) {
        int now = player.tickCount;
        switch (style) {
            case HAMMER -> {
                if (s.lean == AHEAD && art(player, s, "tra_bua")) {
                    Art art = art("tra_bua");
                    strike(player, s, style, Show.HEAVY, 3.6, 0.55, Math.min(3, skilled(player, "tra_bua") + art.arg("more", 0.9f) * s.last), 34, art.arg("push", 1), 0.25f, 4, 20);
                    s.last = 0;
                } else if (sideways(s) && art(player, s, "gat_cua")) {
                    pry(player, s, style, "gat_cua");
                } else if (s.lean != AHEAD && !sideways(s) && art(player, s, "tieng_de")) {
                    Art art = art("tieng_de");
                    show(player, Show.BASH, 0);
                    sound(player, SoundEvents.ANVIL_LAND, 0.8f, 1.25f);
                    sound(player, SoundEvents.BELL_BLOCK, 0.9f, 0.9f);
                    Fx.send(player.serverLevel(), Fx.Kind.CLANG, Element.FIRE, null, front(player, 0.9), front(player, 1.9), 2.4, 5, player);
                    Fx.send(player.serverLevel(), Fx.Kind.CHIME, null, null, player.position(), player.position(), art.arg("radius", 10), 0, player);
                    for (LivingEntity target : Skills.targets(player, player.position(), art.arg("radius", 10))) {
                        if (target instanceof RpgMob mob) {
                            mob.taunt(player, art.ticks("time", 140));
                        }
                        if (target.distanceTo(player) < art.arg("near", 3.2f) + target.getBbWidth() / 2) {
                            hit(player, style, target, skilled(player, "tieng_de"), 14, 0.5, 4);
                        }
                    }
                    s.readyAt = now + 14;
                } else {
                    shove(player, s, style);
                }
            }
            case TOWER -> {
                if (sideways(s) && art(player, s, "quet_chan")) {
                    Art art = art("quet_chan");
                    List<LivingEntity> hit = strike(player, s, style, Show.SWEEP, 3.9, 0.1, skilled(player, "quet_chan"), 20, 0.2, 0.8f, 3, 18);
                    hit.forEach(t -> later(player, 4, t, mob -> mob.woes().stun(art.ticks("stun", 24))));
                } else if (art(player, s, "dam_qua_khe")) {
                    strike(player, s, style, Show.BASH, 4.4, 0.86, skilled(player, "dam_qua_khe"), 12, 0.2, 0, 2, 13);
                } else {
                    shove(player, s, style);
                }
            }
            case AXE -> {
                if (sideways(s) && art(player, s, "moc_khien")) {
                    pry(player, s, style, "moc_khien");
                } else if (s.lean != AHEAD && art(player, s, "gam")) {
                    Art art = art("gam");
                    show(player, Show.ROAR, 0);
                    sound(player, SoundEvents.RAVAGER_ROAR, 0.8f, 1.15f);
                    Fx.send(player.serverLevel(), Fx.Kind.CLANG, null, null, player.getEyePosition(), player.getEyePosition().add(0, -1, 0), art.arg("radius", 7), 8, player);
                    PlayerCombat.ward(player, art.arg("ward", 0.72f), art.ticks("time", 110));
                    for (LivingEntity target : Skills.targets(player, player.position(), art.arg("radius", 7))) {
                        if (target instanceof RpgMob mob) {
                            mob.taunt(player, 100);
                            mob.woes().daze(art.ticks("daze", 50));
                            mob.foil();
                        }
                    }
                    s.readyAt = now + 16;
                } else {
                    shove(player, s, style);
                }
            }
            default -> shove(player, s, style);
        }
    }

    /** Chưa đủ lực hay chưa biết chiêu: đẩy khiên ra một cái, nhẹ thôi. */
    private static void shove(ServerPlayer player, State s, String style) {
        strike(player, s, style, Show.BASH, 2.9, 0.6, 0.5f, 12, 0.8, 0.5f, 2, 14);
        gain(player, s, 0.2f);
    }

    /** Móc hay gạt vũ khí, khiên của quái ra. */
    private static void pry(ServerPlayer player, State s, String style, String id) {
        Art art = art(id);
        List<LivingEntity> hit = strike(player, s, style, Show.SWEEP, 3.5, 0.45, skilled(player, id), 16, 0.15, 0.4f, 3, 18);
        hit.stream().limit(1).forEach(t -> later(player, 3, t, mob -> {
            mob.breakOpen(art.ticks("open", 44));
            mob.woes().crack(art.ticks("crack", 70));
            mob.foil();
        }));
    }

    /** Nhát thường, cứ vài nhát thì nhát cuối nặng hơn. */
    private static void swing(ServerPlayer player, State s, String style) {
        int now = player.tickCount, beat = beat(player, style);
        boolean linked = now <= s.placeUntil;
        s.place = linked ? s.place + 1 : 1;
        s.placeUntil = now + beat + 16;
        if (style.equals(FIST)) {
            LivingEntity behind = behind(player);
            if (behind != null && art(player, s, "cho_sau")) {
                show(player, Show.SWEEP, 2);
                sound(player, SoundEvents.PLAYER_ATTACK_STRONG, 0.8f, 0.8f);
                hit(player, style, behind, skilled(player, "cho_sau"), 20, art("cho_sau").arg("push", 1), 5);
                s.readyAt = now + beat + 2;
                return;
            }
            if (now - s.dodgedAt < 14 && s.lunged && art(player, s, "vat_nga")) {
                s.lunged = false;
                List<LivingEntity> hit = strike(player, s, style, Show.SLAM, 3.3, 0.5, skilled(player, "vat_nga"), 30, 0, 0, 2, 16);
                hit.forEach(t -> later(player, 3, t, mob -> mob.woes().stun(art("vat_nga").ticks("stun", 28))));
                return;
            }
        }
        float power = 1, push = 0.25f, share = 0.3f, cost = 3.4f;
        double cone = 0.5;
        int end = style.equals(FIST) ? 4 : 3, poise = 12;
        Show pose = Show.SWING;
        if (s.place % end == 0) {
            power = 1.25f;
            switch (style) {
                case TOWER -> {
                    if (art(player, s, "ba_nhip")) {
                        power = skilled(player, "ba_nhip");
                        push = art("ba_nhip").arg("push", 1.5f);
                        poise = 24;
                    }
                }
                case FIST -> {
                    if (art(player, s, "dam_don")) {
                        power = skilled(player, "dam_don");
                        push = art("dam_don").arg("push", 1.2f);
                        poise = 22;
                    }
                }
                default -> push = 0.5f;
            }
        }
        switch (style) {
            case TOWER -> {
                cone = 0.84;
                share = 0;
            }
            case FIST -> {
                cone = 0.6;
                share = 0;
                cost = 2;
            }
            case AXE -> {
                cone = 0.2;
                share = 0.55f;
                if (sideways(s) && art(player, s, "don_ca_hang")) {
                    Art art = art("don_ca_hang");
                    int many = Blade.path(player, reach(style) + 0.4, -0.1).size();
                    strike(player, s, style, Show.SWEEP, reach(style) + 0.4, -0.1, skilled(player, "don_ca_hang") * (1 + art.arg("more", 0.16f) * Math.min(5, Math.max(0, many - 1))) * 0.8f, 24, 0.5, 0.9f, 4, beat + 6);
                    Fx.send(player.serverLevel(), Fx.Kind.CRESCENT, null, null, front(player, 0.6), front(player, 2.6), 2.4, 6, player);
                    return;
                }
            }
            default -> { }
        }
        if (tired(player, cost)) {
            power *= 0.7f;
        }
        List<LivingEntity> hit = strike(player, s, style, pose, reach(style), cone, power, poise, push, share, style.equals(FIST) ? 1 : 3, beat);
        if (!hit.isEmpty()) { // không ai đánh mình thì đòn của mình cũng dồn lực, chậm hơn
            gain(player, s, style.equals(FIST) ? 0.22f : 0.36f);
        }
    }

    private static LivingEntity behind(ServerPlayer player) {
        Vec3 look = PlayerCombat.flat(player);
        LivingEntity best = null;
        for (LivingEntity target : Skills.targets(player, player.position(), 2.6)) {
            double dot = target.position().subtract(player.position()).multiply(1, 0, 1).normalize().dot(look);
            if (dot > 0.3) {
                return null;
            }
            best = dot < -0.5 ? target : best;
        }
        return best;
    }

    private static void release(ServerPlayer player, State s, String style, int held) {
        int now = player.tickCount;
        if (style.equals(FLAIL)) {
            if (s.spinAt >= 0) {
                fling(player, s, held);
            }
            return;
        }
        if (style.equals(FIST)) {
            if (s.grabbed != null) {
                toss(player, s);
            }
            return;
        }
        if (now < s.readyAt - 6 || s.guardAt >= 0) {
            return;
        }
        switch (style) {
            case HAMMER -> {
                if (held >= art("doi_chuong").ticks("hold", 14) && art(player, s, "doi_chuong")) {
                    Art art = art("doi_chuong");
                    float radius = art.arg("radius", 5);
                    show(player, Show.HEAVY, 1);
                    Zones.later(player, 4, () -> {
                        Vec3 at = front(player, 1.1).multiply(1, 0, 1).add(0, player.getY() + 0.1, 0);
                        sound(player, SoundEvents.BELL_BLOCK, 1, 0.55f);
                        sound(player, SoundEvents.ANVIL_LAND, 0.7f, 0.6f);
                        Fx.send(player.serverLevel(), Fx.Kind.QUAKE, null, null, at, at, radius, 0, player);
                        Fx.send(player.serverLevel(), Fx.Kind.CHIME, null, null, at, at, radius * 1.2, 0, player);
                        for (LivingEntity target : Skills.targets(player, player.position(), radius)) {
                            hit(player, style, target, skilled(player, "doi_chuong") * (target.distanceTo(player) < 2.8 ? 1 : 0.7f), 30, 0.7, 5);
                            if (target instanceof RpgMob mob) {
                                mob.woes().daze(art.ticks("daze", 70));
                            }
                        }
                    });
                    s.readyAt = now + 20;
                }
            }
            case TOWER -> {
                if (held >= art("phong_giao").ticks("hold", 12) && art(player, s, "phong_giao")) {
                    hurl(player, s, style, "phong_giao", false);
                }
            }
            case AXE -> {
                if (held >= art("che_cui").ticks("hold", 14)) {
                    if (player.isCrouching()) {
                        if (art(player, s, "quang_riu")) {
                            hurl(player, s, style, "quang_riu", true);
                        }
                    } else if (!tired(player, 10) && art(player, s, "che_cui")) {
                        List<LivingEntity> hit = strike(player, s, style, Show.HEAVY, reach(style) + 0.2, 0.7, skilled(player, "che_cui"), 32, 0.3, 0.3f, 4, 20);
                        hit.stream().limit(1).forEach(t -> later(player, 5, t, mob -> mob.woes().crack(art("che_cui").ticks("crack", 100))));
                        Zones.later(player, 4, () -> Fx.send(player.serverLevel(), Fx.Kind.RIFT, null, null, front(player, 0.9).multiply(1, 0, 1).add(0, player.getY() + 0.05, 0), front(player, 3.4).multiply(1, 0, 1).add(0, player.getY() + 0.05, 0), 1, 5, player));
                    }
                }
            }
            default -> { }
        }
    }

    // ---- trúng đích

    private static Vec3 front(ServerPlayer player, double far) {
        return player.position().add(0, player.getBbHeight() * 0.62, 0).add(PlayerCombat.flat(player).scale(far));
    }

    private static boolean hit(ServerPlayer player, String style, LivingEntity target, float power, float poise, double push, int van) {
        State s = state(player);
        Strike strike = Strike.of(power * force(player, style)).poise(poise).van(van);
        if (player.tickCount < s.fireUntil || style.equals(HAMMER) && player.tickCount < s.hotUntil) {
            strike = strike.element(Element.FIRE);
        }
        boolean struck = strike.hit(player, target, push);
        if (struck) {
            Vec3 at = target.position().add(0, target.getBbHeight() * 0.58, 0), back = player.getEyePosition().subtract(at).normalize().scale(target.getBbWidth() * 0.5);
            boolean edge = style.equals(TOWER) || style.equals(AXE);
            Fx.send(player.serverLevel(), edge ? Fx.Kind.SPARK : Fx.Kind.THUD, null, null, at.add(back), at.subtract(back), Math.min(1.7, 0.6 + power * 0.3), style.equals(AXE) ? 4 : 0, target);
            if (push > 0.9 && target instanceof RpgMob mob) { // con nào vừa bị đẩy ngã thì nhớ mặt
                mob.taunt(player, 100);
            }
        }
        return struck;
    }

    /** Một đòn cận chiến: con chính diện chịu trọn, con đứng cạnh chịu {@code share}. Trúng sau {@code delay} tick. */
    private static List<LivingEntity> strike(ServerPlayer player, State s, String style, Show pose, double reach, double cone, float power, float poise, double push, float share, int delay, int busy) {
        show(player, pose, s.place);
        s.readyAt = player.tickCount + busy;
        sound(player, style.equals(FIST) ? SoundEvents.PLAYER_ATTACK_WEAK : SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, style.equals(FIST) ? 1.1f : style.equals(TOWER) ? 1.2f : 0.75f);
        List<LivingEntity> path = Blade.path(player, reach, cone);
        List<LivingEntity> struck = path.isEmpty() ? List.of() : share <= 0 ? List.of(path.get(0)) : List.copyOf(path.subList(0, Math.min(6, path.size())));
        Zones.later(player, delay, () -> {
            for (int i = 0; i < struck.size(); i++) {
                hit(player, style, struck.get(i), i == 0 ? power : power * share, i == 0 ? poise : poise * 0.5f, i == 0 ? push : push * 0.6, i == 0 ? style.equals(FIST) ? 4 : 7 : 0);
            }
        });
        return struck;
    }

    private static void later(ServerPlayer player, int delay, LivingEntity target, java.util.function.Consumer<RpgMob> work) {
        Zones.later(player, delay, () -> {
            if (target instanceof RpgMob mob && mob.isAlive()) {
                work.accept(mob);
            }
        });
    }

    /** Nện từ trên xuống: rơi nhanh, chạm đất thì nổ. */
    private static void plunge(ServerPlayer player, State s, String style, float power, double radius, float poise, java.util.function.Consumer<RpgMob> work) {
        Vec3 look = PlayerCombat.flat(player);
        player.setDeltaMovement(look.x * 0.3, -0.75, look.z * 0.3);
        player.hurtMarked = true;
        player.fallDistance = 0;
        show(player, Show.SLAM, 0);
        s.readyAt = player.tickCount + 18;
        boolean[] done = {false};
        Zones.start(player, 16, tick -> {
            player.fallDistance = 0;
            if (!done[0] && (player.onGround() && tick > 0 || tick == 15)) {
                done[0] = true;
                Vec3 at = player.position().add(look.scale(0.9));
                sound(player, SoundEvents.ANVIL_LAND, 0.5f, 0.6f);
                Fx.send(player.serverLevel(), Fx.Kind.QUAKE, null, null, at.add(0, 0.1, 0), at, radius, 0, player);
                for (LivingEntity target : Skills.targets(player, at, radius)) {
                    hit(player, style, target, power * (target.position().distanceTo(at) < 1.6 ? 1 : 0.7f), poise, 0.3, 6);
                    if (target instanceof RpgMob mob) {
                        work.accept(mob);
                    }
                }
            }
        });
    }

    // ---- khiên và búa

    private static void charge(ServerPlayer player, State s) {
        Art art = art("huc_khien");
        Vec3 look = PlayerCombat.flat(player);
        show(player, Show.BASH, 1);
        sound(player, SoundEvents.RAVAGER_STEP, 1, 0.8f);
        Fx.send(player.serverLevel(), Fx.Kind.TRAIL, null, null, player.position(), player.position().add(look), 1, art.ticks("time", 9), player);
        boolean[] done = {false};
        int time = art.ticks("time", 9);
        Zones.start(player, time + 5, tick -> { // thêm vài nhịp vì người còn trượt theo đà, và máy chủ thấy người chậm hơn một chút
            if (done[0]) {
                return;
            }
            if (tick < time) {
                player.setDeltaMovement(look.x * art.arg("speed", 1.05f), player.getDeltaMovement().y, look.z * art.arg("speed", 1.05f));
                player.hurtMarked = true;
            }
            for (LivingEntity target : Skills.targets(player, player.position().add(look.scale(0.9)), 1.3)) {
                done[0] = true;
                player.setDeltaMovement(look.scale(0.1));
                player.hurtMarked = true;
                hit(player, HAMMER, target, skilled(player, "huc_khien"), 34, 1.6, 8);
                Fx.send(player.serverLevel(), Fx.Kind.CLANG, null, null, front(player, 0.9), front(player, 1.9), 1.8, 3, player);
                sound(player, SoundEvents.SHIELD_BLOCK, 1, 0.6f);
                if (target instanceof RpgMob mob) {
                    mob.woes().stun(art.ticks("stun", 26));
                }
                gain(player, s, 1);
                break;
            }
        });
    }

    // ---- khiên tháp: tường

    private static void wall(ServerPlayer player, Vec3 at, Vec3 out, double half, int time, int load) {
        ServerLevel level = player.serverLevel();
        WALLS.removeIf(w -> w.by == player && w.half <= half);
        WALLS.add(new Wall(level, player, at, out, half, level.getGameTime() + time));
        sound(player, SoundEvents.ANVIL_PLACE, 0.6f, 0.6f);
        Fx.send(level, Fx.Kind.WALL, null, null, at, at.add(out), half, time, player);
        Fx.send(level, Fx.Kind.QUAKE, null, null, at, at, 1 + half * 0.5, 0, player);
    }

    private static boolean walled(ServerLevel level, Vec3 from, Vec3 to) {
        for (Wall wall : WALLS) {
            if (wall.level == level && wall.cuts(from, to)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onWalls(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || WALLS.isEmpty()) {
            return;
        }
        WALLS.removeIf(w -> w.level.getGameTime() >= w.until || !w.by.isAlive() || w.by.hasDisconnected());
        for (Wall wall : WALLS) {
            AABB box = new AABB(wall.at, wall.at).inflate(wall.half + 2, 3, wall.half + 2);
            for (RpgMob mob : wall.level.getEntitiesOfClass(RpgMob.class, box)) {
                double side = wall.side(mob.position()), near = 0.35 + mob.getBbWidth() / 2;
                if (Math.abs(side) < near && wall.spans(mob.position(), 0.2)) {
                    double way = side < -0.1 ? -1 : 1;
                    Vec3 v = mob.getDeltaMovement();
                    double push = (near - Math.abs(side)) * (mob.boss() ? 0.35 : 0.8);
                    mob.setDeltaMovement(v.x * 0.4 + wall.out.x * way * push, v.y, v.z * 0.4 + wall.out.z * way * push);
                    mob.hurtMarked = true;
                }
            }
            for (BoltEntity bolt : wall.level.getEntitiesOfClass(BoltEntity.class, box)) {
                if (wall.cuts(bolt.position().subtract(bolt.getDeltaMovement()), bolt.position().add(bolt.getDeltaMovement()))) {
                    Fx.send(wall.level, Fx.Kind.CLANG, null, null, bolt.position(), bolt.position().add(wall.out), 0.9, 1, null);
                    bolt.discard();
                }
            }
        }
    }

    /** Tiến từng bước, khiên đẩy cả hàng quái lùi theo. */
    private static void march(ServerPlayer player, State s) {
        Art art = art("lan_buoc");
        int time = art.ticks("time", 36);
        s.moveUntil = player.tickCount + time;
        Zones.start(player, time, tick -> {
            if (s.guardAt < 0) {
                return;
            }
            Vec3 look = PlayerCombat.flat(player);
            player.setDeltaMovement(look.x * 0.24, player.getDeltaMovement().y, look.z * 0.24);
            player.hurtMarked = true;
            boolean beat = tick % 9 == 4;
            if (beat) {
                sound(player, SoundEvents.RAVAGER_STEP, 0.9f, 0.7f);
                Fx.send(player.serverLevel(), Fx.Kind.STEP, null, null, player.position().add(look), player.position().add(look.scale(2)), 1.3, 0, player);
            }
            for (LivingEntity target : Skills.targets(player, player.position().add(look.scale(1.3)), 1.7)) {
                if (target instanceof RpgMob mob && !mob.boss()) {
                    mob.setDeltaMovement(look.x * 0.34, mob.getDeltaMovement().y, look.z * 0.34);
                    mob.hurtMarked = true;
                    mob.foil();
                }
                if (beat) {
                    hit(player, TOWER, target, skilled(player, "lan_buoc"), 12, 0.3, 2);
                }
            }
        });
    }

    // ---- ném giáo, ném rìu

    private static void hurl(ServerPlayer player, State s, String style, String id, boolean back) {
        Art art = art(id);
        Vec3 from = player.getEyePosition().add(0, -0.15, 0), look = player.getLookAngle(), end = from.add(look.scale(art.arg("far", 14)));
        BlockHitResult wall = player.level().clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        end = wall.getLocation();
        List<LivingEntity> line = line(player, from, end, 0.55);
        if (!back && !line.isEmpty()) {
            end = line.get(0).position().add(0, line.get(0).getBbHeight() * 0.55, 0);
        }
        int time = Math.max(3, (int) Math.round(from.distanceTo(end) / 1.7));
        show(player, Show.THROW, time);
        sound(player, SoundEvents.TRIDENT_THROW, 1, back ? 0.7f : 0.9f);
        Fx.send(player.serverLevel(), Fx.Kind.THROW, null, null, from, end, style.equals(AXE) ? 1 : 0, time, player);
        for (LivingEntity target : back ? line : line.subList(0, Math.min(1, line.size()))) {
            int delay = (int) Math.round(target.distanceTo(player) / 1.7);
            Zones.later(player, Math.max(1, delay), () -> hit(player, style, target, skilled(player, id), 26, 0.4, 6));
        }
        s.flung = end;
        s.flungUntil = player.tickCount + (back ? time + 1 : 240);
        s.readyAt = player.tickCount + time + 3;
    }

    private static List<LivingEntity> line(ServerPlayer player, Vec3 from, Vec3 to, double wide) {
        List<LivingEntity> found = new ArrayList<>();
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.5), e -> PlayerCombat.canHit(player, e) && e instanceof net.minecraft.world.entity.monster.Enemy)) {
            if (target.getBoundingBox().inflate(wide * 0.6).clip(from, to).isPresent()) {
                found.add(target);
            }
        }
        found.sort(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(player)));
        return found;
    }

    /** Vũ khí bay về tay, cắt những con trên đường. */
    private static void recall(ServerPlayer player, State s, String style) {
        Vec3 from = s.flung, to = player.getEyePosition().add(0, -0.3, 0);
        int time = Math.max(3, (int) Math.round(from.distanceTo(to) / 1.9));
        s.flung = null;
        s.readyAt = player.tickCount + time + 3;
        show(player, Show.CATCH, time);
        sound(player, SoundEvents.TRIDENT_RETURN, 1, 1);
        Fx.send(player.serverLevel(), Fx.Kind.THROW, null, null, from, to, style.equals(AXE) ? 3 : 2, time, player);
        float power = style.equals(AXE) ? skilled(player, "quang_riu") * 0.7f : art("phong_giao").arg("back", 1.1f);
        List<LivingEntity> line = line(player, from, to, 0.7);
        for (int i = 0; i < Math.min(4, line.size()); i++) {
            LivingEntity target = line.get(i);
            Zones.later(player, Math.max(1, (int) Math.round(target.position().distanceTo(from) / 1.9)), () -> hit(player, style, target, power, 16, 0, 3));
        }
    }

    // ---- găng sắt: tóm và ném

    private static boolean small(RpgMob mob) {
        return !mob.boss() && mob.getBbWidth() < 1.5f && mob.getBbHeight() < 2.6f;
    }

    private static void grab(ServerPlayer player, State s) {
        LivingEntity target = Blade.path(player, 2.7, 0.55).stream().findFirst().orElse(null);
        if (!(target instanceof RpgMob mob)) {
            return;
        }
        if (!small(mob)) { // to quá thì không nhấc nổi, dồn vào một cú đấm
            s.pressAt = -1;
            if (art(player, s, "tom_nem")) {
                strike(player, s, FIST, Show.HEAVY, 3, 0.5, skilled(player, "tom_nem") * 0.7f, 30, 0.2, 0, 3, 18);
            }
            return;
        }
        if (!art(player, s, "tom_nem")) {
            s.pressAt = -1;
            return;
        }
        s.grabbed = mob;
        s.grabAt = player.tickCount;
        mob.taunt(player, 120);
        mob.foil();
        show(player, Show.GRAB, mob.getId());
        sound(player, SoundEvents.ARMOR_EQUIP_CHAIN, 1, 0.7f);
    }

    private static void carry(ServerPlayer player, State s) {
        RpgMob mob = s.grabbed;
        int held = player.tickCount - s.grabAt;
        if (!mob.isAlive() || mob.level() != player.level() || !FIST.equals(held(player))) {
            s.grabbed = null;
            s.pressAt = -1;
            show(player, Show.DROP, 0);
            return;
        }
        boolean whirl = player.tickCount < s.whirlUntil;
        double spin = whirl ? (s.whirlUntil - player.tickCount) * 0.62 : 0;
        Vec3 look = PlayerCombat.flat(player).yRot((float) spin);
        Vec3 at = player.position().add(look.scale(whirl ? 1.8 : 1.15)).add(0, whirl ? 0.5 : 0.35, 0);
        mob.setPos(at);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.hurtMarked = true;
        mob.fallDistance = 0;
        mob.cancelMove();
        if (whirl && player.tickCount % 5 == 0) {
            Fx.send(player.serverLevel(), Fx.Kind.STEP, null, null, player.position(), player.position().add(look), 1.4, 0, player);
            sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 0.6f);
            for (LivingEntity target : Skills.targets(player, player.position(), art("xoay_coi").arg("radius", 3.2f))) {
                hit(player, FIST, target, skilled(player, "xoay_coi") * (target == mob ? 0.5f : 1), 16, target == mob ? 0 : 1.1, 3);
            }
        } else if (!whirl && sideways(s) && player.tickCount - s.leanAt >= 6 && s.load >= art("xoay_coi").arg("load", 3) && art(player, s, "xoay_coi")) {
            s.whirlUntil = player.tickCount + art("xoay_coi").ticks("time", 30);
        }
        if (held > art("tom_nem").ticks("most", 60) && !whirl) {
            toss(player, s);
        }
    }

    private static void toss(ServerPlayer player, State s) {
        RpgMob mob = s.grabbed;
        s.grabbed = null;
        s.pressAt = -1;
        s.whirlUntil = 0;
        s.readyAt = player.tickCount + 12;
        show(player, Show.TOSS, mob.getId());
        sound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.7f);
        Art art = art("tom_nem");
        Vec3 look = player.getLookAngle(), way = new Vec3(look.x, Mth.clamp(look.y, -0.1, 0.6) + 0.18, look.z).normalize().scale(art.arg("speed", 1.25f));
        mob.setDeltaMovement(way);
        mob.hurtMarked = true;
        float power = skilled(player, "tom_nem");
        Set<LivingEntity> met = new HashSet<>();
        boolean[] done = {false};
        Zones.start(player, 26, tick -> {
            if (done[0] || !mob.isAlive()) {
                return;
            }
            if (tick < 3) {
                mob.setDeltaMovement(way);
                mob.hurtMarked = true;
            }
            for (LivingEntity target : Skills.targets(player, mob.position(), 1.1)) {
                if (target != mob && met.add(target)) {
                    hit(player, FIST, target, art.arg("hit", 1.1f), 20, 0.8, 3);
                }
            }
            if (tick > 2 && (mob.onGround() || mob.horizontalCollision) || tick == 25) {
                done[0] = true;
                hit(player, FIST, mob, power * (mob.horizontalCollision ? 1.25f : 1), 30, 0, 8);
                mob.woes().stun(20);
                Fx.send(player.serverLevel(), Fx.Kind.QUAKE, null, null, mob.position().add(0, 0.1, 0), mob.position(), 1.5, 0, mob);
            }
        });
    }

    /** Bắt được tay quái: quật nó xuống đất ngay trước mặt. */
    private static void slam(ServerPlayer player, State s, RpgMob mob, float power) {
        show(player, Show.SLAM, 1);
        sound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1, 0.6f);
        s.readyAt = player.tickCount + 8;
        if (small(mob)) {
            Vec3 look = PlayerCombat.flat(player);
            Vec3 at = player.position().add(look.scale(1.4));
            mob.teleportTo(at.x, player.getY() + 0.9, at.z);
            mob.setDeltaMovement(0, -0.6, 0);
            mob.hurtMarked = true;
        }
        Zones.later(player, 3, () -> {
            hit(player, FIST, mob, power, 34, 0, 10);
            mob.woes().stun(art("muon_luc").ticks("stun", 26));
            Fx.send(player.serverLevel(), Fx.Kind.QUAKE, null, null, mob.position().add(0, 0.1, 0), mob.position(), 1.7, 0, mob);
        });
    }

    // ---- xích chùy

    public static float wide(int held) {
        Art art = art("vong_xich");
        return Mth.lerp(Math.min(1, held / art.arg("grow", 46)), art.arg("small", 2.2f), art.arg("wide", 4.3f));
    }

    private static float wide(State s, int now) {
        return wide(now - s.spinAt);
    }

    private static void lash(ServerPlayer player, State s, float power, float radius) {
        boolean any = false;
        for (LivingEntity target : Skills.targets(player, player.position(), radius)) {
            any |= hit(player, FLAIL, target, power, 11, 0.55, 3);
        }
        if (any) {
            gain(player, s, 0.3f);
        }
    }

    private static void spin(ServerPlayer player, State s) {
        int now = player.tickCount, held = now - s.spinAt;
        Art art = art("vong_xich");
        PlayerCombat.State body = PlayerCombat.state(player);
        body.stamina = Math.max(0, body.stamina - 0.42f);
        body.restAt = Math.max(body.restAt, now + 5);
        if (body.stamina <= 0) {
            s.pressAt = -1;
            stop(player, s);
            return;
        }
        int every = art.ticks("every", 8);
        if (held > 4 && held % every == 0) {
            sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5f, 0.55f + Math.min(0.4f, held * 0.006f));
            if (held == every * 2) { // quay đủ vòng mới tính là ra chiêu
                art(player, s, "vong_xich");
            }
            lash(player, s, skilled(player, "vong_xich") * (now < s.fireUntil ? 1 + art("xich_nong").arg("more", 0.2f) : 1), wide(s, now));
        }
        if (held > 16 && now >= s.fireUntil && s.load >= art("xich_nong").arg("load", 3) && art(player, s, "xich_nong")) {
            s.fireUntil = now + art("xich_nong").ticks("time", 90);
            show(player, Show.SPIN, s.turned * 2);
            sound(player, SoundEvents.FIRECHARGE_USE, 0.8f, 0.8f);
        }
    }

    private static void stop(ServerPlayer player, State s) {
        s.spinAt = -1;
        show(player, Show.STOP, 0);
    }

    /** Thả tay khi đang quay: chùy bay vào chỗ đang nhìn. */
    private static void fling(ServerPlayer player, State s, int held) {
        int now = player.tickCount;
        s.spinAt = -1;
        show(player, Show.STOP, 0);
        if (now < s.readyAt) {
            return;
        }
        if (held < 7) { // bấm nhanh: quật một cái
            swing(player, s, FLAIL);
            return;
        }
        float gather = 1 + 0.35f * Math.min(1, held / 46f);
        if (!player.onGround() && art(player, s, "chuy_roi")) {
            plunge(player, s, FLAIL, skilled(player, "chuy_roi") * gather, art("chuy_roi").arg("radius", 2.6f), 30, mob -> { });
            return;
        }
        if (player.isCrouching()) {
            LivingEntity target = Blade.path(player, art("cot_chan").arg("far", 7), 0.7).stream().findFirst().orElse(null);
            if (target instanceof RpgMob mob && art(player, s, "cot_chan")) {
                chain(player, mob.position().add(0, 0.3, 0), mob, 16);
                strikeFar(player, s, mob, skilled(player, "cot_chan") * gather, () -> mob.woes().root(art("cot_chan").ticks("root", 46)));
                return;
            }
        }
        double far = art("keo_ve").arg("far", 13);
        LivingEntity aimed = Skills.aimed(player, far);
        if (aimed instanceof RpgMob mob) {
            if (mob.distanceTo(player) > 4 && art(player, s, "keo_ve")) {
                chain(player, mob.position().add(0, mob.getBbHeight() * 0.5, 0), mob, 14);
                strikeFar(player, s, mob, skilled(player, "keo_ve") * gather, () -> {
                    Vec3 to = player.position().add(PlayerCombat.flat(player).scale(1.8)).subtract(mob.position());
                    if (mob.boss()) {
                        mob.woes().slow(50, 1);
                    } else {
                        mob.setDeltaMovement(to.x * 0.24, 0.28, to.z * 0.24);
                        mob.hurtMarked = true;
                        mob.taunt(player, 100);
                    }
                });
                return;
            }
        } else {
            Vec3 eye = player.getEyePosition();
            BlockHitResult wall = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(art("bac_cau").arg("far", 18))), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (wall.getType() == HitResult.Type.BLOCK && wall.getDirection().getAxis().isHorizontal() && wall.getLocation().distanceTo(eye) > 4 && art(player, s, "bac_cau")) {
                swingOver(player, s, wall.getLocation());
                return;
            }
        }
        strike(player, s, FLAIL, Show.HEAVY, 4.6, 0.6, 1.5f * gather, 26, 0.7, 0.4f, 4, 17);
    }

    private static void chain(ServerPlayer player, Vec3 to, LivingEntity tied, int time) {
        show(player, Show.THROW, time);
        sound(player, SoundEvents.CHAIN_PLACE, 1, 0.8f);
        Fx.send(player.serverLevel(), Fx.Kind.THROW, null, null, front(player, 0.4), to, tied == null ? 5 : 4, time, tied == null ? player : tied);
    }

    private static void strikeFar(ServerPlayer player, State s, RpgMob mob, float power, Runnable then) {
        s.readyAt = player.tickCount + 18;
        Zones.later(player, 4, () -> {
            if (mob.isAlive()) {
                hit(player, FLAIL, mob, power, 22, 0, 6);
                then.run();
            }
        });
    }

    /** Móc xích vào vách rồi đu qua, trúng ai thì húc người đó. */
    private static void swingOver(ServerPlayer player, State s, Vec3 hook) {
        chain(player, hook, null, 20);
        s.readyAt = player.tickCount + 22;
        Set<LivingEntity> met = new HashSet<>();
        Zones.start(player, 18, tick -> {
            Vec3 to = hook.subtract(player.getEyePosition());
            if (to.length() < 2 || tick > 15) {
                player.fallDistance = 0;
                return;
            }
            Vec3 v = to.normalize().scale(Math.min(1.05, 0.5 + tick * 0.09));
            player.setDeltaMovement(v.x, v.y + 0.12, v.z);
            player.hurtMarked = true;
            player.fallDistance = 0;
            for (LivingEntity target : Skills.targets(player, player.position(), 1.6)) {
                if (met.add(target)) {
                    hit(player, FLAIL, target, skilled(player, "bac_cau"), 24, 1.2, 5);
                }
            }
        });
    }

    // ---- đỡ

    /**
     * Một đòn của quái sắp chạm người này.
     *
     * @return 0 là để trúng như thường, 1 là hỏng hẳn, 2 là trúng nhưng đã giảm bớt
     */
    static int block(ServerPlayer player, RpgMob.MobHit hit) {
        RpgMob mob = hit.mob();
        MobKind.Move move = hit.move();
        boolean red = !move.parry(), shot = move.shape() == MobKind.Shape.SHOT || move.shape() == MobKind.Shape.RAIN;
        if (!(red && mob.boss()) && walled(player.serverLevel(), mob.position().add(0, 0.5, 0), player.position().add(0, 0.5, 0))) {
            Fx.send(player.serverLevel(), Fx.Kind.CLANG, null, null, player.position().lerp(mob.position(), 0.5).add(0, 1, 0), mob.position().add(0, 1, 0), 1.3, 1, null);
            return 1;
        }
        if (shot && roofed(player)) {
            return 1;
        }
        String style = held(player);
        if (style == null) {
            return 0;
        }
        State s = state(player);
        PlayerCombat.State body = PlayerCombat.state(player);
        int now = player.tickCount;
        float heavy = red ? 2 : 1;
        if (style.equals(AXE)) {
            return endure(player, s, body, mob, move, heavy);
        }
        if (s.grabbed != null && s.guardAt >= 0 && s.grabbed != mob && knows(player, "khien_song")) { // lấy con đang tóm ra đỡ
            hit(player, FIST, s.grabbed, art("khien_song").arg("share", 0.6f) * 2, 18, 0, 3);
            Blade.practise(player, art("khien_song"));
            gain(player, s, 1);
            return 1;
        }
        boolean mountain = now < s.mountainUntil;
        if (!mountain && (s.guardAt < 0 || now < s.brokenUntil || !PlayerCombat.facing(player, mob))) {
            return 0;
        }
        if (red && mob.boss()) {
            say(player, "Đòn viền đỏ này không đỡ nổi, phải né.");
            return 0;
        }
        int mastery = mastery(player, style);
        boolean perfect = mountain || now - s.guardAt <= WINDOW + mastery / 2;
        String study = "chan:" + mob.kind().id() + ":" + move.id();
        int seen = PlayerRpg.get(player).studies.merge(study, 1, Integer::sum);
        if (seen == STUDY) {
            say(player, "Bạn đã quen cách nó ra đòn này, đỡ nhẹ tay hơn.");
        }
        float cost = 9 * heavy * switch (style) {
            case TOWER -> 0.7f;
            case FIST -> 1.25f;
            case FLAIL -> 1.35f;
            default -> 1;
        } * switch (s.lean) {
            case AHEAD -> 1.5f;
            case BACK -> 0.5f;
            case LEFT, RIGHT -> 0.9f;
            default -> 1;
        } * (perfect ? 0.35f : 1) * (seen >= STUDY ? 0.75f : 1) * (1 - 0.04f * mastery);
        if (body.stamina < cost && !mountain) { // hết sức thì thế thủ vỡ
            body.stamina = 0;
            s.guardAt = -1;
            s.brokenUntil = now + 40;
            s.load = 0;
            sync(player, s);
            show(player, Show.BROKEN, 40);
            sound(player, SoundEvents.SHIELD_BREAK, 1, 0.8f);
            body.guard = 0.7f;
            return 2;
        }
        body.stamina -= mountain ? 0 : cost;
        body.restAt = now + 12;
        gain(player, s, heavy * (s.lean == BACK ? 0.5f : 1) + (perfect ? 0.5f : 0));
        s.last = Math.min(1, move.power() * (red ? 0.7f : 0.55f));
        Edge.wear(player.getMainHandItem(), red ? 9 : perfect ? 0 : 3);
        if (mob.boss() && red) {
            Edge.scar(player.getMainHandItem());
        }
        show(player, Show.JOLT, s.lean);
        Vec3 to = mob.position().subtract(player.position()).multiply(1, 0, 1).normalize(), at = player.position().add(0, 1.15, 0).add(to.scale(0.75));
        Fx.send(player.serverLevel(), Fx.Kind.CLANG, s.load >= 3 ? Element.FIRE : null, null, at, at.add(to), perfect ? 1.9 : 1.2 + 0.3 * heavy, (int) s.load, player);
        sound(player, style.equals(FIST) ? SoundEvents.ARMOR_EQUIP_NETHERITE : SoundEvents.SHIELD_BLOCK, 1, style.equals(TOWER) ? 0.6f : 0.85f);
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("block", player.getId(), 0));
        PlayerCombat.gainVan(player, 8);
        Quests.event(player, "block", "any");
        Quests.event(player, "stance", stance(s.lean));
        boolean melee = !shot && mob.distanceTo(player) < move.range() + 2;
        if (melee) {
            switch (s.lean) {
                case AHEAD -> {
                    mob.addPoise(18);
                    push(player, mob, 0.95);
                }
                case LEFT, RIGHT -> deflect(player, s, style, mob, to);
                default -> { }
            }
            if (style.equals(HAMMER) && now < s.hotUntil) {
                mob.woes().dot(player, Element.FIRE, art("ham_khien").arg("burn", 0.3f), 3);
                Fx.at(player.serverLevel(), Fx.Kind.HIT, Element.FIRE, null, mob.position().add(0, mob.getBbHeight() * 0.6, 0), 1);
            }
            if (style.equals(TOWER) && s.lean == STILL && now - s.guardAt >= 8 && (move.shape() == MobKind.Shape.CHARGE || mob.getDeltaMovement().horizontalDistance() > 0.22) && art(player, s, "chong_don")) {
                show(player, Show.BASH, 2);
                hit(player, style, mob, skilled(player, "chong_don"), 34, 0.6, 8);
            }
        }
        if (perfect) {
            PlayerCombat.perfect(player, body, mob);
            if (melee) {
                mob.parriedBy(player);
                if (style.equals(FIST) && (mountain || art(player, s, "muon_luc"))) {
                    slam(player, s, mob, skilled(player, "muon_luc") + art("muon_luc").arg("more", 0.5f) * s.last);
                } else if (style.equals(FLAIL) && art(player, s, "quan_tay")) {
                    chain(player, mob.position().add(0, 1, 0), mob, 10);
                    hit(player, style, mob, skilled(player, "quan_tay"), 16, 0, 4);
                    mob.disarm(to.scale(-1));
                }
            }
            return 1;
        }
        body.guard = switch (style) {
            case TOWER -> 0.05f;
            case FIST -> 0.28f;
            case FLAIL -> 0.32f;
            default -> 0.12f;
        };
        return 2;
    }

    private static String stance(int lean) {
        return switch (lean) {
            case AHEAD -> "press";
            case BACK -> "give";
            case LEFT, RIGHT -> "steer";
            default -> "brace";
        };
    }

    /** Rìu không đỡ: chịu đòn nhẹ bớt rồi chém trả. */
    private static int endure(ServerPlayer player, State s, PlayerCombat.State body, RpgMob mob, MobKind.Move move, float heavy) {
        int now = player.tickCount;
        float factor = 1;
        if (s.pressAt >= 0 && now - s.pressAt >= 2 && PlayerCombat.facing(player, mob) && art(player, s, "chiu_mot_doi_mot")) {
            factor = art("chiu_mot_doi_mot").arg("taken", 0.55f);
            s.pressAt = now;
            show(player, Show.SWING, 1);
            if (mob.distanceTo(player) < 4.5) {
                Zones.later(player, 2, () -> hit(player, AXE, mob, skilled(player, "chiu_mot_doi_mot"), 24, 0.2, 8));
            }
            gain(player, s, heavy);
        } else if (s.guardAt >= 0 && body.stamina > 4) {
            factor = heavy > 1 ? 0.72f : 0.58f;
            body.stamina -= 5 * heavy;
            body.restAt = now + 8;
            gain(player, s, heavy);
            show(player, Show.JOLT, 0);
            Quests.event(player, "block", "any");
        } else {
            gain(player, s, 0.5f);
        }
        body.guard = factor;
        return 2;
    }

    private static void push(ServerPlayer player, RpgMob mob, double force) {
        if (!mob.boss()) {
            Vec3 away = mob.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(force * 0.6);
            mob.setDeltaMovement(away.x, 0.16, away.z);
            mob.hurtMarked = true;
            mob.cancelMove();
            mob.taunt(player, 80);
        }
    }

    /** Hất đòn sang con đứng bên cạnh, chỉ tính một phần. */
    private static void deflect(ServerPlayer player, State s, String style, RpgMob from, Vec3 to) {
        Vec3 side = new Vec3(to.z, 0, -to.x).scale(s.lean == LEFT ? 1 : -1);
        from.breakOpen(18);
        for (LivingEntity target : Skills.targets(player, player.position().add(to.scale(1.2)).add(side.scale(1.5)), 2.4)) {
            if (target != from) {
                hit(player, style, target, 0.7f, 16, 0.5, 3);
                Fx.send(player.serverLevel(), Fx.Kind.CRESCENT, null, null, front(player, 0.8), target.position().add(0, 1, 0), 1.2, 4, player);
                break;
            }
        }
    }

    /** Có ai đứng gần đang giơ khiên tháp lên trời không. */
    private static boolean roofed(ServerPlayer player) {
        for (Player other : player.level().players()) {
            if (other instanceof ServerPlayer keeper && TOWER.equals(held(keeper)) && state(keeper).guardAt >= 0 && keeper.getXRot() < -art("mai_che").arg("pitch", 35)
                    && keeper.distanceTo(player) < art("mai_che").arg("radius", 4) && knows(keeper, "mai_che")) {
                Fx.send(keeper.serverLevel(), Fx.Kind.CLANG, null, null, keeper.position().add(0, 2.3, 0), keeper.position().add(0, 4, 0), 1.8, 2, keeper);
                Blade.practise(keeper, art("mai_che"));
                sound(keeper, SoundEvents.SHIELD_BLOCK, 1, 0.6f);
                gain(keeper, state(keeper), 1);
                return true;
            }
        }
        return false;
    }

    /** Đứng sau lưng một người đang thủ thì nhẹ đòn hơn. */
    static float sheltered(Player player, RpgMob mob) {
        for (Player keeper : player.level().players()) {
            if (keeper != player && guarding(keeper) && keeper.distanceTo(player) < 4 && PlayerCombat.facing(keeper, mob)
                    && keeper.distanceToSqr(mob) < player.distanceToSqr(mob)) {
                return 0.6f;
            }
        }
        return 1;
    }

    // ---- né

    /** @return true nếu cú né này đã thành một chiêu khác */
    static boolean dodging(ServerPlayer player) {
        String style = held(player);
        if (!HAMMER.equals(style)) {
            return false;
        }
        State s = state(player);
        Art art = art("che_lung");
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        LivingEntity friend = null;
        double best = 0.94;
        for (LivingEntity near : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(art.arg("far", 12)), e -> e != player && e.isAlive() && !(e instanceof net.minecraft.world.entity.monster.Enemy))) {
            Vec3 to = near.position().add(0, near.getBbHeight() * 0.5, 0).subtract(eye);
            double dot = to.normalize().dot(look);
            if (dot > best && to.length() > 2.5 && to.length() < art.arg("far", 12) && player.hasLineOfSight(near)) {
                best = dot;
                friend = near;
            }
        }
        RpgMob foe = friend == null ? null : player.level().getEntitiesOfClass(RpgMob.class, friend.getBoundingBox().inflate(9), RpgMob::isAlive).stream().min(java.util.Comparator.comparingDouble(friend::distanceToSqr)).orElse(null);
        if (foe == null || !knows(player, "che_lung") || !PlayerCombat.spend(player, PlayerCombat.state(player), 18)) {
            return false;
        }
        Vec3 out = foe.position().subtract(friend.position()).multiply(1, 0, 1).normalize(), at = friend.position().add(out.scale(1.5));
        Blade.practise(player, art);
        LivingEntity saved = friend;
        player.getAbilities(); // lao tới trong vài nhịp rồi quay mặt về phía quái
        Zones.start(player, 7, tick -> {
            Vec3 to = at.subtract(player.position());
            player.setDeltaMovement(to.x / (8 - tick), Math.max(0.05, to.y / (8 - tick)), to.z / (8 - tick));
            player.hurtMarked = true;
            player.fallDistance = 0;
            if (tick == 6) {
                PlayerCombat.ward(player, art.arg("ward", 0.5f), art.ticks("time", 80));
                if (saved instanceof Player other) {
                    PlayerCombat.ward(other, art.arg("ward", 0.5f), art.ticks("time", 80));
                }
                for (LivingEntity target : Skills.targets(player, player.position(), 7)) {
                    if (target instanceof RpgMob mob) {
                        mob.taunt(player, 120);
                    }
                }
                Fx.send(player.serverLevel(), Fx.Kind.CLANG, Element.LIGHT, null, player.position().add(0, 1.1, 0).add(out.scale(0.8)), player.position().add(0, 1.1, 0).add(out.scale(2)), 2, 2, player);
                sound(player, SoundEvents.SHIELD_BLOCK, 1, 0.7f);
            }
        });
        PlayerCombat.state(player).safeUntil = player.tickCount + 9;
        show(player, Show.BASH, 1);
        return true;
    }

    static float dodgeCost(Player player, float cost) {
        Art art = art("cuong_buoc");
        if (AXE.equals(held(player)) && player instanceof ServerPlayer server && player.getHealth() < player.getMaxHealth() * art.arg("low", 0.4f) && knows(server, "cuong_buoc")) {
            Blade.practise(server, art);
            return cost * art.arg("cost", 0.4f);
        }
        return cost;
    }

    static void dodge(ServerPlayer player, float forward) {
        State s = state(player);
        s.dodgedAt = player.tickCount;
        s.lunged = forward > 0;
        drop(player, s);
        if (s.spinAt >= 0) {
            s.pressAt = -1;
            stop(player, s);
        }
    }

    // ---- tuyệt kỹ

    public static boolean ultimate(ServerPlayer player) {
        String style = held(player);
        RpgData data = PlayerRpg.get(player);
        if (style == null || Training.rank(data, CombatData.STYLES.get(style)) != Training.Rank.MAIN && !guest(data, style) || data.van < PlayerCombat.ULTIMATE_COST) {
            return false;
        }
        State s = state(player);
        Art art = Art.ultimate(style);
        int now = player.tickCount;
        data.van -= PlayerCombat.ULTIMATE_COST;
        PlayerRpg.changed(player);
        Quests.event(player, "ultimate", art.id());
        show(player, Show.ART, new ArrayList<>(Art.ALL.keySet()).indexOf(art.id()));
        ServerLevel level = player.serverLevel();
        switch (style) {
            case HAMMER -> {
                float power = art.arg("power", 2.6f) + art.arg("more", 0.9f) * s.load / FULL * 2, radius = art.arg("radius", 6.5f);
                s.load = 0;
                sync(player, s);
                show(player, Show.SLAM, 2);
                PlayerCombat.state(player).safeUntil = now + 8;
                Zones.later(player, 5, () -> {
                    sound(player, SoundEvents.ANVIL_LAND, 1, 0.5f);
                    sound(player, SoundEvents.BLAZE_SHOOT, 1, 0.6f);
                    Fx.send(level, Fx.Kind.FORGE, Element.FIRE, null, player.position().add(0, 0.1, 0), player.position(), radius, 0, player);
                    for (LivingEntity target : Skills.targets(player, player.position(), radius)) {
                        Strike.of(power * force(player, style)).poise(40).element(Element.FIRE).hit(player, target, art.arg("push", 2.4f));
                    }
                });
            }
            case TOWER -> {
                Vec3 look = PlayerCombat.flat(player), at = player.position().add(look.scale(2));
                show(player, Show.SLAM, 2);
                wall(player, at, look, art.arg("half", 3.5f), art.ticks("time", 120), 1);
                for (LivingEntity target : Skills.targets(player, at.add(look.scale(1.5)), 3.6)) {
                    hit(player, style, target, art.arg("power", 1.6f), 30, 1.6, 0);
                }
            }
            case FIST -> {
                s.mountainUntil = now + art.ticks("time", 100);
                show(player, Show.ROAR, 1);
                sound(player, SoundEvents.RAVAGER_ROAR, 1, 0.5f);
                Fx.send(level, Fx.Kind.QUAKE, null, null, player.position().add(0, 0.1, 0), player.position(), 4, 0, player);
                for (LivingEntity target : Skills.targets(player, player.position(), 8)) {
                    if (target instanceof RpgMob mob) {
                        mob.taunt(player, 100);
                    }
                }
            }
            case FLAIL -> {
                float radius = art.arg("radius", 8);
                int time = art.ticks("time", 30);
                PlayerCombat.ward(player, 0.5f, time + 10);
                show(player, Show.SPIN, 3);
                Fx.send(level, Fx.Kind.SANDEYE, null, null, player.position(), player.position(), radius, time, player);
                sound(player, SoundEvents.TRIDENT_RIPTIDE_3, 1, 0.6f);
                Zones.start(player, time, tick -> {
                    for (LivingEntity target : Skills.targets(player, player.position(), radius)) {
                        Vec3 to = player.position().subtract(target.position()).multiply(1, 0, 1);
                        boolean boss = target instanceof RpgMob mob && mob.boss();
                        if (tick < time - 1) {
                            if (to.length() > 2 && !boss) {
                                Vec3 in = to.normalize().scale(art.arg("pull", 0.3f));
                                target.setDeltaMovement(in.x + to.z * 0.03, target.getDeltaMovement().y, in.z - to.x * 0.03);
                                target.hurtMarked = true;
                            }
                        } else {
                            hit(player, style, target, art.arg("power", 3.6f), 40, 2.2, 0);
                        }
                    }
                    if (tick == time - 1) {
                        show(player, Show.STOP, 1);
                        sound(player, SoundEvents.GENERIC_EXPLODE, 0.8f, 0.8f);
                        Fx.send(level, Fx.Kind.QUAKE, null, null, player.position().add(0, 0.1, 0), player.position(), 5, 0, player);
                    }
                });
            }
            default -> {
                s.bloodUntil = now + art.ticks("time", 100);
                s.blooded = false;
                show(player, Show.ROAR, 2);
                sound(player, SoundEvents.RAVAGER_ROAR, 1, 0.9f);
                Fx.send(level, Fx.Kind.CLANG, null, null, player.position().add(0, 1, 0), player.position(), 4, 8, player);
            }
        }
        return true;
    }

    // ---- mỗi nhịp

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        String style = held(player);
        State s = STATES.get(player.getUUID());
        if (s == null && style == null) {
            return;
        }
        s = state(player);
        int now = player.tickCount;
        s.step = s.was == null ? Vec3.ZERO : player.position().subtract(s.was);
        s.was = player.position();
        if (style == null) {
            if (s.guardAt >= 0 || s.spinAt >= 0 || s.load > 0) {
                s.guardAt = s.spinAt = s.pressAt = -1;
                s.load = 0;
                show(player, Show.DROP, 0);
                show(player, Show.STOP, 0);
                sync(player, s);
            }
            s.grabbed = null;
            return;
        }
        if (player.isSprinting()) {
            s.ranAt = now;
        }
        if (s.step.horizontalDistance() > 0.04 || s.guardAt < 0) {
            s.stillSince = now;
        }
        if (s.load > 0 && now - s.loadAt > WARM * (1 + 0.15f * mastery(player, style)) && now % 4 == 0) {
            s.load = Math.max(0, s.load - 0.14f);
            sync(player, s);
        }
        if (s.guardAt >= 0) {
            if (style.equals(HAMMER) && now >= s.hotUntil && now - s.stillSince >= art("ham_khien").ticks("hold", 40) && art(player, s, "ham_khien")) {
                s.hotUntil = now + art("ham_khien").ticks("time", 140);
                sound(player, SoundEvents.FIRECHARGE_USE, 0.5f, 0.6f);
                Fx.at(player.serverLevel(), Fx.Kind.HIT, Element.FIRE, null, front(player, 0.8), 1.4);
            } else if (style.equals(TOWER) && s.lean == AHEAD && now >= s.moveUntil && now - Math.max(s.leanAt, s.guardAt) >= art("lan_buoc").ticks("hold", 12) && s.load >= art("lan_buoc").arg("load", 2)
                    && !Blade.path(player, 3.5, 0.5).isEmpty() && art(player, s, "lan_buoc")) {
                march(player, s);
            }
        }
        if (s.grabbed != null) {
            carry(player, s);
        } else if (style.equals(FIST) && s.pressAt >= 0 && now - s.pressAt == art("tom_nem").ticks("hold", 7)) {
            grab(player, s);
        }
        if (s.spinAt >= 0) {
            spin(player, s);
        }
        if (s.flung != null && (style.equals(AXE) && now >= s.flungUntil || now >= s.flungUntil || s.flung.distanceTo(player.position()) > 40)) {
            recall(player, s, style);
        }
        if (s.bloodUntil > 0 && now >= s.bloodUntil) {
            s.bloodUntil = 0;
            if (!s.blooded) {
                player.setHealth(Math.min(player.getHealth(), player.getMaxHealth() * art("mau_nong").arg("left", 0.1f)));
                say(player, "Hết hơi rồi, người rã rời.");
            }
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && AXE.equals(held(player))) {
            State s = state(player);
            if (player.tickCount - s.bledAt > 200) {
                s.bled = 0;
            }
            if (player.tickCount < s.bloodUntil && event.getAmount() >= player.getHealth()) {
                event.setAmount(Math.max(0, player.getHealth() - 1));
            }
            s.bled += event.getAmount();
            s.bledAt = player.tickCount;
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && AXE.equals(held(player)) && event.getEntity() instanceof RpgMob) {
            State s = state(player);
            s.blooded = true;
            if (s.bled > 0 && player.tickCount - s.bledAt < 200 && art(player, s, "liem_vet")) {
                Art art = art("liem_vet");
                player.heal(Math.min(player.getMaxHealth() * art.arg("most", 0.1f), s.bled * art.arg("part", 0.35f)));
                s.bled = 0;
                Fx.at(player.serverLevel(), Fx.Kind.PUFF, Element.FIRE, null, player.position().add(0, 1, 0), 1.2);
            }
        }
    }

    /** Chôn chân tại chỗ: phím đi chỉ còn để chọn thế. */
    public static void root(ServerPlayer player, boolean on) {
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Stand(player.getId(), (byte) Show.ROOT.ordinal(), on ? 1 : 0));
    }

    /** Thế chân đang thủ, -1 là chưa giơ khiên. */
    public static int leaning(Player player) {
        return guarding(player) ? state(player).lean : -1;
    }

    /** Dồn đầy lực, chỉ dùng khi đo. */
    public static void full(Player player) {
        State s = state(player);
        s.load = FULL;
        s.loadAt = player.tickCount;
        if (player instanceof ServerPlayer server) {
            sync(server, s);
        }
    }

    static void forget(Player player) {
        STATES.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        forget(event.getEntity());
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        WALLS.clear();
    }
}
