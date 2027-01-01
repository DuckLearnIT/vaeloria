package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.Care;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.combat.Skills;
import io.github.ducklearnit.vaeloria.combat.Training;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.core.Strokes;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Vẽ phép: nhận nét, giữ vòng phép, trả mana, tính thành thạo rồi giao cho {@link Ops}. Server quyết định tất cả. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class Magic {
    public static final String JOB = "phap_su";
    /** Đang học thử với Soren thì cũng vẽ được. */
    public static final String LESSON = "net_tren_bia";

    public static boolean mage(RpgData data) {
        return data.job.equals(JOB) || data.side.equals(JOB) || data.active(LESSON);
    }

    /** Số lần phép được việc để lên bậc. */
    public static final int[] STEPS = {0, 15, 50, 120, 260};
    public static final String[] RANKS = {"Mới học", "Quen tay", "Thuần", "Tinh", "Nhập thần"};
    /** Bảng bậc trong bản thiết kế. Quy mô tính theo diện tích nên bán kính lấy căn. */
    private static final float[] SCALE = {1, 1.15f, 1.3f, 1.5f, 1.75f};
    private static final float[] SWAY = {9, 6.5f, 4.5f, 2.5f, 1};
    private static final float[] COOL = {1, 0.9f, 0.8f, 0.7f, 0.6f};
    private static final float[] COST = {1, 0.92f, 0.84f, 0.76f, 0.68f};
    private static final float[] EDGE = {1, 1.02f, 1.04f, 1.06f, 1.08f};
    /** Phép ra bằng nét tắt hoặc khắc sẵn trong trượng chỉ còn chừng này sức, vì không mất công vẽ. */
    static final float QUICK = 0.9f;
    /** Nhịp vẽ trung bình: hai nét, ngắm rồi phóng. Nhanh hơn thì mạch chưa kịp tụ, chậm hơn thì phép nặng thêm. */
    static final float PACE = 35;
    private static final int STROKE_GAP = 100;
    private static final int HOLD = 200;
    private static final int ENGRAVE_REST = 1200;
    private static final float ENGRAVED = 0.72f;
    private static final float FIZZLE = 6;
    /** Tay không chỉ vẽ được bốn hình này. */
    private static final List<Glyph> BARE_SHAPES = List.of(Glyph.BOLT, Glyph.SPREAD, Glyph.GUARD, Glyph.RUSH);

    static final class Armor {
        Weave weave;
        int until;
        boolean deflect;
        /** Vòng phép đi theo dưới chân. */
        PropEntity circle;
        /** Số đòn chịu trọn. */
        int absorb;
        float reflect;
    }

    static final class State {
        float mana = -1;
        final List<Glyph> drawn = new ArrayList<>();
        float neat;
        int strokesUntil;
        String ready;
        float accuracy;
        float big;
        int readyUntil;
        float quick = 1;
        /** Lần phóng gần nhất, để tính mạch đã tụ được bao lâu. */
        int castAt = -1000;
        int sentStones;
        /** Đang giữ chuột để phun tiếp. */
        boolean holding;
        final Map<String, Integer> cool = new HashMap<>();
        Armor armor;
        /** Số viên đá còn bay quanh và phép đã gọi chúng. */
        int stones;
        Weave stoneWeave;
        int feather;
        int still;
        Vec3 before = Vec3.ZERO;
        float sentMana = -1;
        int sentCool;
    }

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();

    private Magic() {}

    static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    /** Người này có vẽ được phép không: theo nghề Pháp Sư hoặc học phụ, tay cầm trượng hoặc để trống. */
    public static boolean canDraw(RpgData data, ItemStack held) {
        return (data.job.equals(JOB) || data.side.equals(JOB) || data.active(LESSON)) && (held.isEmpty() || held.getItem() instanceof StaffItem);
    }

    /** Cây trượng đang dùng được. Trượng gãy thì coi như tay không. */
    public static ItemStack staff(Player player) {
        ItemStack held = player.getMainHandItem();
        return StaffItem.broken(held) ? ItemStack.EMPTY : held;
    }

    public static int rank(RpgData data, String spell) {
        int uses = data.mastery.getOrDefault("p:" + spell, 0), rank = 0;
        while (rank < STEPS.length - 1 && uses >= STEPS[rank + 1]) {
            rank++;
        }
        return rank;
    }

    public static float maxMana(RpgData data, ItemStack staff) {
        return 100 + (data.level - 1) * 1.5f + StaffItem.mana(staff);
    }

    /** Hệ này đã quen tay chưa: có ít nhất hai phép của hệ lên bậc Quen tay. */
    public static boolean knows(RpgData data, Element element) {
        return Spell.ALL.entrySet().stream().filter(e -> !e.getValue().fused() && e.getValue().element() == element && rank(data, e.getKey()) > 0).count() >= 2;
    }

    public static float cost(RpgData data, String id, float big, boolean bare) {
        int rank = rank(data, id);
        return Spell.ALL.get(id).mana() * COST[rank] * (rank >= 3 ? Spellcraft.VARIANT_COST[data.variants.getOrDefault(id, 0)] : 1) * (float) Math.pow(big, 1.5) * (bare ? 2.5f : 1);
    }

    public static int cooldown(RpgData data, String id) {
        return Math.round(Spell.ALL.get(id).cooldown() * COOL[rank(data, id)]);
    }

    // ---- vẽ

    /** Nét kế tiếp có thể là gì: đầu tiên là hệ, sau đó là hình, hoặc hệ thứ hai nếu được hòa hệ. */
    static boolean allowed(List<Glyph> drawn, Glyph glyph, boolean fusion) {
        return drawn.isEmpty() ? glyph.element : !glyph.element || fusion && drawn.size() == 1 && glyph != Glyph.WIND && glyph != drawn.get(0);
    }

    /** Một nét vừa vẽ xong. {@code points} là các điểm theo độ quay của camera. */
    public static void stroke(ServerPlayer player, String as, float[] points) {
        RpgData data = PlayerRpg.get(player);
        State state = state(player);
        if (!canDraw(data, staff(player)) || points.length < 4 || points.length > 512 || player.isSpectator()) {
            return;
        }
        boolean bare = staff(player).isEmpty();
        double[] dots = new double[points.length];
        double wide = 0;
        for (int i = 0; i < points.length; i++) {
            dots[i] = Float.isFinite(points[i]) ? points[i] : 0;
            wide = Math.max(wide, Math.abs(dots[i] - dots[i % 2]));
        }
        if (!as.isEmpty()) {
            Spellcraft.sign(player, as, dots);
            return;
        }
        if (player.tickCount > state.strokesUntil || state.ready != null) {
            clear(state);
        }
        if (state.drawn.isEmpty() && !bare && shortcut(player, data, state, dots)) {
            return;
        }
        int count = state.drawn.size();
        // Nét thứ hai có thể là hệ nữa (hòa hệ) hoặc hình. Lượn sóng khi đó luôn là Lan, nên muốn hòa với Phong thì vẽ Phong trước.
        boolean fusion = count == 1 && !bare && data.job.equals(JOB);
        Strokes.Result result = Strokes.read(dots, g -> allowed(state.drawn, g, fusion));
        if (result == null) {
            return;
        }
        float score = Math.min(1, result.score() + StaffItem.clear(staff(player)) + (count > 0 && !result.glyph().element ? 0.02f * count : 0));
        boolean close = score < Strokes.PASS;
        if (close || bare && !result.glyph().element && !BARE_SHAPES.contains(result.glyph())) {
            fizzle(player, state, close ? "Nét này chưa ra hình gì." : "Vẽ bằng tay không chỉ ra được Bắn, Lan, Hộ và Lướt.");
            return;
        }
        state.drawn.add(result.glyph());
        io.github.ducklearnit.vaeloria.combat.Blade.stroke(player);
        state.neat += score;
        state.strokesUntil = player.tickCount + STROKE_GAP;
        Quests.event(player, "stroke", result.glyph().id());
        if (result.glyph().element && count == 0) {
            Counter.answer(player, result.glyph(), state);
        }
        if (result.glyph().element) {
            PlayerCombat.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 0.8f + 0.25f * count);
        } else {
            List<Glyph> elements = state.drawn.stream().filter(g -> g.element).toList();
            String id = Spell.find(elements, result.glyph());
            if (id == null) {
                fizzle(player, state, elements.get(0).title + " và " + elements.get(1).title + " chưa hòa được bằng nét " + result.glyph().title + ".");
                return;
            }
            if (Spell.ALL.get(id).fused() && !(knows(data, Spell.ALL.get(id).element()) && knows(data, Spell.ALL.get(id).other()))) {
                fizzle(player, state, "Hai hệ này chưa đủ quen tay. Mỗi hệ cần hai phép lên bậc Quen tay.");
                return;
            }
            prepare(player, id, state.neat / state.drawn.size(), (float) Mth.clamp(0.72 + wide / 62, 0.8, 1.25));
        }
        tell(player, state);
    }

    /** Nét tắt của phép đã nhập thần: một nét là xong, đổi lại phép yếu hơn. */
    private static boolean shortcut(ServerPlayer player, RpgData data, State state, double[] dots) {
        if (data.shortcuts.isEmpty()) {
            return false;
        }
        Strokes.Result plain = Strokes.read(dots, g -> g.element);
        String best = null;
        float score = Math.max(0.55f, plain == null ? 0 : plain.score());
        for (Map.Entry<String, int[]> sign : data.shortcuts.entrySet()) {
            float like = Strokes.likeness(dots, Strokes.unpack(sign.getValue()));
            if (like > score && Spell.ALL.containsKey(sign.getKey())) {
                score = like;
                best = sign.getKey();
            }
        }
        if (best == null) {
            return false;
        }
        prepare(player, best, score, 1);
        state.quick = QUICK;
        tell(player, state);
        return true;
    }

    /** Vòng phép đã khép, chờ phóng. */
    static void prepare(ServerPlayer player, String id, float accuracy, float big) {
        State state = state(player);
        state.ready = id;
        state.accuracy = accuracy;
        state.big = big;
        state.readyUntil = player.tickCount + HOLD;
        PlayerCombat.sound(player, SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 0.35f, 1.7f);
    }

    private static void clear(State state) {
        state.drawn.clear();
        state.neat = 0;
        state.ready = null;
        state.quick = 1;
    }

    private static void fizzle(ServerPlayer player, State state, String why) {
        clear(state);
        state.mana = Math.max(0, state.mana - FIZZLE);
        player.displayClientMessage(Component.literal(why), true);
        PlayerCombat.sound(player, SoundEvents.FIRE_EXTINGUISH, 0.4f, 1.5f);
        Vec3 at = player.getEyePosition().add(player.getLookAngle());
        Fx.at(player.serverLevel(), Fx.Kind.FIZZLE, Element.LIGHT, null, at.add(0, -0.2, 0), 1);
        tell(player, state);
    }

    private static void tell(ServerPlayer player, State state) {
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Rune(state.drawn.stream().map(Enum::ordinal).toList(), state.ready == null ? "" : state.ready,
                state.ready == null ? state.drawn.isEmpty() ? 0 : state.neat / state.drawn.size() : state.accuracy, state.ready == null ? 0 : Math.max(0, state.cool.getOrDefault(state.ready, 0) - player.tickCount), player.tickCount - state.castAt));
    }

    // ---- phóng

    /** Bấm chuột trái. @return true nếu cú bấm thuộc về phép, không thì là gõ trượng như thường */
    public static boolean release(ServerPlayer player) {
        State state = state(player);
        RpgData data = PlayerRpg.get(player);
        state.holding = true;
        if (state.ready == null) {
            if (state.stones > 0 && state.stoneWeave != null) {
                state.stones--;
                Ops.stone(state.stoneWeave);
                return true;
            }
            return false;
        }
        String id = state.ready;
        Spell spell = Spell.ALL.get(id);
        if (!canDraw(data, staff(player))) {
            clear(state);
            tell(player, state);
            return true;
        }
        int wait = state.cool.getOrDefault(id, 0) - player.tickCount;
        if (wait > 0) {
            player.displayClientMessage(Component.literal(spell.name() + " còn " + (wait + 19) / 20 + " giây nữa mới vẽ lại được."), true);
            return true;
        }
        ItemStack staff = staff(player);
        boolean bare = staff.isEmpty();
        int rank = rank(data, id);
        float cost = cost(data, id, state.big, bare);
        if (!pay(player, state, cost)) {
            return true;
        }
        float gathered = quickened(state) ? 1 : tempo(player.tickCount - state.castAt);
        state.castAt = player.tickCount;
        float accuracy = Math.min(1, state.accuracy + (rank > 0 ? 0.05f : 0)), big = state.big, quick = state.quick;
        int variant = rank >= 3 ? data.variants.getOrDefault(id, 0) : 0;
        clear(state);
        // Vẽ cẩu thả một phép lớn thì nó nổ ngay trong tay.
        if (accuracy < 0.38f && spell.mana() >= 28 && player.getRandom().nextFloat() < 0.35f) {
            backfire(player, spell.element(), 0.14f);
            player.displayClientMessage(Component.literal("Nét quá méo, " + spell.name() + " nổ ngược vào tay!"), true);
            tell(player, state);
            return true;
        }
        float affinity = Affinity.of(player, spell.element()) * (spell.fused() ? (1 + Affinity.of(player, spell.other())) / 2 : 1);
        float force = neatness(accuracy) * affinity * EDGE[rank] * StaffItem.power(staff, spell) * (bare ? 0.6f : 1) * (data.job.equals(JOB) ? 1 : 0.8f) * quick * gathered * Spellcraft.VARIANT_FORCE[variant];
        float size = (float) Math.sqrt(SCALE[rank]) * big * StaffItem.width(staff) * (bare ? 0.6f : 1) * Spellcraft.VARIANT_SIZE[variant];
        float shake = SWAY[rank] * (1.15f - accuracy) * StaffItem.steady(staff) * (bare ? 2 : 1) * (data.job.equals(JOB) ? 1 : 1.4f);
        Weave weave = new Weave(player, id, force, size, shake);
        if (!Ops.weave(weave)) {
            state.mana += cost;
            tell(player, state);
            return true;
        }
        int cooldown = cooldown(data, id);
        state.cool.put(id, player.tickCount + cooldown);
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        Vec3 eye = player.getEyePosition();
        Fx.send(player.serverLevel(), Fx.Kind.CAST, spell.element(), spell.other(), eye, eye.add(player.getLookAngle()), Math.min(1.4f, 0.8f + spell.mana() * 0.012f), 0, player);
        if (spell.sound() != null) {
            weave.sound(player.position(), spell.sound(), 0.8f, spell.pitch() > 0 ? spell.pitch() : 1);
        }
        Quests.event(player, "spell", id);
        Quests.event(player, "spell", "any");
        if (!bare && StaffItem.wear(staff, spell.wear())) {
            backfire(player, spell.element(), 0.2f);
            player.displayClientMessage(Component.literal("Trượng gãy giữa phép! Giờ vẽ như tay không. Mang tới lò rèn hoặc quấn sợi sậy trong Sổ phép."), true);
            PlayerCombat.sound(player, SoundEvents.ITEM_BREAK, 1, 0.7f);
        }
        tell(player, state);
        return true;
    }

    /** Phím chiêu riêng: phép khắc sẵn trong trượng hiện ra ngay, rồi trượng phải nghỉ. */
    public static boolean engraved(ServerPlayer player) {
        ItemStack staff = staff(player);
        RpgData data = PlayerRpg.get(player);
        if (!(staff.getItem() instanceof StaffItem) || !canDraw(data, staff)) {
            return false;
        }
        String id = StaffItem.engraved(staff);
        if (id.isEmpty() || !Spell.ALL.containsKey(id)) {
            player.displayClientMessage(Component.literal("Trượng chưa khắc phép nào. Phép đã Thuần thì khắc được trong Sổ phép."), true);
            return true;
        }
        long wait = StaffItem.restUntil(staff) - player.level().getGameTime();
        if (wait > 0) {
            player.displayClientMessage(Component.literal("Nét khắc còn nguội, " + (wait + 19) / 20 + " giây nữa mới dùng lại được."), true);
            return true;
        }
        State state = state(player);
        clear(state);
        prepare(player, id, 0.75f, 1);
        state.quick = ENGRAVED;
        StaffItem.rest(staff, player.level().getGameTime() + ENGRAVE_REST);
        tell(player, state);
        return true;
    }

    /** Nhả chuột trái: thôi phun. */
    public static void letGo(ServerPlayer player) {
        state(player).holding = false;
    }

    /** Phép khắc sẵn đã tụ từ trước nên không tính nhịp. */
    private static boolean quickened(State state) {
        return state.quick == ENGRAVED;
    }

    /** Mạch tụ lại giữa hai lần phóng: vẽ vội thì phép nhẹ, vẽ thong thả thì phép nặng, nên người mới không thua xa người vẽ nhanh. */
    public static float tempo(int ticks) {
        return Mth.clamp((float) Math.pow(Math.max(1, ticks) / PACE, 0.8), 0.55f, 1.4f);
    }

    /** Hệ số sát thương theo độ chuẩn: méo thì 0,75, chuẩn hẳn thì 1,25. */
    static float neatness(float accuracy) {
        return Mth.clampedLerp(0.75f, 1.25f, (accuracy - 0.25f) / 0.72f);
    }

    /** Cạn mana vẫn cố được, nhưng trả bằng máu. */
    static boolean pay(ServerPlayer player, State state, float cost) {
        if (state.mana >= cost) {
            state.mana -= cost;
            return true;
        }
        float blood = (cost - state.mana) * 0.007f * player.getMaxHealth();
        if (player.getHealth() - blood < 2) {
            player.displayClientMessage(Component.literal("Cạn mana, và máu cũng không đủ để trả thay."), true);
            return false;
        }
        state.mana = 0;
        player.setHealth(player.getHealth() - blood);
        return true;
    }

    private static void backfire(ServerPlayer player, Element element, float part) {
        player.setHealth(Math.max(1, player.getHealth() - player.getMaxHealth() * part));
        Fx.at(player.serverLevel(), Fx.Kind.BURST, element, null, player.position().add(0, 0.9, 0), 1.6);
        PlayerCombat.sound(player, SoundEvents.GENERIC_EXPLODE, 0.6f, 1.4f);
        player.push(-player.getLookAngle().x * 0.5, 0.25, -player.getLookAngle().z * 0.5);
        player.hurtMarked = true;
    }

    static void practise(ServerPlayer player, String id) {
        RpgData data = PlayerRpg.get(player);
        int before = rank(data, id);
        boolean first = !data.mastery.containsKey("p:" + id);
        data.mastery.merge("p:" + id, 1, Integer::sum);
        int after = rank(data, id);
        if (first) {
            VaeloriaNetwork.toast(player, Component.literal("Phép mới: " + Spell.ALL.get(id).name()), Component.literal(Spell.ALL.get(id).about()));
        } else if (after > before) {
            VaeloriaNetwork.toast(player, Component.literal(Spell.ALL.get(id).name() + ": " + RANKS[after]), Component.literal("Rộng hơn, chuẩn hơn, hồi nhanh hơn và tốn ít mana hơn."));
        }
        if (first || after > before) {
            PlayerRpg.changed(player);
        }
    }

    // ---- áo phép

    public static boolean deflects(ServerPlayer player) {
        Armor armor = state(player).armor;
        return armor != null && armor.deflect && armor.until > player.tickCount;
    }

    /** Quái vừa đánh trúng người đang mặc áo phép. @return true nếu áo chịu trọn đòn này */
    public static boolean struck(ServerPlayer player, io.github.ducklearnit.vaeloria.mob.RpgMob by) {
        Armor armor = state(player).armor;
        if (armor == null || armor.until <= player.tickCount) {
            return false;
        }
        if (armor.reflect > 0 && by.distanceTo(player) < 5) {
            armor.weave.hit(by, armor.reflect, armor.weave.arg("bounce", 0.3f), false);
        }
        if (armor.absorb > 0) {
            armor.absorb--;
            if (armor.absorb == 0) {
                armor.until = 0;
                armor.circle.fadeSoon();
                armor.weave.area(player.position(), armor.weave.radius("burst", 3), armor.weave.spell.power(), 0.8);
                Fx.at(player.serverLevel(), Fx.Kind.BURST, armor.weave.element, armor.weave.spell.other(), player.position(), armor.weave.radius("burst", 3));
            }
            armor.weave.help();
            PlayerCombat.sound(player, SoundEvents.GLASS_BREAK, 1, 0.8f);
            return true;
        }
        armor.weave.help();
        return false;
    }

    static boolean wearing(State state, Player player) {
        return state.armor != null && state.armor.until > player.tickCount;
    }

    // ---- mỗi tick

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        RpgData data = PlayerRpg.get(player);
        if (!mage(data)) {
            return;
        }
        State state = state(player);
        float max = maxMana(data, staff(player));
        state.mana = state.mana < 0 ? max : state.mana;
        boolean moved = player.position().distanceToSqr(state.before) > 1e-4;
        state.before = player.position();
        state.still = moved ? 0 : state.still + 1;
        float regen = state.ready != null ? -0.06f : 0.21f * (state.still > 40 ? player.isCrouching() ? 2.6f : 1.5f : 1) * (PlayerCombat.fighting(player) ? 1 : 1.6f) * (Affinity.vein(player) ? 2 : 1);
        state.mana = Mth.clamp(state.mana + regen, 0, max);
        if (state.still > 40 && player.isCrouching() && player.tickCount % 12 == 0 && state.mana < max) {
            Fx.at(player.serverLevel(), Fx.Kind.PUFF, Element.LIGHT, null, player.position().add(0, 0.9, 0), 1.6);
        }
        if (state.ready != null && player.tickCount > state.readyUntil || !state.drawn.isEmpty() && state.ready == null && player.tickCount > state.strokesUntil) {
            clear(state);
            tell(player, state);
        }
        if (wearing(state, player)) {
            Ops.wear(player, state.armor);
        }
        if (player.tickCount % 4 == 0 && (Math.abs(state.sentMana - state.mana) > 0.3f || state.sentStones != state.stones)) {
            state.sentMana = state.mana;
            state.sentStones = state.stones;
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Mana(state.mana, max, state.stones));
        }
    }

    /** Đang nhẹ như gió thì không đau khi rơi. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && state(player).feather > player.tickCount) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        STATES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        STATES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onStop(ServerStoppedEvent event) {
        STATES.clear();
        Screens.clear();
        Ops.clear();
    }

    /** Vẽ hộ cho lệnh thử: phóng ngay với độ chuẩn cho trước, không tốn mana và không chờ hồi. */
    public static void test(ServerPlayer player, String id, float accuracy) {
        State state = state(player);
        state.cool.clear();
        state.mana = 999;
        state.castAt = player.tickCount - (int) PACE;
        prepare(player, id, accuracy, 1);
        release(player);
        state.holding = true;
    }

    /** Hồi máu do phép, tính là được việc nếu có người thật sự được hồi. */
    static void mend(Weave weave, ServerLevel level, Vec3 at, double radius, float part) {
        for (ServerPlayer friend : Care.party(level, at, radius)) {
            if (friend.getHealth() < friend.getMaxHealth() - 1) {
                Care.heal(weave.player, friend, part);
                weave.help();
            }
        }
    }
}
