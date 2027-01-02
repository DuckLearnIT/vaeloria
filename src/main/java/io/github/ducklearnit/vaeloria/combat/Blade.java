package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.Beat;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.item.RpgWeaponBase;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Lối đánh của năm loại kiếm: nhát chém theo hướng, nhịp, chuỗi nhát thành chiêu, đỡ theo hướng, tra vỏ và tích lực. */
public final class Blade {
    /** CUT: ra nhát. GUARD: đỡ. TURN: báo hướng đỡ. SHEATHE, LOOSE: tra vỏ và buông ra. CHARGE: bắt đầu tích lực. */
    public enum Act { CUT, GUARD, TURN, SHEATHE, LOOSE, CHARGE }

    public static final String LONG = "truong_kiem";
    public static final String WILLOW = "lieu_kiem";
    public static final String DRAWN = "kiem_rut_vo";
    public static final String TWIN = "song_kiem";
    public static final String GREAT = "dai_kiem";
    /** Nối chuỗi: chậm hơn chừng này sau khi nhát trước hết thì chuỗi đứt. */
    private static final int LINK = 20;
    private static final float GAP = 1.22f;
    private static final float FIT = 1.06f;
    private static final int STUDY = 3;
    private static final int SIDE_ARTS = 3;
    private static final int TAP = 6;
    /** Tích đủ mỗi nấc của đại kiếm. */
    public static final int[] LEVELS = {9, 18, 28};
    public static final int PATIENCE = 36;
    /** Cờ của người đang mượn kiếm trong chỗ tập: dùng được trọn bộ chiêu của ba loại kiếm nước khác. */
    public static final String YARD = "yard";

    public static final class State {
        public String typed = "";
        int chainUntil;
        int last = -100;
        public int beat = 12;
        int rash;
        int place;
        int busyUntil;
        int sheathedAt = -1;
        int chargeAt = -1;
        int exposedUntil;
        int counterUntil;
        int guardAt;
        Cut guard;
        int calmSince;
        int silkUntil;
        int dodgedAt = -100;
        int tapReady;
        int bareUntil;
        int cutArrows;
        boolean opened;
        List<LivingEntity> wounds = List.of();
        int woundAt = -100;
        float woundPower;
    }

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();

    private Blade() {}

    public static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    static void forget(Player player) {
        STATES.remove(player.getUUID());
    }

    /** @return mã loại kiếm đang cầm, null nếu không cầm kiếm */
    public static String held(Player player) {
        return player.getMainHandItem().getItem() instanceof RpgWeaponBase weapon && Art.sword(weapon.styleId()) ? weapon.styleId() : null;
    }

    private static boolean guest(RpgData data, String style) {
        return data.flags.contains(YARD) && (DRAWN.equals(style) || TWIN.equals(style) || GREAT.equals(style));
    }

    /** Những chiêu đang dùng được: nghề chính dùng mọi chiêu đã học, nghề phụ chỉ vài chiêu đầu. */
    public static Set<String> usable(RpgData data, String style) {
        Training.Rank rank = Training.rank(data, CombatData.STYLES.get(style));
        Set<String> known = new LinkedHashSet<>();
        List<Art> arts = Art.of(style);
        boolean guest = guest(data, style);
        for (int i = 0; i < arts.size(); i++) {
            if (guest || data.arts.containsKey(arts.get(i).id()) && (rank == Training.Rank.MAIN || rank == Training.Rank.SIDE && i < SIDE_ARTS)) {
                known.add(arts.get(i).id());
            }
        }
        return known;
    }

    public static int beat(Player player, State s, String style) {
        float speed = player.getMainHandItem().getItem() instanceof RpgWeaponBase weapon ? weapon.speed() : 1.6f;
        float beat = 20 / speed;
        if (style.equals(TWIN)) { // càng lâu không trúng đòn thì tay càng nhanh
            beat *= 1 - 0.2f * Mth.clamp((player.tickCount - s.calmSince) / 240f, 0, 1);
        }
        return Math.max(4, Math.round(beat));
    }

    static int rank(Player player, Art art) {
        return Art.rank(PlayerRpg.get(player).arts.getOrDefault(art.id(), 0));
    }

    public static void act(ServerPlayer player, Act act, Cut cut, int hand) {
        String style = held(player);
        if (style == null || player.isSpectator() || player.isPassenger()) {
            return;
        }
        State s = state(player);
        int now = player.tickCount;
        switch (act) {
            case CUT -> cut(player, s, style, cut, hand);
            case GUARD -> {
                PlayerCombat.State body = PlayerCombat.state(player);
                if ((style.equals(LONG) || style.equals(WILLOW)) && now >= body.parryReady && PlayerCombat.spend(player, body, 10)) {
                    body.parryUntil = now + 7;
                    body.parryReady = now + 12;
                    s.guard = Cut.THRUST;
                    s.guardAt = now;
                    show(player, style, Cut.THRUST, 2, 0, 0, 8, "");
                }
            }
            case TURN -> {
                if (now - s.guardAt < 8) {
                    s.guard = cut;
                    show(player, style, cut, 2, 0, 0, 8, "");
                }
            }
            case SHEATHE -> {
                if (style.equals(DRAWN) && s.sheathedAt < 0 && now >= s.busyUntil && now >= s.last + s.beat * 0.6) {
                    s.sheathedAt = now;
                    show(player, style, Cut.THRUST, 3, 0, 0, PATIENCE, "");
                    PlayerCombat.sound(player, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.5f, 1.7f);
                    Forms.resheathe(player, s);
                }
            }
            case LOOSE -> {
                if (s.sheathedAt >= 0) {
                    int waited = now - s.sheathedAt;
                    s.sheathedAt = -1;
                    show(player, style, Cut.THRUST, 4, 0, 0, 6, "");
                    if (waited <= TAP && now >= s.tapReady) {
                        Art art = Art.match(DRAWN, "!", usable(PlayerRpg.get(player), DRAWN));
                        if (art != null && pay(player, art)) {
                            Forms.perform(player, s, art, Cut.THRUST, 1);
                        }
                    }
                }
            }
            case CHARGE -> {
                if (style.equals(GREAT) && s.chargeAt < 0 && now >= s.last + s.beat * 0.5 && now >= s.busyUntil) {
                    s.chargeAt = now;
                    show(player, style, Cut.THRUST, 5, 0, 0, LEVELS[2], "");
                }
            }
        }
    }

    /** Nấc tích lực của đại kiếm, 0 tới 3. */
    public static int level(int held) {
        int level = 0;
        while (level < LEVELS.length && held >= LEVELS[level]) {
            level++;
        }
        return level;
    }

    private static boolean pay(ServerPlayer player, Art art) {
        return PlayerCombat.spend(player, PlayerCombat.state(player), art.stamina() * (1 - 0.07f * rank(player, art)));
    }

    /** @return số quái trúng, -1 nếu không ra được nhát */
    public static int cut(ServerPlayer player, State s, String style, Cut cut, int hand) {
        int now = player.tickCount, since = now - s.last;
        if (now < s.busyUntil || now < s.exposedUntil || player.isUsingItem()) {
            return -1;
        }
        int beat = s.beat = beat(player, s, style);
        if (since < beat * 0.42f) {
            return -1;
        }
        PlayerCombat.State body = PlayerCombat.state(player);
        boolean perfect = Beat.perfect(since, beat, Math.min(4, PlayerRpg.get(player).mastery.getOrDefault(style, 0) / 150));
        float power = Beat.power(since, beat, s.rash);
        s.rash = perfect || since > beat + LINK ? 0 : since < beat - 1 ? Math.min(6, s.rash + 1) : Math.max(0, s.rash - 1);
        float cost = switch (style) {
            case TWIN -> 2.2f;
            case WILLOW -> 2.6f;
            case GREAT -> 7;
            default -> 3.6f;
        } * (perfect ? 0.5f : 1);
        boolean tired = body.stamina < cost;
        body.stamina = Math.max(0, body.stamina - cost);
        body.restAt = Math.max(body.restAt, now + 4);
        if (tired) {
            power *= 0.7f;
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("tired", player.getId(), 0));
        }
        if (now > s.chainUntil) {
            s.typed = "";
            s.place = 0;
        }
        s.last = now;
        s.chainUntil = now + beat + LINK + (style.equals(GREAT) ? LEVELS[2] : 0);
        s.place++;
        boolean sheathed = s.sheathedAt >= 0;
        float draw = 1;
        if (style.equals(DRAWN)) {
            if (sheathed) {
                draw = drawPower(now - s.sheathedAt);
                s.typed = "";
            } else {
                power *= 0.6f;
            }
            s.sheathedAt = -1;
        } else if (style.equals(GREAT)) {
            draw = s.chargeAt < 0 ? 1.85f : chargePower(level(now - s.chargeAt));
            s.chargeAt = -1;
        } else if (style.equals(WILLOW)) {
            draw = 0.72f * (now - s.dodgedAt < 34 ? 1.12f : player.getDeltaMovement().horizontalDistanceSqr() > 0.004 || player.isSprinting() || player.xxa != 0 || player.zza != 0 ? 1 : 0.82f);
        } else if (style.equals(TWIN)) {
            draw = 0.6f;
        }
        power *= draw * tune(style) * Edge.factor(player.getMainHandItem()) * Training.power(player, CombatData.STYLES.get(style));
        char key = style.equals(TWIN) ? hand == 1 ? 'T' : 'P' : cut.key;
        if (!style.equals(DRAWN) || sheathed) {
            s.typed = (s.typed + key).substring(Math.max(0, s.typed.length() + 1 - 4));
        }
        Quests.event(player, "cut", style.equals(TWIN) ? "any" : cut.name().toLowerCase(java.util.Locale.ROOT));
        Art art = style.equals(DRAWN) && !sheathed ? null : find(player, s, style, cut);
        if (art != null && pay(player, art)) {
            s.typed = "";
            s.place = 0;
            float whole = style.equals(DRAWN) || style.equals(GREAT) ? power : power / draw;
            int struck = Forms.perform(player, s, art, cut, whole);
            if (sheathed && struck == 0 && !art.id().equals("doan_mua")) {
                miss(player, s);
            }
            return struck;
        }
        float end = switch (style) {
            case LONG -> s.place % 3 == 0 ? 1.35f : 1;
            case TWIN -> s.place % 4 == 0 ? 1.3f : 1;
            case GREAT -> s.place % 2 == 0 ? 1.15f : 1;
            case DRAWN -> sheathed ? 0.9f : 1;
            default -> 1;
        };
        show(player, style, cut, hand, perfect ? 1 : 0, reach(style), beat, "");
        PlayerCombat.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, style.equals(GREAT) ? 0.9f : 0.55f, switch (style) {
            case GREAT -> 0.6f;
            case TWIN -> 1.5f;
            case WILLOW -> 1.7f;
            default -> 1.15f;
        } + s.place % 4 * 0.06f);
        float full = power * end;
        int delay = style.equals(GREAT) ? 3 : 1;
        if (style.equals(GREAT)) {
            s.busyUntil = now + 8;
        }
        int struck = swing(player, s, style, cut, reach(style), full, poise(style) * (full > 2.4f && style.equals(GREAT) ? 2 : 1), style.equals(GREAT) ? 0.9 : 0.25, delay);
        if (sheathed && struck == 0) {
            miss(player, s);
        }
        return struck;
    }

    /** Hệ số cân bằng giữa năm loại kiếm, chỉnh theo số đo của Fencer. */
    static float tune(String style) {
        return switch (style) {
            case WILLOW -> 1.24f;
            case DRAWN -> 0.78f;
            case TWIN -> 1.1f;
            case GREAT -> 0.7f;
            default -> 0.88f;
        };
    }

    static float drawPower(int waited) {
        return 1.1f + 0.085f * Math.min(PATIENCE, waited);
    }

    static float chargePower(int level) {
        return 1.85f + 0.85f * level;
    }

    private static void miss(ServerPlayer player, State s) {
        s.exposedUntil = player.tickCount + 16;
        s.bareUntil = player.tickCount + 24;
        player.displayClientMessage(Component.literal("Rút trượt, hở cả người."), true);
    }

    static float reach(String style) {
        return switch (style) {
            case GREAT -> 4.1f;
            case DRAWN -> 3.9f;
            case WILLOW -> 3.7f;
            case TWIN -> 3.0f;
            default -> 3.3f;
        };
    }

    static float poise(String style) {
        return switch (style) {
            case GREAT -> 26;
            case DRAWN -> 14;
            case TWIN -> 5;
            case WILLOW -> 7;
            default -> 10;
        };
    }

    private static Art find(ServerPlayer player, State s, String style, Cut cut) {
        RpgData data = PlayerRpg.get(player);
        Set<String> known = usable(data, style);
        if (style.equals(DRAWN)) {
            Art counter = Art.match(style, "*", known);
            if (counter != null && threat(player) != null) {
                return counter;
            }
        }
        Art own = own(data, style);
        if (own != null && s.typed.endsWith(own.keys()) && Training.rank(data, CombatData.STYLES.get(style)) == Training.Rank.MAIN) {
            return own;
        }
        Art art = Art.match(style, s.typed, known);
        return art != null ? art : discover(player, data, style, s.typed);
    }

    /** Kiếm lộ tự đặt: chuỗi nhát riêng, mượn thế của một chiêu đã biết. */
    public static Art own(RpgData data, String style) {
        String[] parts = data.forms.getOrDefault(style, "").split("\\|");
        Art base = parts.length == 3 ? Art.ALL.get(parts[2]) : null;
        return base == null ? null : new Art(base.id(), parts[0], style, parts[1], base.about(), "", base.stamina(), List.of(), base.args());
    }

    /** Đủ thuần để tự đặt kiếm lộ: có một chiêu của loại kiếm này đã nhập thần. */
    public static boolean master(RpgData data, String style) {
        return Art.of(style).stream().anyMatch(a -> Art.rank(data.arts.getOrDefault(a.id(), -1)) >= Art.RANKS.length - 1);
    }

    /** Đặt kiếm lộ riêng: "tên|chuỗi|chiêu gốc", rỗng là bỏ. Chuỗi không được trùng đuôi với chiêu đã có. */
    public static void form(ServerPlayer player, String style, String value) {
        RpgData data = PlayerRpg.get(player);
        if (value.isEmpty()) {
            data.forms.remove(style);
            PlayerRpg.changed(player);
            return;
        }
        String[] parts = value.split("\\|");
        if (parts.length != 3 || !master(data, style) || !fits(style, parts[1]) || !data.arts.containsKey(parts[2]) || !Art.ALL.get(parts[2]).style().equals(style)) {
            return;
        }
        data.forms.put(style, parts[0].replaceAll("[^\\p{L}\\p{N} ]", "").strip().substring(0, Math.min(24, parts[0].replaceAll("[^\\p{L}\\p{N} ]", "").strip().length())) + "|" + parts[1] + "|" + parts[2]);
        PlayerRpg.changed(player);
    }

    /** Chuỗi bốn nhát hợp lệ cho loại kiếm này mà chưa chiêu nào dùng. */
    public static boolean fits(String style, String keys) {
        return keys.matches(style.equals(TWIN) ? "[PT]{4}" : style.equals(WILLOW) ? "[<>^v][TPBHD]{3}" : style.equals(GREAT) ? "[TPBHD]{3}" : "[TPBHD]{4}") && !style.equals(DRAWN)
                && Art.of(style).stream().noneMatch(a -> keys.endsWith(a.keys()) || keys.substring(0, keys.length() - 1).endsWith(a.keys()));
    }

    /** Đã xem trang kiếm phổ vẽ chiêu này mà tự chém ra đúng thứ tự thì học được. */
    private static Art discover(ServerPlayer player, RpgData data, String style, String typed) {
        for (Art art : Art.of(style)) {
            if (!data.arts.containsKey(art.id()) && data.flags.contains("pho:" + art.id()) && typed.endsWith(art.keys()) && Training.rank(data, CombatData.STYLES.get(style)) != Training.Rank.NONE) {
                learn(player, art, "Thứ tự trong kiếm phổ đây rồi.");
                return usable(data, style).contains(art.id()) ? art : null;
            }
        }
        return null;
    }

    public static boolean learn(ServerPlayer player, Art art, String how) {
        RpgData data = PlayerRpg.get(player);
        if (data.arts.putIfAbsent(art.id(), 0) != null) {
            return false;
        }
        PlayerRpg.changed(player);
        VaeloriaNetwork.toast(player, Component.literal("Học được chiêu " + art.name()), Component.literal(how + " " + Character.toUpperCase(spell(art).charAt(0)) + spell(art).substring(1)));
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 1.3f);
        Quests.event(player, "art", art.id());
        return true;
    }

    /** Cách ra chiêu viết bằng chữ. */
    public static String spell(Art art) {
        if (art.style().equals(TWIN) && !art.ultimate()) {
            return art.keys().chars().mapToObj(c -> c == 'P' ? "tay phải" : "tay trái").collect(java.util.stream.Collectors.joining(", ")) + ".";
        }
        List<String> words = new ArrayList<>();
        for (char c : art.keys().toCharArray()) {
            Cut cut = Cut.of(c);
            words.add(switch (c) {
                case '<' -> "né trái";
                case '>' -> "né phải";
                case '^' -> "né tới";
                case 'v' -> "né lùi";
                case '*' -> "rút đúng lúc quái ra đòn";
                case '!' -> "bấm nhanh chuột phải";
                case '~' -> "tra vỏ ngay sau nhát trúng";
                default -> (art.style().equals(DRAWN) ? "rút " : "") + cut.title.toLowerCase(java.util.Locale.ROOT);
            });
        }
        return words.isEmpty() ? "Phím tuyệt kỹ." : String.join(", ", words) + ".";
    }

    /** Con quái sắp đánh trúng người này trong vài tick tới. */
    static RpgMob threat(ServerPlayer player) {
        for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(7))) {
            MobKind.Move move = mob.move();
            if (move != null && mob.getTarget() == player && mob.isAlive() && PlayerCombat.facing(player, mob)) {
                int left = mob.windup(move) - mob.moveTick;
                if (left <= 7 && left >= (move.shape() == MobKind.Shape.CHARGE ? -6 : 0) && mob.distanceTo(player) < move.range() + 1.5) {
                    return mob;
                }
            }
        }
        return null;
    }

    // ---- trúng đích

    /** Hệ số theo chỗ hở của con quái. Ghi lại {@link State#opened}. */
    private static float seek(State s, LivingEntity target, Cut cut) {
        s.opened = false;
        if (!(target instanceof RpgMob mob)) {
            return 1;
        }
        if ((mob.open() & cut.bit()) != 0) {
            s.opened = true;
            return GAP;
        }
        boolean low = mob.getBbHeight() < 1.1f, flying = mob.kind().look == MobKind.Look.HAWK;
        return cut == Cut.THRUST && Edge.armored(mob.kind()) || cut == Cut.DOWN && low || cut == Cut.UP && flying ? FIT : 1;
    }

    /** Một đòn của kiếm lên một con: chỗ hở, mòn lưỡi, tia lửa, Vân. */
    static boolean hit(ServerPlayer player, State s, String style, LivingEntity target, Cut cut, float power, float poise, double push, int van) {
        float seek = seek(s, target, cut);
        boolean opened = s.opened;
        Strike.note = opened ? "open" : null;
        boolean struck;
        try {
            struck = Strike.of(power * seek).poise(poise * (opened ? 1.3f : 1)).van(opened ? van + van / 3 : van).hit(player, target, push);
        } finally {
            Strike.note = null;
        }
        if (struck) {
            if (target instanceof RpgMob mob) {
                Edge.wear(player.getMainHandItem(), Edge.cost(mob, opened));
                if (opened) {
                    Quests.event(player, "opening", cut.name().toLowerCase(java.util.Locale.ROOT));
                }
            }
            Vec3 at = target.position().add(0, target.getBbHeight() * (cut == Cut.DOWN ? 0.75 : 0.58), 0);
            Vec3 back = player.getEyePosition().subtract(at).normalize().scale(target.getBbWidth() * 0.5);
            Vec3 look = PlayerCombat.flat(player), side = new Vec3(-look.z, 0, look.x);
            Vec3 way = cut == Cut.THRUST ? look : side.scale(cut.x).add(0, -cut.y, 0);
            Fx.send(player.serverLevel(), Fx.Kind.SPARK, null, null, at.add(back), at.add(back).add(way), Math.min(1.6, 0.55 + power * 0.28) * (opened ? 1.25 : 1), (opened ? 8 : 0) + order(style), target);
        }
        return struck;
    }

    public static int order(String style) {
        return switch (style) {
            case WILLOW -> 1;
            case DRAWN -> 2;
            case TWIN -> 3;
            case GREAT -> 4;
            default -> 0;
        };
    }

    /** Những con nằm trong đường lưỡi đi, con chính diện nhất đứng đầu. */
    static List<LivingEntity> path(ServerPlayer player, double reach, double cone) {
        Vec3 look = PlayerCombat.flat(player), from = player.position();
        List<LivingEntity> found = new ArrayList<>();
        for (LivingEntity target : Skills.targets(player, from, reach)) {
            Vec3 to = target.position().subtract(from).multiply(1, 0, 1);
            if (cone <= -1 || to.length() < 0.7 || to.normalize().dot(look) >= cone - target.getBbWidth() * 0.06) {
                found.add(target);
            }
        }
        LivingEntity aimed = Skills.aimed(player, reach + 1);
        found.sort(java.util.Comparator.comparingDouble(t -> t == aimed ? -100 : t.position().subtract(from).horizontalDistance() - 3 * t.position().subtract(from).multiply(1, 0, 1).normalize().dot(look)));
        if (aimed != null && !found.contains(aimed) && aimed.distanceTo(player) <= reach + aimed.getBbWidth() / 2 && !(aimed instanceof RpgMob)) {
            found.add(0, aimed); // thú rừng, bia tập: chỉ trúng khi ngắm thẳng vào
        }
        return found;
    }

    private static double cone(Cut cut) {
        return switch (cut) {
            case LEFT, RIGHT -> 0.35;
            case DOWN, UP -> 0.72;
            case THRUST -> 0.8;
        };
    }

    /** Nhát thường: con chính diện chịu trọn, con đứng cạnh chịu một phần tùy hướng chém và loại kiếm. */
    private static int swing(ServerPlayer player, State s, String style, Cut cut, double reach, float power, float poise, double push, int delay) {
        double far = cut == Cut.THRUST ? reach + 0.5 : reach;
        List<LivingEntity> path = path(player, far, cone(cut));
        float share = style.equals(GREAT) ? cut.x != 0 ? 0.85f : 0.5f : cut.x != 0 ? 0.42f : cut == Cut.THRUST ? 0 : 0.25f;
        List<LivingEntity> struck = path.isEmpty() ? List.of() : share == 0 ? List.of(path.get(0)) : path.subList(0, Math.min(path.size(), 5));
        step(player, struck, reach);
        Zones.later(player, delay, () -> {
            for (int i = 0; i < struck.size(); i++) {
                hit(player, s, style, struck.get(i), cut, i == 0 ? power : power * share, i == 0 ? poise : poise * 0.5f, push, i == 0 ? van(style) : 0);
            }
        });
        wound(player, s, struck, power);
        return struck.size();
    }

    /** Nhớ những con vừa trúng, để tra kiếm mở vết chém. */
    static void wound(ServerPlayer player, State s, List<LivingEntity> struck, float power) {
        if (!struck.isEmpty()) {
            s.wounds = List.copyOf(struck);
            s.woundAt = player.tickCount;
            s.woundPower = power;
        }
    }

    /** Vân mỗi nhát, chia theo nhịp để loại nào cũng đầy thanh nhanh như nhau. */
    static int van(String style) {
        return switch (style) {
            case GREAT -> 15;
            case DRAWN -> 14;
            case WILLOW -> 6;
            case TWIN -> 5;
            default -> 8;
        };
    }

    /** Bước theo nhát chém một chút khi mục tiêu còn hơi xa. */
    private static void step(ServerPlayer player, List<LivingEntity> struck, double reach) {
        if (player.onGround() && !struck.isEmpty() && struck.get(0).distanceTo(player) > reach * 0.72) {
            Vec3 look = PlayerCombat.flat(player);
            player.push(look.x * 0.16, 0, look.z * 0.16);
            player.hurtMarked = true;
        }
    }

    /** Báo cho mọi người quanh đó diễn nhát chém. {@code hand}: 0 tay phải, 1 tay trái, 2 đỡ, 3 tra vỏ, 4 buông vỏ, 5 tích lực. */
    static void show(ServerPlayer player, String style, Cut cut, int hand, int flags, float reach, int time, String art) {
        VaeloriaNetwork.sendNear(player, new VaeloriaNetwork.Swing(player.getId(), (byte) order(style), (byte) cut.ordinal(), (byte) hand, (byte) flags, reach, time, art, state(player).typed));
    }

    /** Báo cho người quanh đó thấy người này vừa vẽ một nét phép. */
    public static void stroke(ServerPlayer player) {
        VaeloriaNetwork.sendNear(player, new VaeloriaNetwork.Swing(player.getId(), (byte) -1, (byte) 0, (byte) 7, (byte) 0, 0, 12, "", ""));
    }

    // ---- đỡ

    /** Né sát một đòn: ba loại kiếm không đỡ được thì lấy đó làm chỗ hở, thay cho đỡ đúng hướng của trường kiếm và liễu kiếm. */
    static void slipped(ServerPlayer player, RpgMob mob) {
        String style = held(player);
        if (style != null && !style.equals(LONG) && !style.equals(WILLOW)) {
            mob.breakOpen(style.equals(GREAT) ? 50 : 36);
        }
    }

    /** 0 là không đỡ được, 1 là sai hướng nên chỉ chặn, 2 là đúng hướng đúng nhịp. */
    static int parry(ServerPlayer player, RpgMob.MobHit hit) {
        State s = state(player);
        String style = held(player);
        if (style == null) {
            return -1;
        }
        int now = player.tickCount;
        if (now < s.counterUntil) { // Đón Nhịp và Ngược Trăng đã chặn sẵn
            return 2;
        }
        PlayerCombat.State body = PlayerCombat.state(player);
        if (body.parryUntil <= now || !hit.move().parry() || !PlayerCombat.facing(player, hit.mob())) {
            return 0;
        }
        if (s.guard == hit.mob().side()) {
            body.parryUntil = 0;
            hit.mob().breakOpen(26);
            study(player, hit);
            Quests.event(player, "turn", "any");
            return 2;
        }
        if (body.stamina < 18) {
            return 0;
        }
        body.parryUntil = 0;
        body.stamina -= 18;
        body.restAt = now + 16;
        PlayerCombat.sound(player, SoundEvents.SHIELD_BLOCK, 0.8f, 0.7f);
        Vec3 at = player.getEyePosition().add(PlayerCombat.flat(player).scale(0.9)).add(0, -0.3, 0);
        Fx.send(player.serverLevel(), Fx.Kind.GUARD, null, null, at, at, 0.7, 0, player);
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("block", player.getId(), 0));
        player.displayClientMessage(Component.literal("Đỡ lệch hướng. Nó đánh từ phía " + from(hit.mob().side()) + "."), true);
        Quests.event(player, "parry_late", "any");
        return 1;
    }

    private static String from(Cut side) {
        return switch (side) {
            case LEFT -> "trái";
            case RIGHT -> "phải";
            case UP -> "trên";
            case DOWN -> "dưới";
            case THRUST -> "chính diện, giữ yên chuột mà đỡ";
        };
    }

    /** Đỡ đúng cùng một chiêu của địch ba lần thì ngộ ra chiêu đó. */
    private static void study(ServerPlayer player, RpgMob.MobHit hit) {
        RpgData data = PlayerRpg.get(player);
        String key = hit.mob().kind().id() + ":" + hit.move().id();
        for (Art art : Art.ALL.values()) {
            if (art.learn().contains(key) && !data.arts.containsKey(art.id()) && Training.rank(data, CombatData.STYLES.get(art.style())) != Training.Rank.NONE) {
                int seen = data.studies.merge(key, 1, Integer::sum);
                if (seen >= STUDY) {
                    learn(player, art, "Ba lần đỡ đúng, tay bạn đã nhớ đường kiếm ấy.");
                } else {
                    player.displayClientMessage(Component.literal("Đường kiếm này lạ. Đỡ đúng thêm " + (STUDY - seen) + " lần nữa là nhớ."), true);
                }
            }
        }
    }

    /** Vừa trúng đòn thật. */
    static void struck(ServerPlayer player) {
        State s = state(player);
        s.calmSince = player.tickCount;
    }

    /** Hệ số sát thương nhận vào theo tư thế. */
    static float stance(Player player) {
        State s = state(player);
        int now = player.tickCount;
        return (now < s.bareUntil ? 1.25f : 1) * (s.chargeAt >= 0 && GREAT.equals(held(player)) ? 0.72f : 1);
    }

    public static boolean braced(Player player) {
        return GREAT.equals(held(player)) && state(player).chargeAt >= 0;
    }

    // ---- né

    static float dodgeCost(Player player, float cost) {
        return WILLOW.equals(held(player)) ? cost * 0.5f : cost;
    }

    static void dodge(ServerPlayer player, float strafe, float forward) {
        State s = state(player);
        String style = held(player);
        s.dodgedAt = player.tickCount;
        s.chargeAt = -1;
        s.sheathedAt = -1;
        if (WILLOW.equals(style)) {
            s.typed = Math.abs(strafe) > Math.abs(forward) ? strafe > 0 ? "<" : ">" : forward > 0 ? "^" : "v";
            s.place = 0;
            s.chainUntil = player.tickCount + 40;
            s.last = Math.min(s.last, player.tickCount - 7);
            show(player, style, Cut.THRUST, 6, 0, 0, 8, "");
            if (player.tickCount < s.silkUntil) {
                Forms.silk(player, s);
            }
        }
    }

    /** Chiêu trúng thì thành thạo thêm. */
    static void practise(ServerPlayer player, Art art) {
        RpgData data = PlayerRpg.get(player);
        int before = data.arts.getOrDefault(art.id(), 0);
        data.arts.put(art.id(), before + 1);
        if (Art.rank(before + 1) > Art.rank(before)) {
            VaeloriaNetwork.toast(player, Component.literal(art.name() + ": " + Art.RANKS[Art.rank(before + 1)]), Component.literal("Ra đòn gọn hơn và đỡ tốn sức hơn."));
            PlayerRpg.changed(player);
        }
        Quests.event(player, "art_hit", art.id());
    }

    public static boolean ultimate(ServerPlayer player, PlayerCombat.State body) {
        String style = held(player);
        RpgData data = PlayerRpg.get(player);
        if (style == null || Training.rank(data, CombatData.STYLES.get(style)) != Training.Rank.MAIN && !guest(data, style) || data.van < PlayerCombat.ULTIMATE_COST || player.tickCount < state(player).busyUntil) {
            return false;
        }
        Art art = Art.ultimate(style);
        data.van -= PlayerCombat.ULTIMATE_COST;
        PlayerRpg.changed(player);
        State s = state(player);
        s.sheathedAt = s.chargeAt = -1;
        Forms.perform(player, s, art, Cut.THRUST, Edge.factor(player.getMainHandItem()));
        Quests.event(player, "ultimate", art.id());
        return true;
    }
}
