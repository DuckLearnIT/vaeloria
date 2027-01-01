package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.item.GearItem;
import io.github.ducklearnit.vaeloria.magic.Magic;
import io.github.ducklearnit.vaeloria.item.RpgShield;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Thể lực, né, đỡ, khiên và các đòn theo vũ khí của người chơi. Trạng thái chỉ sống trong phiên chơi. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class PlayerCombat {
    /** PARRY là chuột phải, BASIC là chuột trái của vũ khí bắn xa, SKILL là chiêu riêng. */
    public enum Move { DODGE, PARRY, HEAVY, ULTIMATE, BASIC, SKILL, LET_GO }

    public static final float MAX_STAMINA = 100;
    public static final int MAX_VAN = 100;
    static final int ULTIMATE_COST = 50;
    private static final int COMBO_WINDOW = 24;
    /** Trong khoảng này thì đòn tầm xa vẫn tính là dám bước vào tầm gươm, được đủ Vân. */
    private static final double DARING = 9;

    public static final class State {
        /** Bùa từ bia rêu: thể lực hồi nhanh hơn. */
        public int boostUntil;
        public float stamina = MAX_STAMINA;
        public int fightUntil;
        public Element element = Element.FIRE;
        int restAt;
        public int safeUntil;
        int parryUntil;
        int parryReady;
        int combo;
        int comboUntil;
        int basicReady;
        int skillReady;
        int riposteUntil;
        /** Vừa đổi hệ: phát đầu của Pháp Sư mạnh thêm. */
        boolean fresh;
        /** Lần né này đã được thưởng Vân chưa. */
        boolean dared;
        int wardUntil;
        float ward = 1;
        /** Phần sát thương còn lại sau khi khiên đỡ, chỉ dùng cho đòn đang tới. */
        float guard = 1;
        private float sentStamina = -1;
        private int sentVan = -1;
        private int sentSkill = -1;
        private Element sentElement;
    }

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();

    private PlayerCombat() {}

    public static State state(Player player) {
        return STATES.computeIfAbsent(player.getUUID(), id -> new State());
    }

    public static boolean fighting(Player player) {
        return state(player).fightUntil > player.tickCount;
    }

    /** @return nhánh vũ khí đang cầm ở tay chính, null nếu không cầm vũ khí của mod */
    public static CombatData.Style style(Player player) {
        return player.getMainHandItem().getItem() instanceof GearItem gear ? gear.style() : null;
    }

    static boolean spend(ServerPlayer player, State state, float cost) {
        if (state.stamina < cost) {
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("tired", player.getId(), 0));
            return false;
        }
        state.stamina -= cost;
        state.restAt = player.tickCount + 16;
        return true;
    }

    public static void sound(Entity at, SoundEvent sound, float volume, float pitch) {
        at.level().playSound(null, at.blockPosition(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static void act(ServerPlayer player, Move move, float strafe, float forward) {
        State state = state(player);
        if (player.isSpectator() || player.isPassenger() && move != Move.ULTIMATE) {
            return;
        }
        CombatData.Style style = style(player);
        if (move == Move.DODGE) {
            if (player.onGround() || player.isInWater()) {
                dodge(player, state, strafe, forward);
            }
            return;
        }
        if (move == Move.LET_GO) {
            Magic.letGo(player);
            return;
        }
        if (move == Move.BASIC && Magic.canDraw(PlayerRpg.get(player), player.getMainHandItem()) && Magic.release(player) || style == null) {
            return;
        }
        switch (move) {
            case PARRY -> right(player, state, style);
            case BASIC -> basic(player, state, style);
            case HEAVY -> use(player, state, style, style.heavy());
            case SKILL -> {
                if (!Magic.engraved(player)) {
                    skill(player, state, style);
                }
            }
            case ULTIMATE -> {
                if (!Blade.ultimate(player, state) && !Hunt.ultimate(player) && !Bulwark.ultimate(player)) {
                    use(player, state, style, Training.ultimate(PlayerRpg.get(player), style));
                }
            }
            default -> { }
        }
    }

    /** Chuột phải, tùy nhánh: đỡ, đổi hệ hoặc ra một chiêu. */
    private static void right(ServerPlayer player, State state, CombatData.Style style) {
        switch (style.right() == null ? "none" : style.right()) {
            case "none" -> { }
            case "parry" -> {
                if (player.tickCount >= state.parryReady && spend(player, state, 15)) {
                    state.parryUntil = player.tickCount + 5;
                    state.parryReady = player.tickCount + 12;
                    player.swing(InteractionHand.MAIN_HAND, true);
                }
            }
            case "element" -> {
                state.element = state.element.next();
                state.fresh = true;
                Skills.puff(player, state.element);
            }
            default -> use(player, state, style, style.right());
        }
    }

    private static void skill(ServerPlayer player, State state, CombatData.Style style) {
        String id = Training.slot(PlayerRpg.get(player), style);
        if (id == null) {
            player.displayClientMessage(Component.literal("Bạn chưa học chiêu riêng nào của " + style.name().toLowerCase(java.util.Locale.ROOT) + "."), true);
        } else if (player.tickCount >= state.skillReady && use(player, state, style, id)) {
            state.skillReady = player.tickCount + CombatData.SKILLS.get(id).cooldown();
        }
    }

    /** Trả giá rồi ra chiêu. Chiêu không ra được thì không mất gì. */
    private static boolean use(ServerPlayer player, State state, CombatData.Style style, String id) {
        CombatData.Skill skill = id == null ? null : CombatData.SKILLS.get(id);
        RpgData data = PlayerRpg.get(player);
        if (skill == null || data.van < skill.van() || !spend(player, state, skill.stamina())) {
            return false;
        }
        boolean strong = state.fresh;
        float boost = Training.power(player, style) * fresh(player, state);
        if (!Skills.cast(player, state, skill, boost)) {
            state.stamina += skill.stamina();
            state.fresh = strong;
            return false;
        }
        if (skill.van() > 0) {
            data.van -= skill.van();
            PlayerRpg.changed(player);
        }
        Quests.event(player, skill.van() > 0 ? "ultimate" : "skill", id);
        return true;
    }

    /** Chuột trái của vũ khí bắn xa. Vũ khí kéo dây thì chuột trái là đòn gạt ở tầm gần. */
    private static void basic(ServerPlayer player, State state, CombatData.Style style) {
        if (style.melee() || style.kind().equals("hunt") || style.kind().equals("hold") || player.tickCount < state.basicReady || player.isUsingItem()) {
            return;
        }
        if (style.kind().equals("bow")) {
            if (use(player, state, style, style.bash())) {
                state.basicReady = player.tickCount + 16;
            }
        } else if (spend(player, state, style.stamina())) {
            state.basicReady = player.tickCount + style.every();
            Shots.fire(player, style.shot(), state.element, style.power() * combo(player, state, style) * fresh(player, state), 1, 0);
            player.swing(InteractionHand.MAIN_HAND, true);
        }
    }

    /** Buông dây. {@code draw} là độ kéo, 1 là hết cỡ. */
    public static void loose(ServerPlayer player, CombatData.Style style, float draw) {
        State state = state(player);
        boolean tired = state.stamina < style.stamina();
        if (!tired) {
            spend(player, state, style.stamina() * draw);
        }
        Shots.fire(player, style.shot(), state.element, style.power() * (0.25f + 0.75f * draw) * (tired ? 0.5f : 1) * fresh(player, state), draw, tired ? 4 : 0.4f);
    }

    /** Phát đầu sau khi đổi hệ, nghề có nội tại "fresh" thì mạnh thêm. */
    private static float fresh(Player player, State state) {
        float boost = state.fresh ? Training.trait(player, "fresh", 1) : 1;
        state.fresh = false;
        return boost;
    }

    private static void dodge(ServerPlayer player, State state, float strafe, float forward) {
        if (Hunt.dodging(player) || Bulwark.dodging(player)) {
            return;
        }
        if (!spend(player, state, Bulwark.dodgeCost(player, Blade.dodgeCost(player, Training.trait(player, "dodge_cost", 25))))) {
            return;
        }
        player.stopUsingItem();
        Vec3 ahead = flat(player), left = new Vec3(ahead.z, 0, -ahead.x);
        Vec3 dir = ahead.scale(forward).add(left.scale(strafe));
        dir = dir.lengthSqr() < 0.01 ? ahead.scale(-1) : dir.normalize();
        player.setDeltaMovement(dir.x * 1.05, 0.18, dir.z * 1.05);
        player.hurtMarked = true;
        state.safeUntil = player.tickCount + 6;
        state.dared = false;
        Quests.event(player, "dodge", "any");
        sound(player, SoundEvents.PHANTOM_FLAP, 0.5f, 1.7f);
        io.github.ducklearnit.vaeloria.magic.Fx.send(player.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.STEP, null, null, player.position(), player.position().add(dir), 1, 0, player);
        Bulwark.dodge(player, strafe == 0 && forward == 0 ? -1 : forward);
        Hunt.dodge(player, strafe, dir == ahead.scale(-1) || strafe == 0 && forward == 0 ? -1 : forward);
        Blade.dodge(player, strafe, dir == ahead.scale(-1) || strafe == 0 && forward == 0 ? -1 : forward);
    }

    public static Vec3 flat(Player player) {
        double yaw = Math.toRadians(player.getYRot());
        return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
    }

    /** Chém mọi mục tiêu trước mặt; {@code cone} là cos của nửa góc, -1 là cả vòng. */
    static int sweep(ServerPlayer player, double reach, double cone, Strike strike, double push) {
        player.swing(InteractionHand.MAIN_HAND, true);
        ServerLevel level = player.serverLevel();
        Vec3 look = flat(player);
        String sword = Blade.held(player);
        Blade.show(player, sword == null ? Blade.LONG : sword, io.github.ducklearnit.vaeloria.core.Cut.LEFT, 0, cone <= -1 ? 10 : 8, (float) reach, 14, "");
        int struck = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach, 1.6, reach), e -> canHit(player, e))) {
            Vec3 to = target.position().subtract(player.position()).multiply(1, 0, 1);
            if (to.length() <= reach + target.getBbWidth() / 2 && (cone <= -1 || to.normalize().dot(look) >= cone) && strike.hit(player, target, push)) {
                struck++;
            }
        }
        player.resetAttackStrengthTicker();
        return struck;
    }

    public static boolean canHit(Player player, LivingEntity target) {
        return target != player && target.isAlive() && target.isAttackable() && !target.isInvulnerable() && !target.isAlliedTo(player)
                && !(target instanceof net.minecraft.world.entity.decoration.ArmorStand) && target != player.getVehicle() && !(target instanceof Player);
    }

    /** Hệ số của nhát này trong chuỗi đòn thường. */
    static float combo(Player player, State state, CombatData.Style style) {
        if (style == null || style.combo() == null) {
            return 1;
        }
        state.combo = player.tickCount < state.comboUntil ? state.combo % style.combo().size() + 1 : 1;
        state.comboUntil = player.tickCount + COMBO_WINDOW;
        return style.combo().get(state.combo - 1);
    }

    static boolean dodging(Player player) {
        return state(player).safeUntil > player.tickCount;
    }

    /** Né xuyên qua đòn: người cầm vũ khí bắn xa được Vân vì đã đứng trong tầm gươm. */
    static void dodged(ServerPlayer player) {
        State state = state(player);
        CombatData.Style style = style(player);
        if (!state.dared && style != null && !style.melee()) {
            state.dared = true;
            gainVan(player, 15);
        }
    }

    static boolean facing(Player player, Entity attacker) {
        Vec3 to = attacker.position().subtract(player.position()).multiply(1, 0, 1).normalize();
        return to.dot(flat(player)) >= 0.2;
    }

    /** @return true nếu đòn vừa bị đỡ đúng nhịp */
    static boolean parried(ServerPlayer player, Entity attacker) {
        State state = state(player);
        if (state.parryUntil <= player.tickCount || !facing(player, attacker)) {
            return false;
        }
        state.parryUntil = 0;
        perfect(player, state, attacker);
        return true;
    }

    static void perfect(ServerPlayer player, State state, Entity attacker) {
        Vec3 to = attacker.position().subtract(player.position()).multiply(1, 0, 1).normalize();
        state.stamina = Math.min(MAX_STAMINA, state.stamina + 15);
        gainVan(player, 25);
        sound(player, SoundEvents.SHIELD_BLOCK, 1, 1.4f);
        sound(player, SoundEvents.ANVIL_LAND, 0.25f, 1.9f);
        Vec3 at = player.getEyePosition().add(to.scale(0.9)).add(0, -0.3, 0);
        io.github.ducklearnit.vaeloria.magic.Fx.send(player.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.GUARD, null, null, at, at, 1, 1, player);
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("parry", player.getId(), 0));
        state.riposteUntil = player.tickCount + 32;
        Quests.event(player, "parry", "any");
    }

    /**
     * Khiên đang giơ đỡ đòn này thế nào. Đòn đỏ cũng đỡ được nhưng tốn sức gấp đôi.
     *
     * @return true nếu giơ khiên đúng nhịp nên đòn hỏng hẳn
     */
    static boolean guarded(ServerPlayer player, RpgMob.MobHit hit) {
        State state = state(player);
        state.guard = 1;
        if (!player.isUsingItem() || !(player.getUseItem().getItem() instanceof RpgShield shield) || !facing(player, hit.mob())) {
            return false;
        }
        if (player.getTicksUsingItem() <= Training.trait(player, "guard_window", 5) && hit.move().parry()) {
            perfect(player, state, hit.mob());
            Quests.event(player, "block", "any");
            return true;
        }
        float cost = (hit.move().parry() ? 12 : 24) * Training.trait(player, "guard_cost", 1);
        if (state.stamina < cost) {
            state.stamina = 0;
            player.stopUsingItem();
            player.getCooldowns().addCooldown(shield, 40);
            sound(player, SoundEvents.SHIELD_BREAK, 1, 0.9f);
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("tired", player.getId(), 0));
            return false;
        }
        state.stamina -= cost;
        state.restAt = player.tickCount + 16;
        state.guard = 1 - shield.block(player.getUseItem());
        gainVan(player, 8);
        sound(player, SoundEvents.SHIELD_BLOCK, 1, 0.8f);
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Effect("block", player.getId(), 0));
        Quests.event(player, "block", "any");
        return false;
    }

    /** Che chở trong một lúc: nhân sát thương nhận vào với {@code factor}. */
    public static void ward(Player player, float factor, int ticks) {
        State state = state(player);
        if (state.wardUntil <= player.tickCount || factor <= state.ward) {
            state.ward = factor;
            state.wardUntil = player.tickCount + ticks;
        }
    }

    /** Hệ số sát thương nhận vào: khiên, phép che chở và nội tại của nghề. */
    static float shelter(Player player) {
        State state = state(player);
        float factor = state.guard * (state.wardUntil > player.tickCount ? state.ward : 1) * Training.trait(player, "taken", 1);
        state.guard = 1;
        return factor;
    }

    public static void gainVan(Player player, int amount) {
        RpgData data = PlayerRpg.get(player);
        data.van = Math.min(MAX_VAN, data.van + amount);
    }

    /** Vân của đòn tầm xa: đứng gần mới được đủ. */
    public static int rangedVan(Player player, Entity target, int full) {
        return player.distanceTo(target) <= DARING ? full : full / 3;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        State state = state(player);
        boolean holding = player.isUsingItem() && player.getUseItem().getItem() instanceof RpgShield || Bulwark.guarding(player);
        if (player.tickCount >= state.restAt && state.stamina < MAX_STAMINA) {
            state.stamina = Math.min(MAX_STAMINA, state.stamina + (player.tickCount < state.boostUntil ? 2.6f : 1.5f) * (holding ? 0.35f : 1));
        }
        int van = PlayerRpg.get(player).van;
        int skill = Math.max(0, state.skillReady - player.tickCount);
        // Máy khách tự đếm lùi, chỉ cần báo khi bắt đầu hồi chiêu và khi xong.
        boolean skillChanged = state.sentSkill < 0 || skill > state.sentSkill || skill == 0 && state.sentSkill > 0;
        if (player.tickCount % 2 == 0 && (state.sentStamina != state.stamina || state.sentVan != van || skillChanged || state.sentElement != state.element)) {
            state.sentStamina = state.stamina;
            state.sentVan = van;
            state.sentElement = state.element;
            VaeloriaNetwork.send(player, new VaeloriaNetwork.Vitals(state.stamina, van, skill, state.element.ordinal()));
        }
        if (player.tickCount % 2 == 0) {
            state.sentSkill = skill;
        }
    }

    /** Người chơi mới (vừa vào, vừa hồi sinh) đếm tick lại từ đầu nên mọi mốc thời gian cũ đều sai. */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        STATES.remove(event.getEntity().getUUID());
        Blade.forget(event.getEntity());
        Hunt.forget(event.getEntity());
        Bulwark.forget(event.getEntity());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        STATES.remove(event.getEntity().getUUID());
        Blade.forget(event.getEntity());
    }
}
