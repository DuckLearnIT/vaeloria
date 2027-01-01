package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.fx.Stands;
import io.github.ducklearnit.vaeloria.combat.Bulwark;
import io.github.ducklearnit.vaeloria.combat.Bulwark.Act;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Tay của Tiên Phong: chuột phải giữ để thủ, phím đi chọn thế chân, chuột trái đánh, xả lực hay giữ để gồng; và vòng lực quanh tâm màn hình. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Brace {
    private static boolean leftDown;
    private static boolean rightDown;
    private static boolean leftTap, rightTap;
    private static boolean guarding;
    private static boolean pressing;
    private static int pressedAt;
    private static int lean;
    private static String last = "";
    private static float shown;

    private Brace() {}

    private static void send(Act act, int value) {
        VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Standing((byte) act.ordinal(), value));
    }

    static String style(LocalPlayer player) {
        return player == null || player.isSpectator() || player.isPassenger() ? null : Bulwark.held(player);
    }

    private static boolean busy(LocalPlayer player, HitResult look) {
        return Fence.busy(player, look, true) && !(look instanceof BlockHitResult hit && !Pen.usable(player, hit));
    }

    private static int lean(Minecraft mc) {
        boolean up = mc.options.keyUp.isDown(), down = mc.options.keyDown.isDown(), left = mc.options.keyLeft.isDown(), right = mc.options.keyRight.isDown();
        return up && !down ? Bulwark.AHEAD : down && !up ? Bulwark.BACK : left && !right ? Bulwark.LEFT : right && !left ? Bulwark.RIGHT : Bulwark.STILL;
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
            if (player != null) {
                if (guarding) {
                    send(Act.DROP, 0);
                    Stands.guard(player, false);
                }
                if (pressing) {
                    send(Act.RELEASE, 0);
                    Stands.charge(player, false);
                }
            }
            guarding = pressing = false;
            last = style == null ? "" : style;
            leftDown = mc.options.keyAttack.isDown();
            rightDown = mc.options.keyUse.isDown();
            return;
        }
        boolean left = mc.options.keyAttack.isDown() || leftTap, right = mc.options.keyUse.isDown() || rightTap;
        leftTap = rightTap = false;
        int now = lean(mc);
        if (now != lean) {
            lean = now;
            send(Act.LEAN, now);
        }
        Stands.of(player).lean = now;
        if (right && !rightDown && !busy(player, mc.hitResult) && !Stage.prompting()) {
            send(Act.GUARD, 0);
            if (Stands.spinning(player, 0) < 0) { // đang quay xích thì chuột phải là đổi chiều
                guarding = true;
                Stands.guard(player, true);
            }
        }
        if (!right && guarding) {
            guarding = false;
            send(Act.DROP, 0);
            Stands.guard(player, false);
        }
        if (left && !leftDown && !Fence.busy(player, mc.hitResult, false)) {
            send(Act.PRESS, 0);
            pressing = true;
            pressedAt = player.tickCount;
            Stands.charge(player, !guarding);
        }
        if (!left && pressing) {
            pressing = false;
            send(Act.RELEASE, player.tickCount - pressedAt);
            Stands.charge(player, false);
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
            leftTap = !pressing;
        } else if (event.isUseItem() && (guarding || !busy(player, mc.hitResult))) {
            event.setCanceled(true);
            event.setSwingHand(false);
            rightTap = !guarding;
        }
    }

    /** Đang thủ thì bước chậm, khiên tháp chậm nhất; quay xích thì chậm vừa. */
    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        String style = style(player);
        if (event.getEntity() != player || style == null) {
            return;
        }
        if (Stands.of(player).rooted) {
            event.getInput().leftImpulse = event.getInput().forwardImpulse = 0;
            event.getInput().jumping = false;
            return;
        }
        float slow = Stands.spinning(player, 0) >= 0 ? 0.75f : !guarding ? 1 : switch (style) {
            case Bulwark.TOWER -> 0.34f;
            case Bulwark.FIST -> 0.7f;
            default -> 0.48f;
        };
        if (slow < 1) {
            event.getInput().leftImpulse *= slow;
            event.getInput().forwardImpulse *= slow;
            if (guarding) {
                player.setSprinting(false);
            }
        }
    }

    // ---- vẽ quanh tâm ngắm

    private static int heat(float load) {
        return load >= 4.5f ? 0xFFFF7028 : load >= 3 ? 0xFFFFA040 : load >= 1 ? 0xFFFFD890 : 0xD0E0DCD0;
    }

    static void render(GuiGraphics g, Font font, LocalPlayer player, int width, int height, float partial) {
        String style = style(player);
        if (style == null || Minecraft.getInstance().options.getCameraType().isMirrored()) {
            return;
        }
        float cx = width / 2f, cy = height / 2f, load = Stands.of(player).load;
        shown += (load - shown) * 0.2f;
        for (int i = 0; i < 5; i++) { // năm nấc lực thành một cung dưới tâm ngắm
            double a0 = Math.PI * (0.84 - i * 0.14) , a1 = a0 - Math.PI * 0.115, r = 15;
            float fill = Mth.clamp(shown - i, 0, 1);
            arc(g, cx, cy, r, a0, a1, 2, 0x70181410);
            if (fill > 0.02f) {
                arc(g, cx, cy, r, a0, a0 + (a1 - a0) * fill, 2, heat(shown));
            }
        }
        if (guarding) { // thế chân: một vạch ở phía đang tì vào
            int color = 0xF0FFE9B8;
            double[] mark = switch (lean) {
                case Bulwark.AHEAD -> new double[] {-0.6, -1, 0, -1.5, 0.6, -1};
                case Bulwark.BACK -> new double[] {-0.6, -1.5, 0, -1, 0.6, -1.5};
                case Bulwark.LEFT -> new double[] {-1, -0.6, -1.5, 0, -1, 0.6};
                case Bulwark.RIGHT -> new double[] {1, -0.6, 1.5, 0, 1, 0.6};
                default -> new double[] {-0.7, -1.2, 0.7, -1.2};
            };
            Ui.stroke(g, mark, cx, cy, 8, 1.6f, color);
        }
        float spin = Stands.spinning(player, partial), held = pressing ? player.tickCount - pressedAt + partial : 0;
        float full = spin >= 0 ? Math.min(1, spin / 46) : style.equals(Bulwark.FIST) || style.equals(Bulwark.FLAIL) || guarding || held < 4 ? 0 : Math.min(1, held / 14);
        if (full > 0) {
            Ui.arc(g, cx, cy, 8, 1.3f, full >= 1 ? 0xFFFFD860 : 0xC0FFE9B8, full);
        }
        if (!style.equals(Bulwark.FLAIL) && Stands.empty(player)) {
            Ui.centered(g, font, "Chuột trái: gọi về", (int) cx, (int) cy + 24, 0xFFE8DCC0);
        }
        Archery.label(g, font, cx, cy);
    }

    private static void arc(GuiGraphics g, float cx, float cy, double r, double from, double to, float thick, int color) {
        double[] p = new double[10];
        for (int i = 0; i < 5; i++) {
            double a = from + (to - from) * i / 4;
            p[i * 2] = Math.cos(a);
            p[i * 2 + 1] = Math.sin(a);
        }
        Ui.stroke(g, p, cx, cy, (float) r, thick, color);
    }
}
