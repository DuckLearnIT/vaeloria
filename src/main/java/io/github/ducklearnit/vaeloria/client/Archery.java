package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.fx.Draws;
import io.github.ducklearnit.vaeloria.combat.Hunt;
import io.github.ducklearnit.vaeloria.combat.Hunt.Act;
import io.github.ducklearnit.vaeloria.combat.Snare;
import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.Breath;
import io.github.ducklearnit.vaeloria.core.Tip;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Tay cung của người chơi: giữ chuột phải để kéo, lăn chuột đổi đầu tên, chuột trái tùy vũ khí; và vòng ngắm quanh tâm màn hình. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Archery {
    private static boolean leftDown;
    private static boolean rightDown;
    /** Bấm nhanh hơn một nhịp game thì phím đã nhả trước khi kịp xem, nên ghi lại cú bấm. */
    private static boolean leftTap, rightTap;
    private static boolean drawing;
    private static int began;
    private static String last = "";
    private static long pickedAt;

    private Archery() {}

    private static void send(Act act, int value) {
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Hunting((byte) act.ordinal(), value));
    }

    /** Khác với kiếm: ngồi trên ngựa vẫn bắn được. */
    static String style(LocalPlayer player) {
        return player == null || player.isSpectator() ? null : Hunt.held(player);
    }

    /** Chuột phải này dành cho người hay khối trước mặt. Đất, cỏ, tường thì không: bẫy đặt ngay trên đó và cung vẫn phải kéo được. */
    private static boolean busy(LocalPlayer player, HitResult look) {
        if (look instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            var block = player.level().getBlockState(hit.getBlockPos()).getBlock();
            return !Fence.foe(player) && (Pen.usable(player, hit) || block instanceof net.minecraft.world.level.block.AnvilBlock || block instanceof net.minecraft.world.level.block.BedBlock);
        }
        return Fence.busy(player, look, true);
    }

    private static boolean trapping(LocalPlayer player, String style) {
        return style.equals(Hunt.TRAP) && player.isShiftKeyDown();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        String style = style(player);
        if (style == null || mc.screen != null || !style.equals(last)) {
            if (drawing && player != null) {
                send(Act.CANCEL, 0);
                Draws.stop(player);
            }
            drawing = false;
            last = style == null ? "" : style;
            leftDown = mc.options.keyAttack.isDown();
            rightDown = mc.options.keyUse.isDown();
            return;
        }
        boolean left = mc.options.keyAttack.isDown() || leftTap, right = mc.options.keyUse.isDown() || rightTap;
        leftTap = rightTap = false;
        if (right && !rightDown && !busy(player, mc.hitResult) && !Stage.prompting()) {
            send(Act.DRAW, 0);
            if (!trapping(player, style)) {
                drawing = true;
                began = player.tickCount;
                Draws.begin(player, ClientState.quiver.haste());
            }
        }
        if (!right && drawing) {
            drawing = false;
            send(Act.LOOSE, player.tickCount - began);
            Draws.stop(player);
        }
        if (left && !leftDown && !Fence.busy(player, mc.hitResult, false)) {
            send(Act.LEFT, 0);
            if (drawing && (style.equals(Hunt.BOW) || style.equals(Hunt.SHORT))) { // hạ cung, không bắn
                drawing = false;
                send(Act.CANCEL, 0);
                Draws.stop(player);
            }
        }
        if (drawing && style.equals(Hunt.SHORT) && !player.onGround() && !player.isInWater() && !player.isPassenger() && Hunt.usable(ClientState.DATA, style).contains("nhay_ban")) {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x, Math.max(v.y, -0.09), v.z);
        }
        leftDown = left;
        rightDown = right;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (style(player) == null || event.isCanceled()) {
            return;
        }
        if (event.isAttack()) {
            if (Fence.busy(player, mc.hitResult, false)) {
                return;
            }
            boolean block = mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK;
            if (!block || Fence.foe(player)) {
                event.setCanceled(true);
            }
            event.setSwingHand(false);
            leftTap = true;
        } else if (event.isUseItem() && (drawing || !busy(player, mc.hitResult))) {
            event.setCanceled(true);
            event.setSwingHand(false);
            rightTap = !drawing;
        }
    }

    /** Lăn chuột lúc đang kéo thì đổi đầu tên, lúc ngồi với đồ bẫy thì đổi loại bẫy; còn lại vẫn là đổi ô đồ. */
    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        String style = style(player);
        if (style == null || mc.screen != null || event.getScrollDelta() == 0) {
            return;
        }
        int way = event.getScrollDelta() > 0 ? -1 : 1, now = ClientState.quiver.pick();
        if (trapping(player, style)) {
            pick(Math.floorMod(now + way, Snare.Kind.values().length));
        } else if (drawing && Hunt.strung(style)) {
            int next = now;
            for (int i = 0; i < Tip.values().length; i++) {
                next = Math.floorMod(next + way, Tip.values().length);
                if (usable(player, Tip.at(next))) {
                    break;
                }
            }
            pick(next);
        } else {
            return;
        }
        event.setCanceled(true);
    }

    private static boolean usable(LocalPlayer player, Tip tip) {
        return Hunt.stock(player, tip) > 0 || ClientState.DATA.flags.contains(io.github.ducklearnit.vaeloria.combat.Blade.YARD);
    }

    private static void pick(int to) {
        VaeloriaNetwork.Quiver q = ClientState.quiver;
        ClientState.quiver = new VaeloriaNetwork.Quiver(to, q.stock(), q.knives(), q.notch(), q.wound(), q.twin(), q.traps(), q.haste(), q.calm(), q.shots(), q.wind());
        pickedAt = System.currentTimeMillis();
        send(Act.TIP, to);
    }

    /** Kéo trường cung thì đi chậm, nạp nỏ chậm vừa, đoản cung chạy thoải mái. */
    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        String style = style(player);
        if (event.getEntity() != player || style == null || !drawing || player.isPassenger()) {
            return;
        }
        float slow = switch (style) {
            case Hunt.BOW -> 0.5f;
            case Hunt.TRAP -> 0.65f;
            case Hunt.CROSS -> 0.7f;
            default -> 1;
        };
        if (slow < 1) {
            event.getInput().leftImpulse *= slow;
            event.getInput().forwardImpulse *= slow;
            player.setSprinting(false);
        }
    }

    // ---- vẽ quanh tâm ngắm

    static void render(GuiGraphics g, Font font, LocalPlayer player, int width, int height, float partial) {
        Footprints.render(g, font, player, width, height);
        String style = style(player);
        if (style == null || Minecraft.getInstance().options.getCameraType().isMirrored()) { // quay mặt lại nhìn mình thì không ngắm
            return;
        }
        float cx = width / 2f, cy = height / 2f;
        VaeloriaNetwork.Quiver q = ClientState.quiver;
        switch (style) {
            case Hunt.BOW, Hunt.SHORT, Hunt.TRAP -> {
                if (drawing) {
                    ring(g, player, style, cx, cy, partial, q);
                }
            }
            case Hunt.CROSS -> crank(g, style, cx, cy, partial, q);
            default -> {
                for (int i = 0; i < Hunt.KNIVES; i++) { // sáu chấm: còn trong tay hay đang ở ngoài
                    float a = (i - 2.5f) * 7;
                    boolean in = i < q.knives();
                    Ui.stroke(g, new double[] {0, -0.9, 0.35, 0.2, 0, 0.9, -0.35, 0.2, 0, -0.9}, cx + a, cy + 17, 4, 1, in ? 0xF0D8F4F8 : 0x60909CA4);
                }
                if (drawing && player.tickCount - began > Hunt.FAN) {
                    for (int i = -1; i < 2; i++) {
                        Ui.stroke(g, new double[] {0, -0.4, 0, -1}, cx + i * 9, cy, 9, 1.3f, 0xD0A8E8F4);
                    }
                }
            }
        }
        if (q.calm() > 0 && q.shots() > 0) { // Một Hơi: còn mấy mũi
            for (int i = 0; i < q.shots(); i++) {
                g.fill((int) cx - 8 + i * 6, (int) cy + 22, (int) cx - 4 + i * 6, (int) cy + 24, 0xFFA0E8FF);
            }
        }
        weak(g, player, style, width, height, partial, q);
        boolean wheel = drawing && Hunt.strung(style) && player.tickCount - began < 16 || style.equals(Hunt.TRAP) && player.isShiftKeyDown() || System.currentTimeMillis() - pickedAt < 900;
        if (wheel) {
            wheel(g, font, player, style, cx, cy, q);
        }
        label(g, font, cx, cy);
    }

    private static void ring(GuiGraphics g, LocalPlayer player, String style, float cx, float cy, float partial, VaeloriaNetwork.Quiver q) {
        Breath breath = Breath.of(style).faster(q.haste());
        int steady = Hunt.steady(player, style);
        float held = player.tickCount - began + partial, wide = q.calm() > 0 && q.shots() > 0 ? 0 : breath.ring(held, steady), r = 4.5f + 24 * wide;
        boolean full = held >= breath.draw(), perfect = q.calm() > 0 && q.shots() > 0 || breath.perfect(held, steady);
        int color = perfect ? 0xFFFFD860 : full ? 0xE0F4F0E4 : 0x90D8D4C8;
        Ui.circle(g, cx, cy, r, perfect ? 1.8f : 1.1f, color, 36, 0);
        if (full) { // bốn vạch nhỏ bám theo vòng cho dễ thấy nó đang co hay nở
            for (int i = 0; i < 4; i++) {
                double a = Math.PI / 4 + i * Math.PI / 2, c = Math.cos(a), s = Math.sin(a);
                Ui.stroke(g, new double[] {c, s, c * (r + 4) / r, s * (r + 4) / r}, cx, cy, r, 1.1f, color);
            }
        } else {
            Ui.arc(g, cx, cy, 4.5f, 1.2f, 0xC0FFE9B8, breath.pull(held));
        }
    }

    private static void crank(GuiGraphics g, String style, float cx, float cy, float partial, VaeloriaNetwork.Quiver q) {
        float wound = drawing ? Draws.wound(partial) * Hunt.NOTCHES[2] : q.wound();
        int x = (int) cx - 21, y = (int) cy + 15;
        float scale = 42f / Hunt.NOTCHES[2];
        g.fill(x, y, x + 42, y + 3, 0x80101218);
        g.fill(x, y, x + Math.round(wound * scale), y + 3, q.notch() >= 3 ? 0xFFFFB040 : 0xE0E8DCC0);
        boolean rhythm = Hunt.usable(ClientState.DATA, style).contains("nap_nhip");
        for (int i = 0; i < 3; i++) {
            int at = x + Math.round(Hunt.NOTCHES[i] * scale);
            if (rhythm && drawing && i < 2) { // khoảng bấm đúng nhịp
                g.fill(at - 3, y - 2, at + 3, y + 5, Math.abs(wound - Hunt.NOTCHES[i]) <= 3 ? 0xC0FFD860 : 0x50FFD860);
            }
            g.fill(at - 1, y - 1, at, y + 4, i < q.notch() ? 0xFFFFE0A0 : 0xA0B8B4A8);
        }
        if (q.twin()) {
            g.fill(x + 44, y, x + 47, y + 3, 0xFFFFB040);
            g.fill(x + 48, y, x + 51, y + 3, 0xFFFFB040);
        }
    }

    /** Đang Nín Một Hơi: chỗ yếu của quái phía trước sáng lên. */
    private static void weak(GuiGraphics g, LocalPlayer player, String style, int width, int height, float partial, VaeloriaNetwork.Quiver q) {
        if (q.calm() <= 0 || q.shots() <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        float scale = (float) (height / 2f / Math.tan(Math.toRadians(mc.options.fov().get()) / 2));
        for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(32), RpgMob::isAlive)) {
            Vec3 head = mob.spots().middle(mob.getPosition(partial), Mth.lerp(partial, mob.yBodyRotO, mob.yBodyRot));
            org.joml.Vector3f v = head.subtract(camera).toVector3f().rotate(new org.joml.Quaternionf(mc.gameRenderer.getMainCamera().rotation()).conjugate());
            if (v.z > 0.3f) {
                float r = Mth.clamp(scale * 0.24f / v.z, 3, 26);
                Ui.circle(g, width / 2f - v.x / v.z * scale, height / 2f - v.y / v.z * scale, r, 1.4f, 0xE0FFD860, 20, 0);
            }
        }
    }

    private static void wheel(GuiGraphics g, Font font, LocalPlayer player, String style, float cx, float cy, VaeloriaNetwork.Quiver q) {
        int y = (int) cy + 34;
        if (style.equals(Hunt.TRAP)) {
            if (!player.isShiftKeyDown()) {
                return;
            }
            Snare.Kind[] kinds = Snare.Kind.values();
            for (int i = 0; i < kinds.length; i++) {
                boolean known = i == 0 || Hunt.usable(ClientState.DATA, style).contains(kinds[i].art);
                int w = font.width(kinds[i].title), x = (int) cx - 110 + i * 56;
                g.fill(x - 2, y - 2, x + 54, y + 10, i == q.pick() ? 0x90806030 : 0x60101218);
                g.pose().pushPose();
                g.pose().translate(x + 26, y, 0);
                g.pose().scale(0.8f, 0.8f, 1);
                g.drawString(font, kinds[i].title, -w / 2, 1, i == q.pick() ? Ui.GOLD : known ? Ui.INK : 0xFF7E7868);
                g.pose().popPose();
            }
            Ui.centered(g, font, q.traps() + "/" + Hunt.TRAPS, (int) cx, y + 13, Ui.MUTED);
            return;
        }
        int count = 0;
        for (Tip tip : Tip.values()) {
            count += usable(player, tip) ? 1 : 0;
        }
        if (count < 2 && System.currentTimeMillis() - pickedAt > 900) {
            return;
        }
        int x = (int) cx - count * 9;
        Tip chosen = Tip.at(q.pick());
        for (Tip tip : Tip.values()) {
            if (!usable(player, tip)) {
                continue;
            }
            boolean on = tip == chosen;
            g.fill(x, y, x + 16, y + 16, on ? 0xA0806030 : 0x70101218);
            if (on) {
                g.fill(x, y + 15, x + 16, y + 16, Ui.GOLD);
            }
            if (tip == Tip.STEEL) {
                Ui.stroke(g, new double[] {-0.5, 0.9, 0.3, -0.5}, x + 8, y + 8, 6, 1.2f, 0xFFC89C68);
                Ui.stroke(g, new double[] {0.05, -0.5, 0.6, -1, 0.65, -0.15, 0.05, -0.5}, x + 8, y + 8, 6, 1.5f, 0xFFE4EAF0);
            } else {
                g.renderItem(new ItemStack(Hunt.item(tip)), x, y);
            }
            x += 18;
        }
        int stock = Hunt.stock(player, chosen);
        Ui.centered(g, font, chosen.title + (chosen == Tip.STEEL ? "" : " x" + stock), (int) cx, y + 19, chosen.color | 0xFF000000);
    }

    /** Tên chiêu vừa ra. */
    private static void label(GuiGraphics g, Font font, float cx, float cy) {
        float shownFor = (System.currentTimeMillis() - ClientState.artAt) / 1000f;
        Art art = Art.ALL.get(ClientState.lastArt);
        if (art == null || shownFor >= 1.3f) {
            return;
        }
        int alpha = (int) (255 * Math.min(1, Math.min(shownFor / 0.08f, (1.3f - shownFor) / 0.4f)));
        if (alpha > 8) {
            g.pose().pushPose();
            float grow = 1.25f - 0.1f * Math.min(1, shownFor / 0.15f);
            g.pose().translate(cx, cy - 46, 0);
            g.pose().scale(grow, grow, 1);
            g.drawString(font, art.name(), -font.width(art.name()) / 2, 0, 0xFFE9B8 | alpha << 24);
            g.pose().popPose();
        }
    }
}
