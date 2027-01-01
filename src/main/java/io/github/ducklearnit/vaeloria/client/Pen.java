package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.core.Strokes;
import io.github.ducklearnit.vaeloria.magic.Magic;
import io.github.ducklearnit.vaeloria.magic.Spell;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ngọn bút của Pháp Sư: giữ chuột phải thì camera đứng yên, chuột di tới đâu nét sáng theo tới đó, thả ra là xong một nét. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Pen {
    private static final int LIMIT = 240;
    /** Xê dịch dưới chừng này độ thì chưa tính là một điểm mới. */
    private static final double STEP = 0.3;
    private static final double SHORTEST = 3;

    private static boolean drawing;
    private static float yaw;
    private static float pitch;
    private static double x;
    private static double y;
    private static double length;
    private static double step = STEP;
    private static double[] dots = new double[LIMIT * 2];
    private static int count;
    private static long began;
    private static Glyph guess;
    private static float sure;
    private static double[] last = {};
    private static long lastAt;
    private static int lastColor;

    private Pen() {}

    static boolean drawing() {
        return drawing;
    }

    static boolean able(LocalPlayer player) {
        return Magic.canDraw(ClientState.DATA, player.getMainHandItem()) && !player.isSpectator();
    }

    /** Bấm chuột phải. @return true nếu cú bấm này là để vẽ, không phải để mở cửa hay nói chuyện */
    static boolean begin(LocalPlayer player, HitResult look) {
        if (drawing) {
            return true;
        }
        if (!able(player) || Stage.prompting() || look instanceof EntityHitResult entity && !(entity.getEntity() instanceof RpgMob) || look instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && usable(player, hit)) {
            return false;
        }
        drawing = true;
        yaw = player.getYRot();
        pitch = player.getXRot();
        x = y = length = 0;
        step = STEP;
        count = 1;
        dots[0] = dots[1] = 0;
        began = System.currentTimeMillis();
        guess = null;
        return true;
    }

    /** Khối bấm vào thì có chuyện xảy ra: cửa, rương, bếp, nút. */
    private static boolean usable(LocalPlayer player, BlockHitResult hit) {
        Block block = player.level().getBlockState(hit.getBlockPos()).getBlock();
        return block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock || block instanceof ButtonBlock || block instanceof LeverBlock || block instanceof BaseEntityBlock;
    }

    private static double[] now() {
        return java.util.Arrays.copyOf(dots, count * 2);
    }

    /** Chạy ngay sau khi game xoay người theo chuột và trước khi vẽ khung hình: lấy phần xoay làm nét rồi trả camera về chỗ cũ. */
    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.START || !drawing) {
            return;
        }
        if (player == null || mc.screen != null || !able(player)) {
            drawing = false;
            return;
        }
        double dx = player.getYRot() - yaw, dy = player.getXRot() - pitch;
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.yRotO = yaw;
        player.xRotO = pitch;
        player.setYHeadRot(yaw);
        x += dx;
        y += dy;
        io.github.ducklearnit.vaeloria.client.fx.Hands.pen((float) x / 16, (float) -y / 16);
        double leg = Math.hypot(x - dots[count * 2 - 2], y - dots[count * 2 - 1]);
        if (leg >= step) {
            if (count == LIMIT) { // nét dài quá thì bỏ bớt một nửa số điểm
                count = LIMIT / 2;
                for (int i = 0; i < count; i++) {
                    dots[i * 2] = dots[i * 4];
                    dots[i * 2 + 1] = dots[i * 4 + 1];
                }
                step *= 2;
            }
            dots[count * 2] = x;
            dots[count * 2 + 1] = y;
            count++;
            length += leg;
        }
        if (!mc.options.keyUse.isDown()) {
            drawing = false;
            if (length >= SHORTEST && count > 1) {
                double[] stroke = now();
                float[] sent = new float[stroke.length];
                for (int i = 0; i < sent.length; i++) {
                    sent[i] = (float) stroke[i];
                }
                VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Stroke("", sent));
                last = stroke;
                lastAt = System.currentTimeMillis();
                lastColor = color();
            }
        }
    }

    /** Vài lần mỗi giây đoán thử nét đang vẽ để tô màu cho người vẽ biết mình đi đúng hướng. */
    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        io.github.ducklearnit.vaeloria.client.fx.Hands.drawing(drawing, guess != null && guess.element && elements() == 0 ? Element.of(guess.id()) : null);
        if (event.phase != TickEvent.Phase.END || !drawing || length < SHORTEST || Minecraft.getInstance().player == null || Minecraft.getInstance().player.tickCount % 3 != 0) {
            return;
        }
        boolean first = elements() == 0;
        Strokes.Result result = Strokes.read(now(), g -> first == g.element || !first && g.element && g != Glyph.WIND);
        guess = result == null || !result.ok() ? null : result.glyph();
        sure = result == null ? 0 : result.score();
    }

    private static int elements() {
        return ClientState.ready.isEmpty() ? ClientState.glyphs.size() : 0;
    }

    /** Vẽ phép thì chỉ đi chậm được. */
    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (drawing && event.getEntity() == Minecraft.getInstance().player) {
            event.getInput().leftImpulse *= 0.45f;
            event.getInput().forwardImpulse *= 0.45f;
            event.getInput().jumping = false;
            event.getEntity().setSprinting(false);
        }
    }

    private static int color() {
        if (guess != null && guess.element && sure > 0.45f) {
            return Element.of(guess.id()).color;
        }
        return elements() > 0 ? Element.of(ClientState.glyphs.get(0).id()).color : 0xFFD8D0F0;
    }

    static void render(GuiGraphics g, Font font, LocalPlayer player, int width, int height) {
        if (!Magic.canDraw(ClientState.DATA, player.getMainHandItem())) {
            return;
        }
        float cx = width / 2f, cy = height / 2f, scale = height / (float) Minecraft.getInstance().options.fov().get();
        long now = System.currentTimeMillis();
        if (drawing && count > 1) {
            Ui.glow(g, now(), cx, cy, scale, 2.6f, color(), 235);
        } else if (now - lastAt < 260 && last.length > 2) {
            Ui.glow(g, last, cx, cy, scale, 2.6f + (now - lastAt) / 120f, lastColor, (int) (200 * (1 - (now - lastAt) / 260f)));
        }
        if (drawing && length < SHORTEST && now - began > 450) {
            chart(g, font, width, height);
        }
        Spell spell = Spell.ALL.get(ClientState.ready);
        if (spell != null) {
            ring(g, font, spell, cx, cy, now);
        } else if (!ClientState.glyphs.isEmpty()) {
            for (int i = 0; i < ClientState.glyphs.size(); i++) {
                Glyph glyph = ClientState.glyphs.get(i);
                Ui.glow(g, glyph.shape(), cx + (i - (ClientState.glyphs.size() - 1) / 2f) * 22, cy + 34, 7, 1.5f, Element.of(glyph.id()).color, 230);
            }
            if (!drawing) {
                Ui.centered(g, font, "Vẽ tiếp nét hình", (int) cx, (int) cy + 46, Ui.MUTED);
            }
        }
    }

    /** Vòng phép đã khép, đang chờ phóng. */
    private static void ring(GuiGraphics g, Font font, Spell spell, float cx, float cy, long now) {
        float grow = Math.min(1, (now - ClientState.runeAt) / 180f), r = 25 * (0.5f + 0.5f * grow);
        double turn = now / 1400.0;
        int one = spell.element().color, two = spell.other() == null ? one : spell.other().color;
        long wait = ClientState.coolAt - now;
        int alpha = wait > 0 ? 0x50 : 0xD0;
        Ui.circle(g, cx, cy, r, 1.6f, one & 0xFFFFFF | alpha << 24, 40, 0);
        Ui.circle(g, cx, cy, r * 0.8f, 0.8f, two & 0xFFFFFF | alpha << 24, 40, 0);
        Ui.circle(g, cx, cy, r * 0.8f, 0.9f, one & 0xFFFFFF | alpha << 24, 3, turn);
        Ui.circle(g, cx, cy, r * 0.8f, 0.9f, two & 0xFFFFFF | alpha << 24, 3, -turn);
        Glyph shape = spell.glyph();
        for (int i = 0; i < 4; i++) {
            double a = -turn * 0.6 + i * Math.PI / 2;
            Ui.stroke(g, i % 2 == 0 ? Glyph.valueOf(spell.elements().get(i / 2 % spell.elements().size()).toUpperCase(java.util.Locale.ROOT)).shape() : shape.shape(),
                    cx + (float) Math.cos(a) * r * 1.28f, cy + (float) Math.sin(a) * r * 1.28f, 4, 1, (i % 4 == 0 ? one : two) & 0xFFFFFF | alpha << 24);
        }
        Ui.centered(g, font, spell.name(), (int) cx, (int) cy + 42, one | 0xFF000000);
        String note = wait > 0 ? "Còn hồi " + (wait + 999) / 1000 + " giây" : "Nét chuẩn " + Math.round(ClientState.accuracy * 100) + "%, lực " + Math.round(Magic.tempo((int) ((now - ClientState.castAt) / 50)) * 100) + "%";
        Ui.centered(g, font, note, (int) cx, (int) cy + 53, wait > 0 ? 0xFFE08A6A : Ui.MUTED);
    }

    /** Giữ chuột mà chưa vẽ: hiện bảng nét để nhớ lại. */
    private static void chart(GuiGraphics g, Font font, int width, int height) {
        boolean first = elements() == 0;
        List<Glyph> glyphs = java.util.Arrays.stream(Glyph.values()).filter(k -> k.element == first).toList();
        int wide = 36, x0 = width / 2 - glyphs.size() * wide / 2, y0 = height / 2 + 62;
        g.fillGradient(x0 - 6, y0 - 4, x0 + glyphs.size() * wide + 6, y0 + 36, 0xB0101218, 0x90101218);
        for (int i = 0; i < glyphs.size(); i++) {
            Glyph glyph = glyphs.get(i);
            int color = first ? Element.of(glyph.id()).color : Element.of(ClientState.glyphs.get(0).id()).color;
            Ui.stroke(g, glyph.shape(), x0 + i * wide + wide / 2f, y0 + 11, 9, 1.6f, color | 0xFF000000);
            Ui.centered(g, font, glyph.title, x0 + i * wide + wide / 2, y0 + 25, Ui.INK);
        }
    }
}
