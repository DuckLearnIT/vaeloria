package io.github.ducklearnit.vaeloria.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.item.StaffItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Tay cầm trượng ở góc nhìn thứ nhất: đầu trượng đi theo nét đang vẽ, tung phép thì lấy đà rồi đẩy tới. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class Wands {
    private static final Swings.Pose NOW = new Swings.Pose();
    private static long at;

    private Wands() {}

    private static Swings.Pose key(float hx, float hy, float hz, float dx, float dy, float dz) {
        Swings.Pose p = new Swings.Pose();
        p.hand.set(hx + 0.07f, hy + 0.2f, hz);
        p.dir.set(dx, dy, dz).normalize();
        p.edge.set(1, 0, 0);
        return p;
    }

    private static float ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static Swings.Pose want(LocalPlayer player, float partial, float[] rate) {
        float now = Swings.ticks + partial;
        Swings.Fighter f = Swings.of(player);
        float t = f == null ? 2 : (now - f.castAt) / 13;
        if (t < 0.75f) {
            rate[0] = 32;
            Swings.Pose a, b;
            switch (f.castHow) {
                case 1 -> {
                    a = key(0.44f, -0.38f, -0.8f, -0.02f, 0.9f, 0.3f);
                    b = key(0.36f, -0.78f, -1.05f, -0.04f, 0.8f, -0.6f);
                }
                case 2 -> {
                    a = key(0.78f, -0.6f, -0.8f, 0.34f, 0.9f, 0.1f);
                    b = key(0.16f, -0.62f, -1.02f, -0.5f, 0.8f, -0.4f);
                }
                case 3 -> {
                    a = key(0.5f, -0.86f, -0.9f, 0, 1, -0.1f);
                    b = key(0.44f, -0.4f, -0.98f, 0, 1, -0.16f);
                }
                default -> {
                    a = key(0.58f, -0.62f, -0.66f, 0.02f, 0.95f, 0.16f);
                    b = key(0.34f, -0.6f, -1.16f, -0.06f, 0.76f, -0.62f);
                }
            }
            return a.toward(b, ease((t - 0.14f) / 0.2f));
        }
        float[] pen = Hands.pen();
        if (pen != null) {
            rate[0] = 24;
            return key(0.48f + 0.09f * pen[0], -0.64f + 0.08f * pen[1], -0.98f, -0.04f + 0.22f * pen[0], 1, -0.24f + 0.16f * pen[1]);
        }
        rate[0] = 9;
        return key(0.52f, -0.69f + Mth.sin(now * 0.07f) * 0.006f, -0.95f, -0.03f, 1, -0.1f);
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND || !(event.getItemStack().getItem() instanceof StaffItem)) {
            return;
        }
        event.setCanceled(true);
        ItemStack stack = event.getItemStack();
        float[] rate = {9};
        Swings.Pose want = want(player, event.getPartialTick(), rate);
        long nanos = System.nanoTime();
        float passed = (nanos - at) / 1e9f;
        at = nanos;
        if (passed > 1) {
            NOW.set(want);
        } else {
            NOW.toward(want, 1 - (float) Math.exp(-passed * rate[0]));
        }
        float sink = -0.6f * event.getEquipProgress();
        PoseStack pose = event.getPoseStack();
        Swings.arm(player, pose, event.getMultiBufferSource(), event.getPackedLight(), NOW.hand, sink, false);
        pose.pushPose();
        pose.translate(0, sink, 0);
        Swings.apply(pose, NOW);
        pose.scale(0.5f, 0.5f, 0.5f);
        pose.translate(-0.5, -0.5, -0.5);
        Staffs.get().renderByItem(stack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, pose, event.getMultiBufferSource(), event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
