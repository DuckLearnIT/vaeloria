package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.core.Breath;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Spots.Spot;
import io.github.ducklearnit.vaeloria.core.Tip;
import io.github.ducklearnit.vaeloria.item.RpgWeaponBase;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.platform.ItemData;
import io.github.ducklearnit.vaeloria.platform.LivingVisibilityEvent;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import io.github.ducklearnit.vaeloria.platform.ServerStoppedEvent;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lối đánh của Cung Thủ: vòng ngắm theo hơi thở, đầu tên, chỗ trúng, dao gọi về, nỏ ba nấc và bẫy. Số liệu ở hunts.json. */
public final class Hunt {
    /** DRAW: bắt đầu giữ chuột phải. LOOSE: thả, kèm số tick đã giữ. CANCEL: bỏ. LEFT: chuột trái. TIP: chọn đầu tên hay loại bẫy. TRACK: nhìn kỹ dấu chân, tay cầm gì cũng được. */
    public enum Act { DRAW, LOOSE, CANCEL, LEFT, TIP, TRACK }

    public static final String BOW = "truong_cung";
    public static final String SHORT = "doan_cung";
    public static final String KNIFE = "phi_dao";
    public static final String CROSS = "no";
    public static final String TRAP = "tho_bay";
    public static final int KNIVES = 6;
    public static final int TRAPS = 4;
    /** Nỏ nạp tới mỗi nấc. */
    public static final int[] NOTCHES = {11, 25, 42};
    /** Giữ dao quá chừng này là ném xòe. */
    public static final int FAN = 7;
    private static final int STUDY = 3;
    private static final int SIDE_ARTS = 3;

    public static final class State {
        public Tip tip = Tip.STEEL;
        public int trap;
        int drawAt = -1;
        int readyAt;
        /** Người chơi vừa đi được bao nhiêu trong một tick: máy chủ không giữ vận tốc của người chơi nên phải tự đo. */
        Vec3 step = Vec3.ZERO;
        Vec3 was;
        // né và di chuyển
        int dodgedAt = -100;
        char dodged;
        int slideUntil;
        int run;
        int ranAt = -100;
        // chỗ vừa trúng
        int lastTarget = -1;
        Spot lastSpot;
        int lastAt;
        int chain;
        // tuyệt kỹ
        int calmUntil;
        int calm;
        int windUntil;
        // dao
        final List<Shaft> knives = new ArrayList<>();
        int caughtAt = -100;
        boolean charged;
        int wireAt;
        // nỏ
        public int notch;
        float wound;
        int woundAt;
        boolean missed;
        public boolean twin;
        // bẫy
        final List<Snare> snares = new ArrayList<>();
        final Set<Integer> lured = new HashSet<>();
        private VaeloriaNetwork.Quiver sent;
    }

    private record Oil(ServerLevel level, Vec3 at, double radius, int until, ServerPlayer by) {}

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();
    private static final List<Oil> OILS = new ArrayList<>();

    private Hunt() {}

    public static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    public static boolean is(String style) {
        CombatData.Style s = style == null ? null : CombatData.STYLES.get(style);
        return s != null && s.kind().equals("hunt");
    }

    /** @return mã vũ khí Cung Thủ đang cầm, null nếu không phải */
    public static String held(Player player) {
        return player.getMainHandItem().getItem() instanceof RpgWeaponBase weapon && is(weapon.styleId()) ? weapon.styleId() : null;
    }

    /** Hai loại cung và nỏ có dây, dây thì mòn. */
    public static boolean strung(String style) {
        return BOW.equals(style) || SHORT.equals(style) || CROSS.equals(style);
    }

    private static boolean guest(RpgData data, String style) {
        return data.flags.contains(Blade.YARD) && (KNIFE.equals(style) || CROSS.equals(style) || TRAP.equals(style));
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

    /** Đang ở đúng tình huống của một chiêu. Biết rồi thì dùng được; chưa biết thì làm vài lần là tự ngộ ra. */
    private static boolean art(ServerPlayer player, String id) {
        RpgData data = PlayerRpg.get(player);
        Art art = Art.ALL.get(id);
        if (usable(data, art.style()).contains(id)) {
            return true;
        }
        List<Art> all = Art.of(art.style());
        if (!data.arts.containsKey(id) && allowed(data, art.style(), all.indexOf(art))) {
            int seen = data.studies.merge("hunt:" + id, 1, Integer::sum);
            if (seen >= STUDY) {
                Blade.learn(player, art, "Làm mãi rồi tay tự nhớ.");
            }
        }
        return false;
    }

    private static Art art(String id) {
        return Art.ALL.get(id);
    }

    private static void used(ServerPlayer player, String id) {
        Blade.practise(player, art(id));
        Quests.event(player, "skill", id);
    }

    private static float skilled(ServerPlayer player, String id) {
        return art(id).arg("power", 1) * (1 + 0.02f * Blade.rank(player, art(id)));
    }

    /** Hệ số cân bằng giữa năm loại, chỉnh theo số đo. */
    private static float tune(String style) {
        return switch (style) {
            case SHORT -> 1.25f;
            case KNIFE -> 0.66f;
            case CROSS -> 0.62f;
            case TRAP -> 1.02f;
            default -> 2.2f;
        };
    }

    private static float force(ServerPlayer player, String style) {
        float wet = strung(style) && player.isInWaterOrRain() && !waxed(player.getMainHandItem()) ? 0.94f : 1;
        return tune(style) * Edge.factor(player.getMainHandItem()) * Training.power(player, CombatData.STYLES.get(style)) * wet;
    }

    private static boolean waxed(ItemStack stack) {
        return ItemData.read(stack).getBoolean("vaeloria_wax");
    }

    public static int steady(Player player, String style) {
        return Math.min(4, PlayerRpg.get(player).mastery.getOrDefault(style, 0) / 120) + (player.isCrouching() ? 1 : 0);
    }

    /** Kéo nhanh hơn bao nhiêu lần. */
    private static float haste(ServerPlayer player, State s, String style) {
        float fast = player.tickCount < s.windUntil ? 2 : 1;
        if (SHORT.equals(style) && s.run > 0) {
            fast *= 1 + art("chay_vong").arg("faster", 0.08f) * s.run;
        }
        return player.tickCount < s.calmUntil && s.calm > 0 ? 1.6f : fast;
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        PlayerCombat.sound(player, sound, volume, pitch);
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    /** Gió chung của cả thế giới, đổi chậm. */
    public static Vec3 wind(Level level) {
        double t = level.getGameTime() / 2400.0, a = Math.sin(t) * 2.2 + Math.sin(t * 0.37) * 3;
        double force = 0.5 + 0.5 * Math.sin(t * 1.7);
        return new Vec3(Math.cos(a) * force, 0, Math.sin(a) * force);
    }

    // ---- việc tay

    public static void act(ServerPlayer player, Act act, int value) {
        if (act == Act.TRACK) {
            Tracks.read(player);
            return;
        }
        String style = held(player);
        if (style == null || player.isSpectator()) {
            return;
        }
        State s = state(player);
        int now = player.tickCount;
        switch (act) {
            case TIP -> {
                if (TRAP.equals(style)) {
                    s.trap = Math.floorMod(value, Snare.Kind.values().length);
                } else {
                    s.tip = Tip.at(value);
                }
            }
            case CANCEL -> {
                s.drawAt = -1;
                show(player, 1, 0);
            }
            case DRAW -> {
                if (TRAP.equals(style) && player.isCrouching()) {
                    place(player, s);
                    return;
                }
                if (s.drawAt >= 0) {
                    return;
                }
                s.drawAt = now;
                s.woundAt = now;
                s.missed = false;
                if (KNIFE.equals(style) && now - s.caughtAt <= 7 && art(player, "chup_dao")) {
                    s.charged = true;
                    used(player, "chup_dao");
                    Fx.at(player.serverLevel(), Fx.Kind.HIT, Element.LIGHT, null, player.getEyePosition().add(player.getLookAngle().scale(0.8)), 0.5);
                }
                if (BOW.equals(style) || SHORT.equals(style)) {
                    sound(player, SoundEvents.CROSSBOW_LOADING_START.value(), 0.35f, SHORT.equals(style) ? 1.7f : 1.15f);
                }
                show(player, 0, Math.round(100 * haste(player, s, style)));
            }
            case LOOSE -> {
                if (s.drawAt < 0) {
                    return;
                }
                int real = now - s.drawAt, held = Mth.clamp(value, real - 4, real + 4);
                s.drawAt = -1;
                switch (style) {
                    case BOW, SHORT -> bow(player, s, style, held);
                    case KNIFE -> knife(player, s, held);
                    case CROSS -> settle(player, s);
                    default -> spear(player, s, held);
                }
            }
            case LEFT -> {
                switch (style) {
                    case BOW, SHORT -> kick(player, s, style);
                    case KNIFE -> recall(player, s);
                    case CROSS -> {
                        if (s.drawAt >= 0) {
                            crank(player, s);
                        } else {
                            bolt(player, s);
                        }
                    }
                    default -> tug(player, s);
                }
            }
        }
    }

    private static Tip spendTip(ServerPlayer player, State s) {
        Tip tip = s.tip;
        if (tip == Tip.STEEL) {
            return tip;
        }
        Item item = item(tip);
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) {
                player.getInventory().getItem(i).shrink(1);
                return tip;
            }
        }
        if (guest(PlayerRpg.get(player), held(player))) { // trong chỗ tập thì được dùng thử mọi đầu tên
            return tip;
        }
        say(player, "Hết " + tip.title.toLowerCase(java.util.Locale.ROOT) + ", bắn đầu thép.");
        s.tip = Tip.STEEL;
        return Tip.STEEL;
    }

    public static Item item(Tip tip) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("vaeloria", tip.item));
    }

    public static int stock(Player player, Tip tip) {
        return tip == Tip.STEEL ? 999 : player.getInventory().countItem(item(tip));
    }

    static void pick(ServerPlayer player, Tip tip) {
        if (!player.getInventory().add(new ItemStack(item(tip)))) {
            player.drop(new ItemStack(item(tip)), false);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.3f, 1.4f);
    }

    private static Vec3 muzzle(ServerPlayer player) {
        return player.getEyePosition().add(player.getLookAngle().scale(0.4)).add(0, -0.1, 0);
    }

    /** Hướng bắn để mũi tên đi vào đúng chỗ tâm màn hình chỉ tới, đã bù cho độ rơi ở tầm gần. */
    private static Vec3 aim(ServerPlayer player, Vec3 from, float turn) {
        Vec3 look = player.getLookAngle().yRot((float) Math.toRadians(-turn)), eye = player.getEyePosition();
        return eye.add(look.scale(28)).subtract(from);
    }

    private static boolean moving(ServerPlayer player) {
        return state(player).step.horizontalDistance() > 0.06;
    }

    /** Đang chạy ngang so với hướng nhìn. */
    private static boolean sideways(ServerPlayer player) {
        Vec3 step = state(player).step, look = PlayerCombat.flat(player);
        double across = Math.abs(step.x * look.z - step.z * look.x), along = Math.abs(step.x * look.x + step.z * look.z);
        return across > 0.1 && across > along * 0.7;
    }

    // ---- trường cung và đoản cung

    private static void bow(ServerPlayer player, State s, String style, int held) {
        int now = player.tickCount;
        boolean longbow = BOW.equals(style);
        Breath breath = Breath.of(style).faster(haste(player, s, style));
        if (held < breath.draw() * 0.35f || now < s.readyAt) {
            show(player, 1, 0);
            return;
        }
        int steady = steady(player, style);
        boolean calm = now < s.calmUntil && s.calm > 0, full = held >= breath.draw();
        float ring = calm ? 0 : breath.ring(held, steady), pull = breath.pull(held);
        boolean perfect = calm || breath.perfect(held, steady);
        PlayerCombat.State body = PlayerCombat.state(player);
        float cost = (longbow ? 11 : 5.5f) * pull * (perfect ? 0.6f : 1) * (now < s.windUntil ? 0 : 1);
        boolean tired = body.stamina < cost;
        body.stamina = Math.max(0, body.stamina - cost);
        body.restAt = Math.max(body.restAt, now + 10);
        if (tired) {
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("tired", player.getId(), 0));
        }
        float power = force(player, style) * (0.15f + 0.85f * pull * pull) * (1 - 0.24f * Math.min(1, ring)) * (perfect ? 1.1f : 1) * (tired ? 0.7f : 1);
        float shake = Math.min(1.2f, ring) * (longbow ? 1.7f : 1.9f) + (tired ? 2 : 0) + (longbow && moving(player) ? 1.2f : 0);
        float speed = (longbow ? 3.1f : 2.5f) * (0.35f + 0.65f * pull);
        Tip tip = spendTip(player, s);
        List<String> arts = new ArrayList<>();
        int count = 1, every = 0, pierce = 0;
        float spread = 0, keep = 1;
        if (longbow) {
            if (full && player.getXRot() < -42 && art(player, "cau_vong")) {
                rainbow(player, s, power, tip);
                finish(player, s, style, perfect, 8);
                return;
            }
            if (full && player.isCrouching()) {
                if (art(player, "quy_ban")) {
                    arts.add("quy_ban");
                    power *= skilled(player, "quy_ban");
                    speed *= 1.2f;
                    shake *= 0.4f;
                }
                if (lined(player) && art(player, "xuyen_hang")) {
                    arts.add("xuyen_hang");
                    pierce = art("xuyen_hang").ticks("count", 3) - 1;
                    keep = art("xuyen_hang").arg("keep", 0.85f);
                }
            }
            if (perfect && !calm && breath.turn(held) == 2 && art(player, "nin_tho")) {
                arts.add("nin_tho");
                power *= skilled(player, "nin_tho");
            }
            if (calm) {
                s.calm--;
                power *= art("mot_hoi").arg("power", 1.7f);
            }
        } else {
            boolean fresh = now - s.dodgedAt < 24;
            if (player.isPassenger() && full && behind(player)) {
                if (art(player, "ngoai_lai")) {
                    arts.add("ngoai_lai");
                    power *= skilled(player, "ngoai_lai");
                }
            } else if (now < s.slideUntil) {
                arts.add("truot_goi");
                power *= skilled(player, "truot_goi");
            } else if (fresh && (s.dodged == '<' || s.dodged == '>') && art(player, "ba_mui_lien")) {
                arts.add("ba_mui_lien");
                count = art("ba_mui_lien").ticks("count", 3);
                every = 3;
                power *= skilled(player, "ba_mui_lien");
                s.dodgedAt = -100;
            } else if (fresh && s.dodged == '^') {
                arts.add("xoay_nguoi"); // có vào lưng hay không thì lúc trúng mới biết
            } else if (!player.onGround() && !player.isPassenger() && !player.isInWater() && full && art(player, "nhay_ban")) {
                arts.add("nhay_ban");
                count = art("nhay_ban").ticks("count", 2);
                every = 2;
                power *= skilled(player, "nhay_ban");
            } else if (held >= breath.draw() + breath.breath() * 1.15f && !player.isCrouching() && art(player, "ba_ngon")) {
                arts.add("ba_ngon");
                count = art("ba_ngon").ticks("count", 3);
                spread = art("ba_ngon").arg("spread", 9);
                power *= skilled(player, "ba_ngon");
            }
            // chạy ngang mà bắn liên tục thì tay nhanh dần
            if (sideways(player) && full && art(player, "chay_vong")) {
                s.run = now - s.ranAt < 40 ? Math.min(art("chay_vong").ticks("most", 5), s.run + 1) : 1;
                s.ranAt = now;
                if (s.run > 1) {
                    arts.add("chay_vong");
                }
            } else {
                s.run = 0;
            }
        }
        float each = power;
        for (int i = 0; i < count; i++) {
            float turn = (i - (count - 1) / 2f) * spread;
            int through = pierce;
            float left = keep, off = shake, fast = speed;
            Tip one = i == 0 ? tip : Tip.STEEL;
            Zones.later(player, i * every, () -> {
                Vec3 from = muzzle(player);
                Shaft shaft = Shaft.make(player, longbow ? Shaft.Look.ARROW : Shaft.Look.SHORT, one, from, aim(player, from, turn), fast * one.speed, longbow ? 0.032 : 0.045, off);
                shaft.power = each * one.power;
                shaft.poise = longbow ? 16 * pull : 6;
                shaft.van = longbow ? 13 : 6;
                shaft.push = longbow ? 0.25f : 0;
                shaft.perfect = perfect;
                shaft.pierce = one == Tip.PIERCE ? Math.max(1, through) : through;
                shaft.keep = one == Tip.PIERCE ? Math.max(left == 1 ? 0.8f : 0, left) : left;
                shaft.arts.addAll(arts);
                shaft.glow(calm ? 0xA0E8FF : perfect ? 0xFFF0C0 : 0);
                shaft.launch();
                sound(player, SoundEvents.ARROW_SHOOT, 0.8f, (longbow ? 0.75f : 1.15f) + 0.25f * pull);
            });
        }
        name(player, arts);
        finish(player, s, style, perfect, longbow ? 5 : 3);
    }

    private static void finish(ServerPlayer player, State s, String style, boolean perfect, int rest) {
        s.readyAt = player.tickCount + rest;
        if (strung(style)) {
            Edge.wear(player.getMainHandItem(), player.isInWaterOrRain() && !waxed(player.getMainHandItem()) ? 2 : 1);
        }
        if (perfect) {
            Quests.event(player, "breath", "any");
        }
        show(player, 2, perfect ? 1 : 0);
    }

    /** Tên chiêu hiện dưới tâm ngắm, lấy chiêu khó nhất. */
    private static void name(ServerPlayer player, List<String> arts) {
        if (!arts.isEmpty() && !arts.get(arts.size() - 1).equals("xoay_nguoi")) {
            announce(player, arts.get(arts.size() - 1));
        }
    }

    private static void announce(ServerPlayer player, String id) {
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("art:" + id, player.getId(), 0));
    }

    private static boolean behind(ServerPlayer player) {
        float yaw = player.getVehicle() == null ? 0 : player.getVehicle().getYRot();
        return Math.abs(Mth.wrapDegrees(player.getYRot() - yaw)) > 100;
    }

    /** Có ít nhất hai con nằm trên đường ngắm. */
    private static boolean lined(ServerPlayer player) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        return player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(26), m -> {
            Vec3 to = m.position().add(0, m.getBbHeight() * 0.5, 0).subtract(eye);
            double far = to.dot(look);
            return m.isAlive() && far > 1 && far < 26 && to.subtract(look.scale(far)).horizontalDistance() < 0.5 + m.getBbWidth() / 2;
        }).size() >= 2;
    }

    /** Tên bắn lên trời rồi rơi xuống đầu đám quái phía trước. */
    private static void rainbow(ServerPlayer player, State s, float power, Tip tip) {
        ServerLevel level = player.serverLevel();
        Vec3 look = PlayerCombat.flat(player);
        double far = Mth.clampedMap(player.getXRot(), -42, -85, 24, 7);
        Vec3 spot = player.position().add(look.scale(far));
        RpgMob best = null;
        for (RpgMob mob : level.getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(30), RpgMob::isAlive)) {
            Vec3 to = mob.position().subtract(player.position()).multiply(1, 0, 1);
            if (to.length() > 4 && to.normalize().dot(look) > 0.9 && (best == null || mob.position().distanceToSqr(spot) < best.position().distanceToSqr(spot))) {
                best = mob;
            }
        }
        Vec3 at = best != null ? best.position() : floor(level, spot.add(0, 6, 0), 20);
        double radius = art("cau_vong").arg("radius", 3.2f);
        int count = art("cau_vong").ticks("count", 6);
        for (int i = 0; i < 3; i++) { // vài mũi bay lên cho thấy
            Vec3 from = muzzle(player);
            Shaft up = Shaft.make(player, Shaft.Look.ARROW, i == 0 ? tip : Tip.STEEL, from, look.scale(0.35).add(0, 1, 0), 3.2, 0.02, 4);
            up.struck.add(-1);
            up.power = 0;
            up.fuse(14, () -> { });
            up.launch();
        }
        sound(player, SoundEvents.ARROW_SHOOT, 1, 0.8f);
        io.github.ducklearnit.vaeloria.magic.PropEntity.rune(level, Element.WIND, null, "zone", at, radius, 2, false, 46, 0);
        float each = power * skilled(player, "cau_vong");
        for (int i = 0; i < count; i++) {
            int n = i;
            Zones.later(player, 18 + i * 3, () -> {
                double a = player.getRandom().nextDouble() * Math.PI * 2, r = n == 0 ? 0 : Math.sqrt(player.getRandom().nextDouble()) * radius * 0.7;
                List<LivingEntity> near = Skills.targets(player, at, radius);
                Vec3 to = near.isEmpty() || n % 3 == 2 ? at.add(Math.cos(a) * r, 0, Math.sin(a) * r) : near.get(n % near.size()).position();
                Shaft down = Shaft.make(player, Shaft.Look.ARROW, n == 0 ? tip : Tip.STEEL, to.add(-look.x * 3, 10, -look.z * 3), new Vec3(look.x * 3, -10, look.z * 3), 2.9, 0.03, 0.6f);
                down.power = each;
                down.van = 4;
                down.poise = 9;
                down.arts.add("cau_vong");
                down.launch();
            });
        }
        announce(player, "cau_vong");
    }

    static Vec3 floor(Level level, Vec3 from, double deep) {
        return level.clip(new ClipContext(from, from.add(0, -deep, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, net.minecraft.world.phys.shapes.CollisionContext.empty())).getLocation();
    }

    private static void kick(ServerPlayer player, State s, String style) {
        int now = player.tickCount;
        if (now < s.readyAt) {
            return;
        }
        PlayerCombat.State body = PlayerCombat.state(player);
        LivingEntity near = null;
        for (LivingEntity target : Blade.path(player, 2.9, 0.4)) {
            near = near == null ? target : near;
        }
        if (near == null || !PlayerCombat.spend(player, body, 9)) {
            return;
        }
        s.drawAt = -1;
        s.readyAt = now + 16;
        boolean art = BOW.equals(style) && art(player, "da_lui");
        float power = art("da_lui").arg("power", 0.5f) * 1.1f;
        Strike.of(power).poise(art ? 24 : 12).van(4).hit(player, near, art ? art("da_lui").arg("push", 1.6f) : 0.6);
        if (near instanceof RpgMob mob && art) {
            mob.foil();
        }
        sound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.9f, 1);
        Fx.at(player.serverLevel(), Fx.Kind.HIT, Element.LIGHT, null, near.position().add(0, near.getBbHeight() * 0.5, 0), 0.7);
        if (art) {
            Vec3 back = PlayerCombat.flat(player).scale(-art("da_lui").arg("back", 0.75f));
            push(player, new Vec3(back.x, 0.3, back.z));
            body.safeUntil = Math.max(body.safeUntil, now + 5);
            used(player, "da_lui");
            announce(player, "da_lui");
        }
        show(player, 3, 0);
    }

    private static void push(ServerPlayer player, Vec3 way) {
        player.setDeltaMovement(way);
        player.hurtMarked = true;
    }

    // ---- phi đao

    public static int inHand(State s) {
        return Math.max(0, KNIVES - s.knives.size());
    }

    private static void knife(ServerPlayer player, State s, int held) {
        int now = player.tickCount, have = inHand(s);
        if (now < s.readyAt) {
            return;
        }
        if (have == 0) {
            say(player, "Hết dao. Chuột trái để gọi về.");
            return;
        }
        boolean fan = held >= FAN && have > 1 && art(player, "xoe_quat");
        int count = fan ? Math.min(have, art("xoe_quat").ticks("count", 3)) : 1;
        PlayerCombat.State body = PlayerCombat.state(player);
        float cost = fan ? 9 : 4;
        boolean tired = body.stamina < cost;
        body.stamina = Math.max(0, body.stamina - cost);
        body.restAt = Math.max(body.restAt, now + 6);
        float power = force(player, KNIFE) * skilled(player, fan ? "xoe_quat" : "phi_thang") * (s.charged ? art("chup_dao").arg("power", 1.5f) : 1) * (tired ? 0.7f : 1);
        for (int i = 0; i < count; i++) {
            throwKnife(player, s, power, (i - (count - 1) / 2f) * art("xoe_quat").arg("spread", 8), s.charged, fan ? "xoe_quat" : "phi_thang");
        }
        s.charged = false;
        s.readyAt = now + (fan ? 11 : 6);
        sound(player, SoundEvents.TRIDENT_THROW.value(), 0.5f, 1.8f);
        if (fan) {
            announce(player, "xoe_quat");
        }
        show(player, 2, fan ? 2 : 0);
    }

    private static void throwKnife(ServerPlayer player, State s, float power, float turn, boolean charged, String art) {
        Vec3 from = muzzle(player);
        Shaft knife = Shaft.make(player, Shaft.Look.KNIFE, Tip.STEEL, from, aim(player, from, turn), charged ? 2.7 : 2.1, 0.022, moving(player) ? 0.5f : 0.25f);
        knife.power = power;
        knife.poise = 5;
        knife.van = 4;
        knife.arts.add(art);
        knife.glow(charged ? 0xFFE0A0 : 0);
        knife.launch();
        s.knives.add(knife);
    }

    private static void recall(ServerPlayer player, State s) {
        if (s.knives.isEmpty() || player.tickCount < s.readyAt) {
            return;
        }
        s.readyAt = player.tickCount + 4;
        float power = force(player, KNIFE) * skilled(player, "goi_dao");
        boolean any = false;
        for (Shaft knife : List.copyOf(s.knives)) {
            if (knife.returning()) {
                continue;
            }
            any = true;
            LivingEntity host = knife.host() instanceof LivingEntity living ? living : null;
            knife.power = power;
            knife.recall();
            if (host != null) { // rút ra khỏi vết thương
                knife.struck.add(host.getId());
                slash(player, knife, host, knife.position(), player.position().subtract(knife.position()).normalize());
            }
        }
        if (any) {
            sound(player, SoundEvents.TRIDENT_RETURN, 0.7f, 1.6f);
            show(player, 4, 0);
            Quests.event(player, "skill", "goi_dao");
        }
    }

    /** Dao cắt ngang trên đường bay về. */
    static void slash(ServerPlayer player, Shaft knife, LivingEntity target, Vec3 at, Vec3 way) {
        if (hurt(player, target, knife.power, 4, 2, 0, null, null)) {
            used(player, "goi_dao");
            Fx.send(player.serverLevel(), Fx.Kind.SPARK, null, null, at, at.add(way), 0.7, 3, target);
        }
    }

    static void caught(ServerPlayer player, Shaft knife) {
        State s = state(player);
        s.knives.remove(knife);
        s.caughtAt = player.tickCount;
        sound(player, SoundEvents.ITEM_PICKUP, 0.25f, 1.9f);
    }

    /** Né lúc đang nhắm vào một con dao đang cắm: lướt tới đó. */
    private static boolean follow(ServerPlayer player, State s) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        Shaft best = null;
        double good = 0.985;
        for (Shaft knife : s.knives) {
            Vec3 to = knife.position().subtract(eye);
            double dot = to.normalize().dot(look);
            if (!knife.flying() && to.length() > 2.5 && to.length() < art("theo_dao").arg("far", 16) && dot > good - 0.03 / to.length()) {
                good = dot;
                best = knife;
            }
        }
        if (best == null || !art(player, "theo_dao") || !PlayerCombat.spend(player, PlayerCombat.state(player), 14)) {
            return false;
        }
        Shaft knife = best;
        Vec3 start = player.position();
        PlayerCombat.state(player).safeUntil = player.tickCount + 9;
        Fx.send(player.serverLevel(), Fx.Kind.TRAIL, Element.WIND, null, start, start, 1, 10, player);
        sound(player, SoundEvents.PHANTOM_FLAP, 0.7f, 1.6f);
        Zones.start(player, 9, tick -> {
            Vec3 to = knife.position().subtract(player.position().add(0, 0.6, 0));
            if (knife.isRemoved() || to.length() < 1.6 || tick == 8) {
                push(player, player.getDeltaMovement().scale(0.25).add(0, 0.12, 0));
                if (!knife.isRemoved() && to.length() < 3) {
                    knife.recall();
                }
                return;
            }
            push(player, to.normalize().scale(Math.min(1.9, to.length() / 2.2)));
            player.fallDistance = 0;
        });
        used(player, "theo_dao");
        announce(player, "theo_dao");
        return true;
    }

    /** Sợi dây mảnh giữa hai con dao cắm dưới đất: quái bước qua thì vấp. */
    private static void wires(ServerPlayer player, State s) {
        if (player.tickCount < s.wireAt || s.knives.size() < 2) {
            return;
        }
        double far = art("day_manh").arg("far", 6);
        for (int i = 0; i < s.knives.size(); i++) {
            for (int j = i + 1; j < s.knives.size(); j++) {
                Shaft a = s.knives.get(i), b = s.knives.get(j);
                if (!a.grounded() || !b.grounded() || a.distanceTo(b) > far || a.distanceTo(b) < 1) {
                    continue;
                }
                if (player.tickCount % 10 == 0) {
                    Fx.send(player.serverLevel(), Fx.Kind.TETHER, Element.LIGHT, null, a.position().add(0, 0.12, 0), b.position().add(0, 0.12, 0), 0.5, 11, null);
                }
                for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, new net.minecraft.world.phys.AABB(a.position(), b.position()).inflate(0.4, 0.8, 0.4), RpgMob::isAlive)) {
                    if (gap(mob.position(), a.position(), b.position()) < 0.3 + mob.getBbWidth() / 2 && art(player, "day_manh")) {
                        s.wireAt = player.tickCount + 110;
                        trip(mob, art("day_manh").ticks("stun", 24));
                        hurt(player, mob, force(player, KNIFE) * skilled(player, "day_manh"), 14, 3, 0, null, null);
                        used(player, "day_manh");
                        announce(player, "day_manh");
                        return;
                    }
                }
            }
        }
    }

    private static double gap(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a).multiply(1, 0, 1), ap = p.subtract(a).multiply(1, 0, 1);
        double t = Mth.clamp(ap.dot(ab) / Math.max(0.01, ab.lengthSqr()), 0, 1);
        return ap.subtract(ab.scale(t)).length();
    }

    private static void trip(RpgMob mob, int ticks) {
        mob.foil();
        mob.woes().stun(ticks);
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.3, 1, 0.3));
    }

    // ---- nỏ

    /** Đang nạp: bấm chuột trái đúng lúc dây khớp nấc thì lên luôn nấc kế. */
    private static void crank(ServerPlayer player, State s) {
        if (s.missed || s.notch >= 3 || !art(player, "nap_nhip")) {
            return;
        }
        float at = s.wound;
        int window = art("nap_nhip").ticks("window", 3) + Math.min(1, steady(player, CROSS) / 2);
        for (int i = 0; i < 3; i++) {
            if (Math.abs(at - NOTCHES[i]) <= window) {
                int to = Math.min(2, i + 1);
                s.wound = Math.max(at, NOTCHES[to]);
                sound(player, SoundEvents.CROSSBOW_LOADING_END.value(), 0.9f, 1.5f);
                used(player, "nap_nhip");
                show(player, 5, 1);
                return;
            }
        }
        s.missed = true; // lỡ nhịp thì lần nạp này phải kéo tay tới hết
        s.wound = Math.max(0, at - 5);
        sound(player, SoundEvents.CROSSBOW_HIT, 0.6f, 0.6f);
        show(player, 5, 0);
    }

    private static int notch(float wound) {
        int n = 0;
        while (n < 3 && wound >= NOTCHES[n]) {
            n++;
        }
        return n;
    }

    /** Buông cần nạp: dây tụt về nấc đã khớp. */
    private static void settle(ServerPlayer player, State s) {
        s.wound = s.notch == 0 ? 0 : NOTCHES[s.notch - 1];
        show(player, 1, s.notch);
    }

    private static boolean propped(ServerPlayer player) {
        Vec3 look = PlayerCombat.flat(player);
        BlockPos low = BlockPos.containing(player.position().add(look.scale(0.9)).add(0, 0.4, 0));
        Level level = player.level();
        return !level.getBlockState(low).getCollisionShape(level, low).isEmpty() && level.getBlockState(low.above()).getCollisionShape(level, low.above()).isEmpty();
    }

    private static void bolt(ServerPlayer player, State s) {
        int now = player.tickCount, n = s.notch;
        if (now < s.readyAt) {
            return;
        }
        if (n == 0) {
            say(player, "Nỏ chưa nạp. Giữ chuột phải để nạp.");
            sound(player, SoundEvents.DISPENSER_FAIL, 0.5f, 1.4f);
            s.readyAt = now + 8;
            return;
        }
        float power = force(player, CROSS) * (player.isInWaterOrRain() ? 1 : 1);
        List<String> arts = new ArrayList<>();
        Tip tip = spendTip(player, s);
        boolean anchor = tip == Tip.ROPE && art(player, "ban_neo"), back = now - s.dodgedAt < 24 && s.dodged == 'v', prop = propped(player);
        String main = anchor ? "ban_neo" : n == 1 ? "ban_gan" : n == 2 ? "pha_giap" : "ten_ho_phach";
        boolean know = art(player, main);
        power *= anchor ? 1.2f : art(main).arg("power", 1) * (1 + 0.02f * Blade.rank(player, art(main)));
        if (know) {
            arts.add(main);
        }
        float shake = 0.4f + (moving(player) ? 0.9f : 0);
        if (prop && art(player, "tua_no")) {
            arts.add("tua_no");
            power *= skilled(player, "tua_no");
            shake = 0;
        }
        if (back && art(player, "giat_lui")) {
            arts.add("giat_lui");
            power *= skilled(player, "giat_lui");
            Vec3 off = PlayerCombat.flat(player).scale(-art("giat_lui").arg("back", 0.9f));
            push(player, new Vec3(off.x, 0.32, off.z));
            s.dodgedAt = -100;
        } else if (!prop) {
            Vec3 off = PlayerCombat.flat(player).scale(-0.06 * n);
            player.push(off.x, 0, off.z);
            player.hurtMarked = true;
        }
        boolean two = s.twin && n == 3 && art(player, "hai_canh");
        if (two) {
            arts.add("hai_canh");
            power *= skilled(player, "hai_canh");
        }
        Vec3 from = muzzle(player);
        for (int i = 0; i < (two ? 2 : 1); i++) {
            Shaft bolt = Shaft.make(player, n == 3 && !anchor ? Shaft.Look.AMBER : Shaft.Look.BOLT, i == 0 ? tip : Tip.STEEL, from, aim(player, from, two ? (i - 0.5f) * art("hai_canh").arg("spread", 5) : 0), (n == 1 ? 2.2 : 3.4) * tip.speed, 0.03, shake);
            bolt.power = power * tip.power;
            bolt.poise = 8 + 8 * n;
            bolt.push = n == 1 ? know ? art("ban_gan").arg("push", 1.6f) : 0.5f : 0.2f;
            bolt.van = two ? 4 + 3 * n : 5 + 5 * n;
            bolt.pierce = tip == Tip.PIERCE ? 1 : 0;
            bolt.keep = 0.8f;
            bolt.arts.addAll(arts);
            bolt.glow(n == 3 ? 0xFFB040 : 0);
            bolt.launch();
        }
        sound(player, SoundEvents.CROSSBOW_SHOOT, 0.9f, n == 3 ? 0.75f : 1);
        name(player, arts);
        s.notch = 0;
        s.wound = 0;
        s.twin = false;
        finish(player, s, CROSS, prop, 6);
    }

    // ---- lao và bẫy

    private static void spear(ServerPlayer player, State s, int held) {
        int now = player.tickCount;
        Breath breath = Breath.of(TRAP);
        if (held < breath.draw() * 0.35f || now < s.readyAt) {
            show(player, 1, 0);
            return;
        }
        int steady = steady(player, TRAP);
        float pull = breath.pull(held), ring = breath.ring(held, steady);
        boolean perfect = breath.perfect(held, steady);
        PlayerCombat.State body = PlayerCombat.state(player);
        float cost = 11 * pull;
        boolean tired = body.stamina < cost;
        body.stamina = Math.max(0, body.stamina - cost);
        body.restAt = Math.max(body.restAt, now + 10);
        Vec3 from = muzzle(player);
        Shaft spear = Shaft.make(player, Shaft.Look.SPEAR, Tip.STEEL, from, aim(player, from, 0), 1.1 + 1.3 * pull, 0.05, Math.min(1.1f, ring) * 1.5f);
        spear.power = force(player, TRAP) * skilled(player, "phong_lao") * (0.2f + 0.8f * pull * pull) * (1 - 0.22f * Math.min(1, ring)) * (perfect ? 1.1f : 1) * (tired ? 0.7f : 1);
        spear.poise = 22 * pull;
        spear.van = 13;
        spear.push = 0.4f;
        spear.perfect = perfect;
        spear.arts.add("phong_lao");
        if (perfect && art(player, "lao_neo")) {
            spear.arts.add("lao_neo");
            announce(player, "lao_neo");
        }
        spear.glow(perfect ? 0xFFF0C0 : 0);
        spear.launch();
        sound(player, SoundEvents.TRIDENT_THROW.value(), 0.9f, 0.85f);
        finish(player, s, TRAP, perfect, 9);
    }

    private static void place(ServerPlayer player, State s) {
        int now = player.tickCount;
        Snare.Kind kind = Snare.Kind.values()[s.trap];
        if (now < s.readyAt) {
            return;
        }
        HitResult hit = player.pick(5.5, 1, false);
        if (!(hit instanceof BlockHitResult ground) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        Level level = player.level();
        BlockPos on = ground.getDirection().getAxis().isVertical() ? ground.getBlockPos() : ground.getBlockPos().relative(ground.getDirection()).below();
        Vec3 at = new Vec3(ground.getLocation().x, on.getY() + 1, ground.getLocation().z);
        BlockState soil = level.getBlockState(on);
        if (soil.getCollisionShape(level, on).isEmpty() || !level.getBlockState(on.above()).getCollisionShape(level, on.above()).isEmpty()) {
            say(player, "Chỗ này không đặt được.");
            return;
        }
        at = new Vec3(at.x, on.getY() + soil.getCollisionShape(level, on).max(net.minecraft.core.Direction.Axis.Y), at.z);
        if (kind != Snare.Kind.JAW && !art(player, kind.art)) {
            say(player, kind.title + ": bạn chưa quen tay, lắp mãi không xong.");
            s.readyAt = now + 16;
            return;
        }
        float tall = 0;
        if (kind == Snare.Kind.NOOSE) {
            HitResult above = level.clip(new ClipContext(at.add(0, 0.5, 0), at.add(0, 6.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            tall = (float) (above.getLocation().y - at.y);
            if (above.getType() == HitResult.Type.MISS || tall < 2.2f) {
                say(player, "Dây treo phải có cành cây hay mái che ở trên.");
                return;
            }
        } else if (kind == Snare.Kind.PIT && !soft(soil)) {
            say(player, "Đất chỗ này cứng quá, không đào được.");
            return;
        }
        if (!PlayerCombat.spend(player, PlayerCombat.state(player), 8)) {
            return;
        }
        s.snares.removeIf(Snare::isRemoved);
        List<Snare> armed = s.snares.stream().filter(t -> !t.sprung()).toList();
        if (armed.size() >= TRAPS) {
            armed.get(0).discard();
        }
        s.snares.add(Snare.put(player, kind, at, tall));
        s.readyAt = now + 12;
        sound(player, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.8f, 1.1f);
        show(player, 6, s.trap);
        Quests.event(player, "trap", kind.name().toLowerCase(java.util.Locale.ROOT));
    }

    private static boolean soft(BlockState state) {
        return state.is(net.minecraft.tags.BlockTags.DIRT) || state.is(net.minecraft.tags.BlockTags.SAND) || state.is(net.minecraft.tags.BlockTags.SNOW) || state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL);
    }

    /** Một con quái giẫm vào bẫy. */
    static void spring(ServerPlayer player, Snare snare, RpgMob mob) {
        Snare.Kind kind = snare.kind();
        Art art = art(kind.art);
        snare.spring();
        float power = force(player, TRAP) * skilled(player, kind.art);
        switch (kind) {
            case JAW -> {
                mob.foil();
                mob.woes().root(art.ticks("root", 44));
                mob.playSound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1, 1.5f);
            }
            case NOOSE -> {
                mob.foil();
                mob.woes().lift(art.ticks("lift", 40), 0.62);
                mob.woes().daze(60);
                mob.playSound(SoundEvents.LEASH_KNOT_PLACE, 1, 0.8f);
                Fx.send(player.serverLevel(), Fx.Kind.TETHER, Element.WOOD, null, snare.position().add(0, snare.tall(), 0), mob.position().add(0, 1, 0), 1, 34, mob);
            }
            case PIT -> {
                mob.woes().slow(70, mob.boss() ? 0 : 3);
                mob.woes().dot(player, Element.WIND, art.arg("bleed", 0.14f), art.ticks("time", 4));
                mob.playSound(SoundEvents.ROOTED_DIRT_BREAK, 1, 0.7f);
                Fx.at(player.serverLevel(), Fx.Kind.BURST, Element.EARTH, null, snare.position(), 1.1);
            }
            default -> { }
        }
        if (hurt(player, mob, power, 20, 8, 0, null, "trap")) {
            used(player, kind.art);
        }
        announce(player, kind.art);
    }

    /** Mồi thơm: quái quanh đó mò tới, mỗi con chỉ mắc một lần. */
    static void lure(ServerPlayer player, Snare snare) {
        State s = state(player);
        if (snare.tickCount % 10 != 0) {
            return;
        }
        Art art = art("moi_thom");
        if (snare.tickCount % 20 == 0) {
            Fx.at(player.serverLevel(), Fx.Kind.PUFF, Element.WOOD, null, snare.position().add(0, 0.5, 0), 0.7);
        }
        for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, snare.getBoundingBox().inflate(art.arg("radius", 14), 4, art.arg("radius", 14)), m -> m.isAlive() && !m.boss())) {
            if (mob.kind().look != MobKind.Look.GOLEM && !mob.kind().undead() && s.lured.add(mob.getId())) {
                int real = mob.woes().control(art.ticks("time", 120));
                if (real > 0) {
                    mob.flee(snare.position().add(mob.getRandom().nextDouble() - 0.5, 0, mob.getRandom().nextDouble() - 0.5), real);
                    used(player, "moi_thom");
                }
            }
        }
        if (snare.tickCount > 240) {
            snare.spring();
        }
    }

    private static void tug(ServerPlayer player, State s) {
        s.snares.removeIf(Snare::isRemoved);
        List<Snare> armed = s.snares.stream().filter(t -> !t.sprung()).toList();
        if (armed.isEmpty() || player.tickCount < s.readyAt || !art(player, "giat_day")) {
            return;
        }
        s.readyAt = player.tickCount + 20;
        float power = force(player, TRAP) * skilled(player, "giat_day");
        double radius = art("giat_day").arg("radius", 2.4f);
        for (Snare snare : armed) {
            snare.spring();
            Fx.at(player.serverLevel(), Fx.Kind.QUAKE, null, null, snare.position(), radius * 0.8);
            Fx.send(player.serverLevel(), Fx.Kind.TETHER, Element.WOOD, null, player.position().add(0, 1, 0), snare.position().add(0, 0.2, 0), 0.8, 7, null);
            for (LivingEntity target : Skills.targets(player, snare.position(), radius)) {
                if (hurt(player, target, power, 16, 6, 0.3f, null, "trap")) {
                    used(player, "giat_day");
                }
            }
        }
        sound(player, SoundEvents.IRON_TRAPDOOR_CLOSE, 1, 1.2f);
        announce(player, "giat_day");
        show(player, 4, 0);
    }

    // ---- trúng đích

    private static boolean hurt(ServerPlayer player, LivingEntity target, float power, float poise, int van, double push, Element element, String note) {
        Strike.note = note;
        try {
            return Strike.of(power).poise(poise).van(PlayerCombat.rangedVan(player, target, van * 3) / 3 + (player.distanceTo(target) <= 14 ? van / 2 : 0)).element(element).hit(player, target, push);
        } finally {
            Strike.note = null;
        }
    }

    private static float worth(Spot spot, RpgMob mob, Shaft shaft) {
        boolean boss = mob.boss(), armored = Edge.armored(mob.kind()), pierces = shaft.tip() == Tip.PIERCE || shaft.arts.contains("pha_giap");
        return switch (spot) {
            case HEAD, EYE -> boss ? 1.16f : 1.4f;
            case GAP -> armored ? 1.28f : 1.1f;
            case WING -> 1.1f;
            case CORE -> mob.phase() == 3 ? 1.3f : 1.05f;
            case ARM, LEG, FORE -> 0.92f;
            default -> 1;
        } * (armored && spot != Spot.GAP && spot != Spot.CORE ? pierces ? 1.06f : 0.88f : 1);
    }

    /** Mũi tên, dao, mũi nỏ hay cây lao chạm vào một con quái. */
    static void struck(ServerPlayer player, Shaft shaft, LivingEntity target, Spot spot, Vec3 at) {
        if (shaft.power <= 0) {
            return;
        }
        State s = state(player);
        ServerLevel level = player.serverLevel();
        Vec3 way = shaft.getDeltaMovement().normalize();
        float power = shaft.power;
        double far = shaft.from.distanceTo(at);
        boolean longbow = shaft.look() == Shaft.Look.ARROW;
        if (far < 3.2 && !shaft.arts.contains("cau_vong")) { // áp sát thì yếu hẳn
            power *= longbow ? 0.6f : shaft.look() == Shaft.Look.SHORT ? 0.8f : 1;
        }
        List<String> arts = new ArrayList<>(shaft.arts);
        RpgMob mob = target instanceof RpgMob m ? m : null;
        String note = switch (spot) {
            case HEAD -> "head";
            case EYE -> "eye";
            case ARM -> "arm";
            case LEG, FORE -> "leg";
            case GAP -> mob != null && Edge.armored(mob.kind()) ? "gap" : null;
            case WING -> "wing";
            case CORE -> "core";
            default -> null;
        };
        if (mob != null) {
            power *= worth(spot, mob, shaft);
            if (mob.getTarget() == null && mob.kind().rank == Balance.Rank.NORMAL && mob.getHealth() >= mob.getMaxHealth()) { // chưa hay biết gì
                power *= 2;
                note = "unseen";
                Quests.event(player, "unseen", mob.kind().id());
            }
            if (mob.hiding()) {
                power *= 0.4f;
            }
            Vec3 run = mob.getDeltaMovement().multiply(1, 0, 1);
            if (longbow && run.length() > 0.12 && run.normalize().dot(way.multiply(1, 0, 1).normalize()) < -0.2 && player.distanceTo(mob) > 4 && art(player, "don_duong") && mob.fresh(Spot.BODY)) {
                arts.add("don_duong");
                power *= skilled(player, "don_duong");
                trip(mob, art("don_duong").ticks("stun", 28));
            }
            if (longbow && !mob.boss() && against(mob, way) && art(player, "dong_dinh")) {
                arts.add("dong_dinh");
                mob.woes().root(art("dong_dinh").ticks("root", 36));
            }
            if (arts.contains("xoay_nguoi")) {
                arts.remove("xoay_nguoi");
                if (mob.facing().dot(way.multiply(1, 0, 1).normalize()) > 0.3 && art(player, "xoay_nguoi")) {
                    arts.add("xoay_nguoi");
                    power *= skilled(player, "xoay_nguoi");
                }
            }
            if (longbow) {
                boolean again = s.lastTarget == mob.getId() && s.lastSpot == spot && player.tickCount - s.lastAt < art("ten_noi_ten").ticks("time", 200);
                s.chain = again ? Math.min(2, s.chain + 1) : 0;
                if (again && art(player, "ten_noi_ten")) {
                    power *= 1 + art("ten_noi_ten").arg("more", 0.16f) * s.chain;
                    arts.add("ten_noi_ten");
                }
                s.lastTarget = mob.getId();
                s.lastSpot = spot;
                s.lastAt = player.tickCount;
            }
            if (shaft.look() == Shaft.Look.SPEAR && !mob.boss() && mob.getHealth() < mob.getMaxHealth() * art("lua_thu").arg("below", 0.4f) && !s.snares.isEmpty() && art(player, "lua_thu")) {
                herd(mob, s);
                arts.add("lua_thu");
            }
            mob.shot();
            if (spot == Spot.CORE && mob.kind() == MobKind.SICK_STAG) { // tinh thể trên sừng: vỡ rồi thì nó hết đau
                power *= 0.15f;
                mob.chip(player);
            }
        }
        boolean amber = shaft.look() == Shaft.Look.AMBER;
        boolean done = hurt(player, target, power, shaft.poise * (spot == Spot.HEAD || spot == Spot.EYE ? 1.4f : 1), shaft.van, shaft.push, shaft.lit ? Element.FIRE : null, note);
        if (!done) {
            return;
        }
        PlayerCombat.sound(target, SoundEvents.ARROW_HIT, 0.9f, spot == Spot.HEAD || spot == Spot.EYE ? 1.5f : 1.1f);
        Fx.send(level, Fx.Kind.SHAFT, null, null, at, at.add(way), Math.min(1.5, 0.5 + power * 0.25), spot.ordinal() | shaft.tip().ordinal() << 4, target);
        Quests.event(player, "spot", spot == Spot.EYE ? "head" : spot == Spot.FORE ? "leg" : spot.name().toLowerCase(java.util.Locale.ROOT));
        if (spot == Spot.HEAD || spot == Spot.EYE) {
            Quests.event(player, "headshot", "any");
        }
        if (mob != null) {
            RpgData data = PlayerRpg.get(player);
            if (data.studies.putIfAbsent("spot:" + mob.kind().id() + ":" + (spot == Spot.EYE ? "head" : spot == Spot.FORE ? "leg" : spot.name().toLowerCase(java.util.Locale.ROOT)), 1) == null) {
                PlayerRpg.changed(player); // ghi thêm vào trang của loài này trong sổ thợ săn
            }
            wounded(player, shaft, mob, spot, way, at);
            tipped(player, shaft, mob, at);
            if (arts.contains("nin_tho")) {
                mob.woes().slow(art("nin_tho").ticks("slow", 12), 4);
            }
            if (arts.contains("pha_giap")) {
                mob.woes().crack(art("pha_giap").ticks("crack", 90));
            }
            if (arts.contains("lao_neo") || arts.contains("ban_neo")) {
                String id = arts.contains("lao_neo") ? "lao_neo" : "ban_neo";
                Vec3 knot = mob.position();
                mob.woes().leash(knot, art(id).arg("far", 2.5f) * 0.8, art(id).ticks("time", 80));
                Fx.send(level, Fx.Kind.TETHER, Element.WOOD, null, knot.add(0, 0.1, 0), mob.position().add(0, mob.getBbHeight() * 0.5, 0), 1, mob.boss() ? 14 : art(id).ticks("time", 80) * 2 / 3, mob);
            }
        }
        if (amber) {
            Art art = art("ten_ho_phach");
            float blast = shaft.power / art.arg("power", 2) * art.arg("burst", 1.15f);
            fuse(player, shaft, art.ticks("delay", 24), blast, art.arg("radius", 2.6f), mob);
        }
        for (String id : arts) {
            used(player, id);
        }
        for (String id : arts) {
            if (!shaft.arts.contains(id)) {
                announce(player, id);
            }
        }
        PlayerRpg.get(player);
    }

    /** Mũi hổ phách cắm vào rồi mới nổ. */
    private static void fuse(ServerPlayer player, Shaft shaft, int delay, float power, double radius, RpgMob held) {
        if (held != null) {
            held.woes().slow(delay, held.boss() ? 0 : 2);
        }
        shaft.fuse(delay, () -> {
            Vec3 at = shaft.position();
            Fx.at(player.serverLevel(), Fx.Kind.BLAST, Element.FIRE, null, at, radius);
            player.level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
            for (LivingEntity target : Skills.targets(player, at.add(0, -Math.min(1.5, at.y - Math.floor(at.y)), 0), radius)) {
                hurt(player, target, power, 14, 5, 0.5, null, null);
            }
        });
    }

    private static boolean against(RpgMob mob, Vec3 way) {
        Vec3 from = mob.position().add(0, mob.getBbHeight() * 0.6, 0), flat = way.multiply(1, 0, 1).normalize();
        return mob.level().clip(new ClipContext(from, from.add(flat.scale(1.1 + mob.getBbWidth() / 2)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.BLOCK;
    }

    private static void herd(RpgMob mob, State s) {
        s.snares.stream().filter(t -> !t.isRemoved() && !t.sprung() && t.kind() != Snare.Kind.BAIT).min(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(mob)))
                .ifPresent(t -> mob.flee(t.position(), art("lua_thu").ticks("time", 60)));
    }

    /** Tác dụng riêng của mỗi chỗ trúng. Mỗi chỗ có thời gian chờ, boss không rơi vũ khí và không bị khóa. */
    private static void wounded(ServerPlayer player, Shaft shaft, RpgMob mob, Spot spot, Vec3 way, Vec3 at) {
        boolean small = shaft.look() == Shaft.Look.SHORT || shaft.look() == Shaft.Look.KNIFE;
        if (spot == Spot.BODY || spot == Spot.GAP || spot == Spot.HEAD || small && player.getRandom().nextFloat() < 0.55f || !mob.fresh(spot)) {
            return;
        }
        switch (spot) {
            case EYE -> mob.woes().daze(70);
            case ARM -> mob.disarm(way);
            case LEG -> {
                mob.woes().slow(mob.boss() ? 24 : 60, mob.boss() ? 0 : 1);
                Fx.at(player.serverLevel(), Fx.Kind.HIT, null, null, at, 0.5);
            }
            case FORE -> {
                if (mob.move() != null && mob.move().shape() == MobKind.Shape.CHARGE || mob.getDeltaMovement().horizontalDistance() > 0.14) {
                    trip(mob, 32);
                } else {
                    mob.woes().slow(50, 1);
                }
            }
            case WING -> {
                mob.foil();
                mob.woes().stun(36);
                Fx.at(player.serverLevel(), Fx.Kind.BURST, Element.WIND, null, at, 1.2);
            }
            default -> { }
        }
    }

    private static void tipped(ServerPlayer player, Shaft shaft, RpgMob mob, Vec3 at) {
        switch (shaft.tip()) {
            case SAW -> mob.woes().dot(player, Element.WIND, 0.13f, 5);
            case ROPE -> {
                if (!shaft.arts.contains("ban_neo") && !mob.boss()) { // kéo nó lại gần
                    Vec3 pull = player.position().subtract(mob.position()).multiply(1, 0, 1);
                    double k = Math.min(1.25, pull.length() * 0.14) * (mob.kind().rank == Balance.Rank.ELITE ? 0.5 : 1);
                    pull = pull.normalize().scale(k);
                    mob.setDeltaMovement(pull.x, 0.25, pull.z);
                    mob.hurtMarked = true;
                    mob.foil();
                    Fx.send(player.serverLevel(), Fx.Kind.TETHER, Element.WOOD, null, player.position().add(0, 1.1, 0), at, 1, 9, null);
                }
            }
            case BELL -> bell(player, at);
            case SMOKE -> smoke(player, at);
            case OIL -> {
                mob.woes().oil(240);
                oil(player, mob.position());
            }
            case SAP -> {
                mob.woes().root(22);
                mob.woes().slow(80, mob.boss() ? 0 : 2);
                Fx.send(player.serverLevel(), Fx.Kind.SPLAT, Element.WOOD, null, mob.position(), mob.position(), 1.1, 80, null);
            }
            default -> { }
        }
    }

    /** Chạm vào khối. @return true nếu mũi tên đã được xử lý xong, không cần cắm lại */
    static boolean ground(ServerPlayer player, Shaft shaft, BlockHitResult wall) {
        Vec3 at = wall.getLocation(), way = shaft.getDeltaMovement();
        ServerLevel level = player.serverLevel();
        BlockState state = level.getBlockState(wall.getBlockPos());
        if (shaft.power > 0 && io.github.ducklearnit.vaeloria.rules.WorldRules.dummy(level, wall.getBlockPos())) {
            io.github.ducklearnit.vaeloria.rules.WorldRules.struckDummy(player, wall.getBlockPos());
        }
        if (shaft.look() == Shaft.Look.KNIFE && !shaft.bounced && !soft(state) && state.getSoundType() != net.minecraft.world.level.block.SoundType.WOOD) {
            LivingEntity near = null;
            for (LivingEntity target : Skills.targets(player, at, art("nay_tuong").arg("far", 9))) {
                near = !shaft.struck.contains(target.getId()) && sees(level, at.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(0.3)), target) && (near == null || target.distanceToSqr(at) < near.distanceToSqr(at)) ? target : near;
            }
            if (near != null && art(player, "nay_tuong")) {
                shaft.bounced = true;
                shaft.power *= skilled(player, "nay_tuong");
                shaft.arts.clear();
                shaft.arts.add("nay_tuong");
                shaft.redirect(at.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(0.15)), near.position().add(0, near.getBbHeight() * 0.65, 0).subtract(at).normalize().scale(1.9));
                PlayerCombat.sound(shaft, SoundEvents.TRIDENT_HIT_GROUND, 0.8f, 1.7f);
                Fx.at(level, Fx.Kind.HIT, Element.LIGHT, null, at, 0.5);
                announce(player, "nay_tuong");
                return true;
            }
        }
        PlayerCombat.sound(shaft, SoundEvents.ARROW_HIT, 0.5f, 0.9f);
        if (shaft.look() == Shaft.Look.KNIFE && wall.getDirection() == net.minecraft.core.Direction.UP) {
            for (LivingEntity target : Skills.targets(player, at, 1.1)) {
                if (target instanceof RpgMob mob && art(player, "cam_bong")) {
                    mob.woes().slow(art("cam_bong").ticks("slow", 60), mob.boss() ? 0 : 2);
                    used(player, "cam_bong");
                    announce(player, "cam_bong");
                    Fx.send(level, Fx.Kind.SPLAT, Element.THUNDER, null, mob.position(), mob.position(), 0.8, 40, null);
                }
            }
        }
        if (shaft.look() == Shaft.Look.AMBER || shaft.look() == Shaft.Look.SUN) {
            if (shaft.look() == Shaft.Look.AMBER) {
                Art art = art("ten_ho_phach");
                fuse(player, shaft, art.ticks("delay", 24), shaft.power / art.arg("power", 2) * art.arg("burst", 1.15f), art.arg("radius", 2.6f), null);
            }
        }
        switch (shaft.tip()) {
            case ROPE -> {
                if (at.distanceTo(player.getEyePosition()) < 26) {
                    climb(player, at, wall);
                }
            }
            case BELL -> bell(player, at);
            case SMOKE -> smoke(player, at);
            case OIL -> oil(player, at);
            case SAP -> sap(player, at);
            default -> { }
        }
        return false;
    }

    private static boolean sees(Level level, Vec3 from, LivingEntity target) {
        return level.clip(new ClipContext(from, target.position().add(0, target.getBbHeight() * 0.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** Dây căng kéo người tới chỗ mũi tên cắm. Ngồi xuống thì thôi kéo. */
    private static void climb(ServerPlayer player, Vec3 at, BlockHitResult wall) {
        Vec3 goal = at.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(0.5)).add(0, wall.getDirection() == net.minecraft.core.Direction.UP ? 0 : 0.6, 0);
        boolean[] off = {false};
        Zones.start(player, 50, tick -> {
            Vec3 to = goal.subtract(player.position().add(0, 0.9, 0));
            if (off[0] || tick > 3 && player.isCrouching() || to.length() < 1.1) {
                if (!off[0] && to.length() < 1.6) {
                    push(player, new Vec3(0, 0.34, 0).add(PlayerCombat.flat(player).scale(0.22))); // nhảy lên mép
                }
                off[0] = true;
                return;
            }
            push(player, to.normalize().scale(Math.min(0.95, 0.3 + tick * 0.06)).add(0, 0.05, 0));
            player.fallDistance = 0;
            if (tick % 4 == 0) {
                Fx.send(player.serverLevel(), Fx.Kind.TETHER, Element.WOOD, null, player.position().add(0, 1.2, 0), at, 1, 5, null);
            }
        });
    }

    private static void bell(ServerPlayer player, Vec3 at) {
        ServerLevel level = player.serverLevel();
        Zones.start(player, 46, tick -> {
            if (tick % 15 == 0) {
                level.playSound(null, at.x, at.y, at.z, SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.2f, 1.5f);
                Fx.at(level, Fx.Kind.CHIME, Element.LIGHT, null, at, 3);
            }
        });
        for (RpgMob mob : level.getEntitiesOfClass(RpgMob.class, new net.minecraft.world.phys.AABB(at, at).inflate(16, 6, 16), m -> m.isAlive() && !m.boss() && m.kind().look != MobKind.Look.GOLEM)) {
            int real = mob.woes().control(70);
            if (real > 0) {
                mob.flee(floor(level, at.add(0, 0.5, 0), 8), real);
            }
        }
    }

    private static void smoke(ServerPlayer player, Vec3 at) {
        ServerLevel level = player.serverLevel();
        Fx.send(level, Fx.Kind.SMOKE, null, null, at, at, 3.4, 110, null);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7f, 0.8f);
        Zones.start(player, 110, tick -> {
            if (tick % 10 != 0) {
                return;
            }
            boolean inside = player.position().distanceTo(at) < 3.6;
            for (RpgMob mob : level.getEntitiesOfClass(RpgMob.class, new net.minecraft.world.phys.AABB(at, at).inflate(12), RpgMob::isAlive)) {
                if (mob.position().distanceTo(at) < 3.6 || inside && mob.distanceTo(player) > 4) {
                    mob.woes().lose(16);
                    mob.woes().daze(mob.position().distanceTo(at) < 3.6 ? 16 : 0);
                }
            }
        });
    }

    private static void oil(ServerPlayer player, Vec3 at) {
        Vec3 on = floor(player.level(), at.add(0, 0.4, 0), 6);
        OILS.add(new Oil(player.serverLevel(), on, 2.2, player.server.getTickCount() + 240, player));
        Fx.send(player.serverLevel(), Fx.Kind.SPLAT, Element.EARTH, null, on, on, 2.2, 240, null);
        for (LivingEntity target : Skills.targets(player, on, 2.2)) {
            if (target instanceof RpgMob mob) {
                mob.woes().oil(240);
            }
        }
    }

    private static void sap(ServerPlayer player, Vec3 at) {
        Vec3 on = floor(player.level(), at.add(0, 0.4, 0), 6);
        Fx.send(player.serverLevel(), Fx.Kind.SPLAT, Element.WOOD, null, on, on, 1.9, 130, null);
        Set<Integer> caught = new HashSet<>();
        Zones.start(player, 130, tick -> {
            if (tick % 5 == 0) {
                for (LivingEntity target : Skills.targets(player, on, 1.9)) {
                    if (target instanceof RpgMob mob) {
                        mob.woes().slow(20, mob.boss() ? 0 : 2);
                        if (caught.add(mob.getId())) {
                            mob.woes().root(22);
                        }
                    }
                }
            }
        });
    }

    /** Có lửa ở đây: vũng dầu nào gần đó thì bùng cháy. Gọi cho mọi hiệu ứng hệ Hỏa, kể cả phép của người khác. */
    public static void spark(ServerLevel level, Vec3 at, double size) {
        if (OILS.isEmpty()) {
            return;
        }
        for (Oil oil : List.copyOf(OILS)) {
            if (oil.level == level && oil.at.distanceTo(at) < oil.radius + Math.max(0.6, size)) {
                OILS.remove(oil);
                Zones.start(oil.by, 50, tick -> {
                    if (tick == 0) {
                        Fx.at(level, Fx.Kind.BLAST, Element.FIRE, null, oil.at, oil.radius * 1.2);
                        level.playSound(null, oil.at.x, oil.at.y, oil.at.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1, 0.8f);
                    }
                    if (tick % 12 == 0) {
                        for (LivingEntity target : Skills.targets(oil.by, oil.at, oil.radius)) {
                            hurt(oil.by, target, tick == 0 ? 0.9f : 0.25f, 8, 2, 0, Element.FIRE, null);
                        }
                    }
                });
            }
        }
    }

    // ---- né, trượt, nhảy

    /** Gọi trước khi né. @return true nếu cú né đã thành việc khác */
    static boolean dodging(ServerPlayer player) {
        return KNIFE.equals(held(player)) && follow(player, state(player));
    }

    static void dodge(ServerPlayer player, float strafe, float forward) {
        String style = held(player);
        if (style == null) {
            return;
        }
        State s = state(player);
        s.dodgedAt = player.tickCount;
        s.dodged = Math.abs(strafe) > Math.abs(forward) ? strafe > 0 ? '<' : '>' : forward > 0 ? '^' : 'v';
        if (!SHORT.equals(style) && !CROSS.equals(style)) {
            s.drawAt = -1;
            show(player, 1, 0);
        }
    }

    private static final Map<UUID, Boolean> LOW = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        String style = held(player);
        State s = STATES.get(player.getUUID());
        if (style == null) {
            if (s != null && (s.drawAt >= 0 || s.sent != null)) {
                s.drawAt = -1;
                s.notch = 0;
                s.wound = 0;
                s.sent = null;
                List.copyOf(s.knives).forEach(Shaft::recall);
            }
            return;
        }
        s = state(player);
        int now = player.tickCount;
        s.step = s.was == null || s.was.distanceToSqr(player.position()) > 16 ? Vec3.ZERO : player.position().subtract(s.was);
        s.was = player.position();
        s.knives.removeIf(Shaft::isRemoved);
        boolean low = player.isCrouching(), was = Boolean.TRUE.equals(LOW.put(player.getUUID(), low));
        if (s.run > 0 && now - s.ranAt > 44) {
            s.run = 0;
        }
        switch (style) {
            case SHORT -> {
                if (low && !was && player.onGround() && s.step.horizontalDistance() > 0.09 && sprinted(player) && art(player, "truot_goi") && PlayerCombat.spend(player, PlayerCombat.state(player), 10)) {
                    Vec3 ahead = PlayerCombat.flat(player).scale(art("truot_goi").arg("speed", 0.95f));
                    push(player, new Vec3(ahead.x, 0, ahead.z));
                    s.slideUntil = now + art("truot_goi").ticks("time", 14);
                    Fx.send(player.serverLevel(), Fx.Kind.STEP, null, null, player.position(), player.position().add(ahead), 1, 0, player);
                    announce(player, "truot_goi");
                }
                if (s.drawAt >= 0 && !player.onGround() && usable(PlayerRpg.get(player), SHORT).contains("nhay_ban")) { // kéo cung trên không thì rơi chậm, phần rơi do máy khách lo
                    player.fallDistance = 0;
                }
                if (now % 3 == 0 && s.step.horizontalDistance() > 0.05) {
                    pluck(player);
                }
            }
            case KNIFE -> wires(player, s);
            case CROSS -> {
                if (s.drawAt >= 0) {
                    s.wound += 1;
                    int n = notch(s.wound);
                    if (n > s.notch) {
                        s.notch = n;
                        sound(player, n == 3 ? SoundEvents.CROSSBOW_LOADING_END.value() : SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.8f, 0.9f + 0.15f * n);
                    }
                    if (s.notch == 3 && !s.twin && s.wound >= NOTCHES[2] + art("hai_canh").ticks("extra", 14) && usable(PlayerRpg.get(player), CROSS).contains("hai_canh")) {
                        s.twin = true;
                        sound(player, SoundEvents.CROSSBOW_LOADING_END.value(), 0.8f, 1.7f);
                    } else if (s.notch == 3 && s.wound == NOTCHES[2] + art("hai_canh").ticks("extra", 14)) {
                        art(player, "hai_canh");
                    }
                }
            }
            default -> { }
        }
        VaeloriaNetwork.Quiver quiver = new VaeloriaNetwork.Quiver(TRAP.equals(style) ? s.trap : s.tip.ordinal(), stock(player, s.tip), inHand(s), s.notch, s.wound, s.twin, (int) s.snares.stream().filter(t -> !t.isRemoved() && !t.sprung()).count(),
                haste(player, s, style), Math.max(0, s.calmUntil - now), s.calm, Math.max(0, s.windUntil - now) / 10);
        if (!quiver.equals(s.sent) && (s.drawAt >= 0 || now % 2 == 0)) {
            s.sent = quiver;
            VaeloriaNetwork.send(player, quiver);
        }
    }

    private static final Map<UUID, Integer> SPRINTED = new ConcurrentHashMap<>();

    private static boolean sprinted(ServerPlayer player) { // ngồi xuống thì game tắt chạy ngay, nên phải nhớ lại
        return player.isSprinting() || player.tickCount - SPRINTED.getOrDefault(player.getUUID(), -100) < 6;
    }

    @SubscribeEvent
    public static void onSprint(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && event.player instanceof ServerPlayer player && player.isSprinting()) {
            SPRINTED.put(player.getUUID(), player.tickCount);
        }
    }

    /** Đang trượt gối thì đạn bay qua đầu. */
    static boolean sliding(Player player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.tickCount < s.slideUntil;
    }

    /** Chạy sát qua con đang cắm tên thì giật tên ra. */
    private static void pluck(ServerPlayer player) {
        Map<RpgMob, List<Shaft>> found = new java.util.HashMap<>();
        for (Shaft shaft : player.level().getEntitiesOfClass(Shaft.class, player.getBoundingBox().inflate(2.2))) {
            if (shaft.getOwner() == player && shaft.host() instanceof RpgMob mob && mob.isAlive() && shaft.fuseAt < 0 && mob.distanceTo(player) < 1.9 + mob.getBbWidth() / 2) {
                found.computeIfAbsent(mob, m -> new ArrayList<>()).add(shaft);
            }
        }
        found.forEach((mob, shafts) -> {
            if (shafts.size() >= 2 && art(player, "rut_ten_cu")) {
                shafts.forEach(Shaft::discard);
                hurt(player, mob, skilled(player, "rut_ten_cu") * Math.min(5, shafts.size()) * Edge.factor(player.getMainHandItem()), 10, 4, 0, null, null);
                used(player, "rut_ten_cu");
                announce(player, "rut_ten_cu");
                Fx.send(player.serverLevel(), Fx.Kind.SPARK, null, null, mob.position().add(0, mob.getBbHeight() * 0.6, 0), player.getEyePosition(), 1, 1, mob);
            }
        });
    }

    /** Đi khẽ: ngồi trong cỏ cao, đứng dưới gió thì quái khó hay biết. */
    @SubscribeEvent
    public static void onSeen(LivingVisibilityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || held(player) == null || !player.isCrouching() || event.getLookingEntity() == null) {
            return;
        }
        BlockState at = player.level().getBlockState(player.blockPosition());
        boolean grass = !at.isAir() && at.getCollisionShape(player.level(), player.blockPosition()).isEmpty();
        Vec3 to = event.getLookingEntity().position().subtract(player.position()).normalize();
        event.modifyVisibility((grass ? 0.45 : 0.7) * (wind(player.level()).normalize().dot(to) < -0.3 ? 0.7 : 1));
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
        ServerLevel level = player.serverLevel();
        data.van -= PlayerCombat.ULTIMATE_COST;
        PlayerRpg.changed(player);
        switch (style) {
            case BOW -> {
                s.calmUntil = now + art.ticks("time", 100);
                s.calm = art.ticks("count", 3);
                sound(player, SoundEvents.BEACON_ACTIVATE, 0.6f, 1.7f);
                for (RpgMob mob : level.getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(32), RpgMob::isAlive)) {
                    mob.woes().slow(40, 0);
                }
            }
            case SHORT -> {
                s.windUntil = now + art.ticks("time", 120);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, art.ticks("time", 120), 1, false, false));
                Fx.send(level, Fx.Kind.TRAIL, Element.WIND, null, player.position(), player.position(), 1, art.ticks("time", 120), player);
                sound(player, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7f, 1.4f);
            }
            case KNIFE -> swallows(player, s, art);
            case CROSS -> sun(player, art);
            default -> ground(player, s, art);
        }
        announce(player, art.id());
        show(player, 7, 0);
        Quests.event(player, "ultimate", art.id());
        return true;
    }

    /** Sáu dao bay vòng quanh người, cắt mọi thứ chạm vào, rồi cùng lao ra. */
    private static void swallows(ServerPlayer player, State s, Art art) {
        List.copyOf(s.knives).forEach(Shaft::discard);
        s.knives.clear();
        ServerLevel level = player.serverLevel();
        int time = art.ticks("time", 50);
        float power = force(player, KNIFE) * art.arg("power", 0.5f);
        Fx.send(level, Fx.Kind.SWALLOWS, null, null, player.position(), player.position(), 2.6, time, player);
        Zones.start(player, time + 1, tick -> {
            if (tick % 8 == 4 && tick < time) {
                for (LivingEntity target : Skills.targets(player, player.position(), 3)) {
                    hurt(player, target, power, 5, 0, 0, null, null);
                }
                sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.4f, 1.9f);
            }
            if (tick == time) {
                List<LivingEntity> near = Skills.targets(player, player.position(), 14);
                near.sort(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(player)));
                for (int i = 0; i < KNIVES; i++) {
                    Vec3 from = player.position().add(0, 1.2, 0), to;
                    if (near.isEmpty()) {
                        to = player.getLookAngle().yRot((i - 2.5f) * 0.14f);
                    } else {
                        LivingEntity target = near.get(i % near.size());
                        to = target.position().add(0, target.getBbHeight() * 0.62, 0).subtract(from);
                    }
                    Shaft knife = Shaft.make(player, Shaft.Look.KNIFE, Tip.STEEL, from, to, 2.4, 0.012, 0);
                    knife.power = force(player, KNIFE) * art.arg("last", 1);
                    knife.glow(0xA0E0FF);
                    knife.launch();
                    s.knives.add(knife);
                }
                sound(player, SoundEvents.TRIDENT_THROW.value(), 0.9f, 1.5f);
            }
        });
    }

    private static void sun(ServerPlayer player, Art art) {
        ServerLevel level = player.serverLevel();
        Vec3 from = muzzle(player);
        Shaft sun = Shaft.make(player, Shaft.Look.SUN, Tip.STEEL, from, aim(player, from, 0), 2.2, 0.03, 0);
        sun.power = 0.5f;
        sun.poise = 20;
        sun.glow(0xFFB030);
        float power = force(player, CROSS) * art.arg("power", 7) / tune(CROSS);
        double radius = art.arg("radius", 5.5f);
        sun.fuse(art.ticks("delay", 40), () -> {
            Vec3 at = sun.position();
            Fx.at(level, Fx.Kind.BLAST, Element.FIRE, null, at, radius);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.4f, 0.9f);
            Vec3 low = floor(level, at, 4);
            for (LivingEntity target : Skills.targets(player, low, radius)) {
                double off = target.position().subtract(at).horizontalDistance() / radius;
                hurt(player, target, power * (float) (1 - 0.45 * Math.min(1, off)), 50, 0, 1.2, null, null);
            }
        });
        sun.launch();
        sound(player, SoundEvents.CROSSBOW_SHOOT, 1, 0.5f);
        Vec3 back = PlayerCombat.flat(player).scale(-0.5);
        push(player, new Vec3(back.x, 0.15, back.z));
    }

    /** Cả vùng giăng dây: cứ một lúc lại giật mọi con trong đó. */
    private static void ground(ServerPlayer player, State s, Art art) {
        ServerLevel level = player.serverLevel();
        Vec3 home = player.position();
        double radius = art.arg("radius", 8);
        int time = art.ticks("time", 160), every = art.ticks("every", 26);
        float power = force(player, TRAP) * art.arg("power", 0.95f);
        Fx.send(level, Fx.Kind.NET, null, null, home, home, radius, time, null);
        sound(player, SoundEvents.LEASH_KNOT_PLACE, 1, 0.7f);
        Zones.start(player, time, tick -> {
            if (tick % every != every - 1) {
                return;
            }
            for (LivingEntity target : Skills.targets(player, home, radius)) {
                if (target instanceof RpgMob mob) {
                    mob.foil();
                    mob.woes().slow(24, 1);
                    if (tick < every) {
                        mob.woes().root(30);
                    }
                }
                hurt(player, target, power, 14, 0, 0, null, "trap");
                Fx.at(level, Fx.Kind.HIT, Element.WOOD, null, target.position().add(0, 0.3, 0), 0.8);
            }
            level.playSound(null, home.x, home.y, home.z, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.8f, 1.4f);
        });
    }

    // ---- báo cho người quanh đó

    /** {@code what}: 0 kéo, 1 thôi, 2 bắn hay ném, 3 đạp, 4 gọi dao hay giật dây, 5 nạp nhịp, 6 đặt bẫy, 7 tuyệt kỹ. */
    private static void show(ServerPlayer player, int what, int value) {
        VaeloriaNetwork.sendNear(player, new VaeloriaNetwork.Aim(player.getId(), (byte) what, value));
    }

    static void forget(Player player) {
        State s = STATES.remove(player.getUUID());
        if (s != null) {
            List.copyOf(s.knives).forEach(Shaft::discard);
            s.snares.forEach(Snare::discard);
        }
    }

    @SubscribeEvent
    public static void onServer(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !OILS.isEmpty()) {
            OILS.removeIf(o -> o.until < event.getServer().getTickCount() || o.by.hasDisconnected());
        }
    }

    @SubscribeEvent
    public static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        forget(event.getEntity());
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        STATES.clear();
        OILS.clear();
    }
}
