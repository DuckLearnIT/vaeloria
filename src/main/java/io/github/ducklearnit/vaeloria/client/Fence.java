package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.block.VeinBlock;
import io.github.ducklearnit.vaeloria.client.fx.Swings;
import io.github.ducklearnit.vaeloria.combat.Blade;
import io.github.ducklearnit.vaeloria.combat.Blade.Act;
import io.github.ducklearnit.vaeloria.combat.Training;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.item.RpgShield;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tay kiếm của người chơi: đọc cú vẩy chuột quanh lúc bấm thành hướng chém hay hướng đỡ.
 * Trong lúc vẩy, camera chỉ quay theo một phần nhỏ nên tâm ngắm không văng khỏi con quái, và không bao giờ bị kéo ngược lại.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Fence {
    /** Bấm xong mà chừng này mili giây không vẩy thì là nhát đâm. */
    private static final int DECIDE = 110;
    /** Phần vẩy ngay trước lúc bấm vẫn được tính. */
    private static final int EARLY = 90;
    /** Camera giữ lại chừng này phần của cú vẩy. */
    private static final float LOOSE = 0.3f;
    /** Sau khi đã rõ hướng, camera trở lại bình thường trong chừng này mili giây. */
    private static final int SETTLE = 170;
    private static final int TRACE = 24;

    private static float yaw;
    private static float pitch;
    private static boolean primed;
    private static final double[] DX = new double[TRACE];
    private static final double[] DY = new double[TRACE];
    private static final long[] AT = new long[TRACE];
    private static int head;

    /** Cú bấm đang chờ rõ hướng. {@code kind}: 0 tay phải chém, 1 tay trái chém, 2 đỡ. */
    private static int pending = -1;
    private static long pressedAt;
    private static int frames;
    private static double x;
    private static double y;
    private static long loosenedAt;
    private static boolean leftDown;
    private static boolean rightDown;
    private static boolean charging;
    private static boolean sheathing;
    private static long sheathAsked;
    private static Cut shown = Cut.THRUST;
    private static long shownAt;
    private static boolean shownGuard;

    private Fence() {}

    private static void send(Act act, Cut cut, int hand) {
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Sword((byte) act.ordinal(), (byte) cut.ordinal(), (byte) hand));
    }

    static String style(LocalPlayer player) {
        return player == null || player.isSpectator() || player.isPassenger() ? null : Blade.held(player);
    }

    /** Cú bấm này dành cho khối hay người trước mặt chứ không phải để vung kiếm. */
    private static boolean busy(LocalPlayer player, HitResult look, boolean right) {
        if (look instanceof EntityHitResult hit) {
            return right && !(hit.getEntity() instanceof RpgMob);
        }
        if (look instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            var state = player.level().getBlockState(hit.getBlockPos());
            return right ? !foe(player) && !state.isAir() && !(state.getBlock().getClass() == net.minecraft.world.level.block.Block.class) : state.getBlock() instanceof VeinBlock;
        }
        return false;
    }

    private static boolean foe(LocalPlayer player) {
        return !player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(7), RpgMob::isAlive).isEmpty();
    }

    /** Ngay sau khi game xoay người theo chuột, trước khi vẽ khung hình. */
    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        String style = style(player);
        if (style == null || mc.screen != null) {
            primed = false;
            pending = -1;
            leftDown = rightDown = charging = sheathing = false;
            return;
        }
        long now = System.currentTimeMillis();
        if (!primed) {
            primed = true;
            yaw = player.getYRot();
            pitch = player.getXRot();
        }
        double dx = player.getYRot() - yaw, dy = player.getXRot() - pitch;
        if (Math.abs(dx) > 90 || Math.abs(dy) > 90) { // bị dịch chuyển hay lệnh xoay người, không phải chuột
            dx = dy = 0;
        }
        DX[head] = dx;
        DY[head] = dy;
        AT[head] = now;
        head = (head + 1) % TRACE;

        buttons(mc, player, style, now);

        if (pending >= 0) {
            frames++;
            x += dx;
            y += dy;
            Cut cut = Cut.read(x, y);
            if (cut != Cut.THRUST || now - pressedAt >= DECIDE && frames >= 2) {
                resolve(cut, now);
            }
        }
        float loose = pending >= 0 ? LOOSE : now - loosenedAt < SETTLE ? LOOSE + (1 - LOOSE) * (now - loosenedAt) / SETTLE : 1;
        if (loose < 1 && (dx != 0 || dy != 0)) {
            float turn = (float) (dx * (1 - loose)), nod = (float) (dy * (1 - loose));
            player.setYRot(player.getYRot() - turn);
            player.setXRot(player.getXRot() - nod);
            player.yRotO -= turn;
            player.xRotO -= nod;
        }
        yaw = player.getYRot();
        pitch = player.getXRot();
    }

    private static void begin(int kind, long now) {
        pending = kind;
        pressedAt = now;
        frames = 0;
        x = y = 0;
        for (int i = 0; i < TRACE; i++) { // tay thường vẩy trước khi kịp bấm một chút
            if (now - AT[i] <= EARLY && AT[i] > 0) {
                x += DX[i];
                y += DY[i];
            }
        }
        x -= DX[Math.floorMod(head - 1, TRACE)]; // khung hình này sẽ được cộng ngay sau đây
        y -= DY[Math.floorMod(head - 1, TRACE)];
    }

    private static void resolve(Cut cut, long now) {
        int kind = pending;
        pending = -1;
        loosenedAt = now;
        shown = cut;
        shownAt = now;
        shownGuard = kind == 2;
        send(kind == 2 ? Act.TURN : Act.CUT, cut, kind == 1 ? 1 : 0);
    }

    private static void buttons(Minecraft mc, LocalPlayer player, String style, long now) {
        boolean left = mc.options.keyAttack.isDown(), right = mc.options.keyUse.isDown();
        boolean shield = player.getOffhandItem().getItem() instanceof RpgShield;
        if (left && !leftDown && !busy(player, mc.hitResult, false)) {
            if (style.equals(Blade.GREAT)) {
                charging = true;
                send(Act.CHARGE, Cut.THRUST, 0);
            } else {
                begin(0, now);
            }
        }
        if (!left && charging) { // đại kiếm: hướng lấy lúc nhả chuột
            charging = false;
            begin(0, now);
        }
        if (right && !rightDown && !busy(player, mc.hitResult, true) && !Stage.prompting()) {
            switch (style) {
                case Blade.TWIN -> begin(1, now);
                case Blade.DRAWN -> {
                    sheathing = true;
                    sheathAsked = 0;
                }
                case Blade.GREAT -> { }
                default -> {
                    if (!shield) {
                        send(Act.GUARD, Cut.THRUST, 0);
                        begin(2, now);
                    }
                }
            }
        }
        if (sheathing) {
            if (!right) {
                sheathing = false;
                send(Act.LOOSE, Cut.THRUST, 0);
            } else if (!Swings.sheathed && pending < 0 && now - sheathAsked > 120) { // giữ chuột thì cứ rút xong lại tra
                sheathAsked = now;
                send(Act.SHEATHE, Cut.THRUST, 0);
            }
        }
        leftDown = left;
        rightDown = right;
    }

    /** Chặn cú đánh của game gốc; cú bấm quá nhanh lọt giữa hai khung hình thì nhận ở đây. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        String style = style(player);
        if (style == null || event.isCanceled()) {
            return;
        }
        if (event.isAttack()) {
            if (busy(player, mc.hitResult, false)) {
                return;
            }
            boolean block = mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK;
            if (!block || foe(player)) {
                event.setCanceled(true);
            }
            event.setSwingHand(false);
            if (!mc.options.keyAttack.isDown() && !leftDown && pending < 0 && System.currentTimeMillis() - pressedAt > 60) {
                if (style.equals(Blade.GREAT)) {
                    send(Act.CHARGE, Cut.THRUST, 0);
                }
                begin(0, System.currentTimeMillis());
            }
        } else if (event.isUseItem() && !busy(player, mc.hitResult, true) && !(player.getOffhandItem().getItem() instanceof RpgShield && !style.equals(Blade.TWIN))) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    /** Tra kiếm chờ thời cơ và ghì đại kiếm thì đi chậm lại. */
    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.getInstance().player || style(Minecraft.getInstance().player) == null) {
            return;
        }
        float slow = charging ? 0.55f : sheathing ? 0.7f : 1;
        event.getInput().leftImpulse *= slow;
        event.getInput().forwardImpulse *= slow;
        if (slow < 1) {
            event.getEntity().setSprinting(false);
        }
    }

    // ---- vẽ quanh tâm ngắm

    private static final double[][] ARROW = {{-0.55, 0.28, 0, -0.28, 0.55, 0.28}};

    /** Dấu góc nhỏ chỉ về một hướng; đâm là chấm tròn. */
    private static void mark(GuiGraphics g, Cut cut, float cx, float cy, float size, float thick, int color) {
        if (cut == Cut.THRUST) {
            Ui.circle(g, cx, cy, size * 0.42f, thick, color, 12, 0);
            return;
        }
        double a = Math.atan2(cut.y, cut.x) + Math.PI / 2, c = Math.cos(a), s = Math.sin(a);
        double[] p = new double[6];
        for (int i = 0; i < 3; i++) {
            double u = ARROW[0][i * 2], v = ARROW[0][i * 2 + 1];
            p[i * 2] = u * c - v * s;
            p[i * 2 + 1] = u * s + v * c;
        }
        Ui.stroke(g, p, cx, cy, size, thick, color);
    }

    static void render(GuiGraphics g, Font font, LocalPlayer player, int width, int height, float partial) {
        String style = style(player);
        if (style == null) {
            return;
        }
        float cx = width / 2f, cy = height / 2f;
        long now = System.currentTimeMillis();
        RpgMob foe = threat(player);
        // hướng quái sắp đánh: dấu góc lớn ở đúng bên phải vẩy chuột tới
        if (foe != null) {
            float left = foe.windup(foe.move()) - foe.moveTick - partial, near = 1 - Math.min(1, left / 14);
            boolean parry = foe.move().parry();
            Cut side = foe.side();
            int color = parry ? 0xFFF2D8 : 0xFF5040, alpha = (int) (90 + 165 * near) << 24;
            float r = 30 - 9 * near;
            if (parry) {
                mark(g, side, cx + side.x * r, cy + side.y * r, 9 + 3 * near, 1.6f + near, color | alpha);
                if (side == Cut.THRUST) {
                    Ui.circle(g, cx, cy, 15 - 6 * near, 1.4f + near, color | alpha, 24, 0);
                }
            } else {
                Ui.circle(g, cx, cy, 20 - 4 * near, 1.5f, color | alpha, 24, 0);
            }
        }
        // hướng vừa chọn
        float age = (now - shownAt) / 260f;
        if (age < 1) {
            int fade = (int) (255 * (1 - age)) << 24, color = shownGuard ? 0xA8D8FF : 0xFFE6A0;
            float r = 11 + 7 * age;
            mark(g, shown, cx + shown.x * r, cy + shown.y * r, 6.5f, 2, color | fade);
        }
        // nhịp: vạch ngắn đầy dần dưới tâm ngắm, sáng vàng trong khoảng đúng nhịp
        float since = Swings.now() + partial - Swings.beatAt;
        int beat = Math.max(4, Swings.beat);
        if (since < beat + 6) {
            float part = Math.min(1, since / beat);
            boolean ripe = since >= beat - 1;
            int y = (int) cy + 13;
            g.fill((int) cx - 10, y, (int) cx + 10, y + 1, 0x50101218);
            g.fill((int) (cx - 10 * part), y, (int) Math.ceil(cx + 10 * part), y + 1, ripe ? 0xFFFFD860 : 0xA0E8E0D0);
        }
        gauge(g, style, cx, cy, partial);
        chain(g, font, style, (int) cx, (int) cy);
        // tên chiêu vừa ra
        float shownFor = (now - Swings.artAt) / 1000f;
        Art art = Swings.own ? io.github.ducklearnit.vaeloria.combat.Blade.own(io.github.ducklearnit.vaeloria.client.ClientState.DATA, style) : Art.ALL.get(Swings.art);
        if (art != null && shownFor < 1.3f) {
            int alpha = (int) (255 * Math.min(1, Math.min(shownFor / 0.08f, (1.3f - shownFor) / 0.4f)));
            if (alpha > 8) {
                g.pose().pushPose();
                float grow = 1.25f - 0.1f * Math.min(1, shownFor / 0.15f);
                g.pose().translate(cx, cy + 40, 0);
                g.pose().scale(grow, grow, 1);
                g.drawString(font, art.name(), -font.width(art.name()) / 2, 0, 0xFFE9B8 | alpha << 24);
                g.pose().popPose();
            }
        }
    }

    /** Lực rút và lực tích: vòng mảnh quanh tâm ngắm. */
    private static void gauge(GuiGraphics g, String style, float cx, float cy, float partial) {
        int[] held = Swings.held();
        if (style.equals(Blade.DRAWN) && held[0] >= 0) {
            float part = Math.min(1, (held[0] + partial) / Blade.PATIENCE);
            Ui.arc(g, cx, cy, 9, 1.4f, part >= 1 ? 0xFFFFFFFF : 0xC09CC8FF, part);
        } else if (style.equals(Blade.GREAT) && held[1] >= 0) {
            int level = Blade.level(held[1]);
            for (int i = 0; i < 3; i++) {
                int from = i == 0 ? 0 : Blade.LEVELS[i - 1];
                float part = Math.min(1, Math.max(0, (held[1] + partial - from) / (Blade.LEVELS[i] - from)));
                int x = (int) cx - 14 + i * 10;
                g.fill(x, (int) cy + 16, x + 8, (int) cy + 18, 0x60101218);
                g.fill(x, (int) cy + 16, x + Math.round(8 * part), (int) cy + 18, i < level ? 0xFFFFD860 : 0xC0B4C4DC);
            }
        }
    }

    /** Chuỗi nhát đang nối, và những nhát kế có thể thành chiêu. */
    private static void chain(GuiGraphics g, Font font, String style, int cx, int cy) {
        String typed = Swings.typed;
        int link = Swings.beat + 20 + (style.equals(Blade.WILLOW) ? 8 : 0);
        if (System.currentTimeMillis() - Swings.artAt < 1000 || typed.isEmpty() || Swings.now() - Swings.typedAt > link || style.equals(Blade.DRAWN)) {
            return;
        }
        int y = cy + 27, x = cx - (typed.length() - 1) * 6;
        for (int i = 0; i < typed.length(); i++) {
            symbol(g, font, style, typed.charAt(i), x + i * 12, y, 0xE0FFE9B8);
        }
        if (!io.github.ducklearnit.vaeloria.client.fx.FxConfig.hints()) {
            return;
        }
        Set<String> known = Blade.usable(ClientState.DATA, style);
        int row = 0;
        for (Art art : Art.of(style)) {
            if (!known.contains(art.id()) || row >= 2 || Art.rank(ClientState.DATA.arts.getOrDefault(art.id(), 0)) >= 2) {
                continue;
            }
            for (int n = Math.min(typed.length(), art.keys().length() - 1); n > 0; n--) {
                if (art.keys().startsWith(typed.substring(typed.length() - n))) {
                    int at = y + 13 + row * 10, left = cx - 34;
                    for (int i = n; i < art.keys().length(); i++) {
                        symbol(g, font, style, art.keys().charAt(i), left + (i - n) * 9, at, 0xB0FFFFFF);
                    }
                    g.pose().pushPose();
                    g.pose().translate(left + (art.keys().length() - n) * 9, at - 3, 0);
                    g.pose().scale(0.75f, 0.75f, 1);
                    g.drawString(font, art.name(), 0, 0, 0xB0E8E0D0);
                    g.pose().popPose();
                    row++;
                    break;
                }
            }
        }
    }

    /** Một nhát trong chuỗi, dùng chung cho sổ kiếm. */
    static void symbol(GuiGraphics g, Font font, String style, char key, float x, float y, int color) {
        if (style.equals(Blade.TWIN)) {
            boolean right = key == 'P';
            Ui.circle(g, x, y, 3.4f, 1.1f, right ? color : color & 0xFF000000 | 0x9CD8D0, 12, 0);
            g.fill((int) (right ? x : x - 3), (int) y - 1, (int) (right ? x + 4 : x + 1), (int) y + 1, right ? color : color & 0xFF000000 | 0x9CD8D0);
            return;
        }
        Cut cut = Cut.of(key);
        if (cut != null) {
            mark(g, cut, x, y, 4.6f, 1.3f, color);
            return;
        }
        Cut way = switch (key) {
            case '<' -> Cut.LEFT;
            case '>' -> Cut.RIGHT;
            case '^' -> Cut.UP;
            case 'v' -> Cut.DOWN;
            default -> null;
        };
        if (way != null) { // né: dấu góc đôi
            mark(g, way, x - way.x * 1.8f, y - way.y * 1.8f, 4, 1.2f, color & 0xFF000000 | 0x9CE8A8);
            mark(g, way, x + way.x * 1.8f, y + way.y * 1.8f, 4, 1.2f, color & 0xFF000000 | 0x9CE8A8);
        } else {
            Ui.circle(g, x, y, 3.2f, 1.2f, color & 0xFF000000 | 0x9CC8FF, 6, 0);
        }
    }

    private static RpgMob threat(LocalPlayer player) {
        RpgMob best = null;
        double closest = 9;
        for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(9))) {
            if (mob.isAlive() && mob.move() != null && mob.moveTick < mob.windup(mob.move()) && !mob.kind().draws(mob.move())) {
                double d = mob.distanceTo(player) - mob.getBbWidth() / 2;
                double facing = mob.position().subtract(player.position()).multiply(1, 0, 1).normalize().dot(player.getLookAngle());
                if (d < mob.move().range() + 2 && facing > 0.3 && d - facing < closest) {
                    best = mob;
                    closest = d - facing;
                }
            }
        }
        return best;
    }

    /** Dùng khi thử bằng lệnh và bài hướng dẫn. */
    static List<Art> known(String style) {
        Set<String> ids = Blade.usable(ClientState.DATA, style);
        return Art.of(style).stream().filter(a -> ids.contains(a.id())).toList();
    }

    static boolean trained() {
        return Training.rank(ClientState.DATA, CombatData.STYLES.get(Blade.LONG)) != Training.Rank.NONE;
    }
}
