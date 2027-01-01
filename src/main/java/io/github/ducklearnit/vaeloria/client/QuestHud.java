package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Phần chỉ dẫn trên màn hình lúc chơi: la bàn, bản đồ nhỏ, việc đang theo, dấu ở đích, nhãn phím thao tác và thông báo. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class QuestHud {
    private static final Matrix4f VIEW = new Matrix4f();
    private static Vec3 camera = Vec3.ZERO;
    private static float calm = 1;
    private static float label;
    private static Use.Act shown;
    private static boolean foes;
    private static int checked = -1;

    private QuestHud() {}

    @Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void onReload(net.minecraftforge.client.event.RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> MapArt.reset());
        }
    }

    /** Giữ lại góc nhìn của khung hình này để đặt dấu đúng chỗ trên màn hình. */
    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            VIEW.set(event.getProjectionMatrix()).mul(event.getPoseStack().last().pose());
            camera = event.getCamera().getPosition();
        }
    }

    /** Có quái đang nhắm vào mình ở gần: các bảng thu lại, không hiện vệt dẫn đường. */
    static boolean fighting() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player.tickCount / 5 != checked) {
            checked = player.tickCount / 5;
            foes = !player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(11), m -> m.isAlive() && (m.isAggressive() || m.move() != null)).isEmpty();
        }
        return foes;
    }

    static void render(GuiGraphics g, Minecraft mc, LocalPlayer player, RpgData data, int width, int height, float partial) {
        if (Curtain.down) {
            return;
        }
        float k = Sheet.scale();
        int w = (int) (width / k), h = (int) (height / k);
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        calm = Mth.clamp(calm + (fighting() ? -0.06f : 0.03f), 0, 1);
        if (GuideConfig.marks() && !player.isSpectator()) {
            marks(g, mc.font, player, data, w, h);
        }
        compass(g, mc.font, player, data, w, partial);
        int y = 10;
        if (!mc.options.renderDebug) {
            if (GuideConfig.minimap()) {
                y = MapArt.mini(g, mc, player, data, w, k, partial);
            }
            if (GuideConfig.board()) {
                board(g, mc.font, data, w, y + 4);
            }
        }
        if (mc.screen == null) {
            hint(g, mc.font, w, h);
        }
        g.pose().popPose();
        Ui.gather(g, () -> {
            g.pose().pushPose();
            g.pose().scale(k, k, 1);
            notices(g, mc.font);
            g.pose().popPose();
        });
    }

    // ---- la bàn

    private static void compass(GuiGraphics g, Font font, LocalPlayer player, RpgData data, int w, float partial) {
        int cx = w / 2, half = 96;
        float yaw = Mth.wrapDegrees(player.getViewYRot(partial));
        g.fillGradient(cx - half, 4, cx + half, 16, 0x90101218, 0x40101218);
        g.fill(cx - half, 16, cx + half, 17, 0x808C6A3A);
        String[] names = {"N", "TN", "T", "TB", "B", "ĐB", "Đ", "ĐN"};
        for (int i = 0; i < 24; i++) {
            float off = Mth.wrapDegrees(i * 15 - yaw);
            if (Math.abs(off) < 86) {
                int fade = Math.max(24, (int) (255 * (1 - Math.abs(off) / 90))) << 24, x = cx + Math.round(off / 90 * half);
                if (i % 3 != 0) {
                    g.fill(x, 13, x + 1, 16, 0x8E8672 | fade);
                } else {
                    String name = names[i / 3];
                    g.drawString(font, name, x - font.width(name) / 2, 6, (i % 6 == 0 ? Ui.INK : 0x8E8672) & 0xFFFFFF | fade, false);
                }
            }
        }
        g.fill(cx, 13, cx + 1, 17, Ui.GOLD);
        for (Pins.Pin pin : Pins.all()) {
            point(g, player, pin.at(), cx, half, yaw, Icon.PIN, 9, 0.8f);
        }
        Goals.Goal goal = Guide.goal();
        Quests.Quest quest = Quests.ALL.get(data.tracked);
        if (goal != null && quest != null) {
            float x = across(player, goal.at(), cx, half, yaw);
            Icon.quest(g, goal.kind(), quest.main(), x, 19, 13, 1);
        }
        if (Guide.detour() != null) {
            point(g, player, Guide.detour().at(), cx, half, yaw, Icon.PIN, 13, 1);
        }
    }

    private static float across(LocalPlayer player, Vec3 at, int cx, int half, float yaw) {
        float angle = (float) Math.toDegrees(Math.atan2(at.z - player.getZ(), at.x - player.getX())) - 90;
        return cx + Mth.clamp(Mth.wrapDegrees(angle - yaw), -86, 86) / 90 * half;
    }

    private static void point(GuiGraphics g, LocalPlayer player, Vec3 at, int cx, int half, float yaw, Icon icon, float size, float alpha) {
        icon.draw(g, across(player, at, cx, half, yaw), 19, size, alpha, 0);
    }

    // ---- dấu trong thế giới

    /** Chỗ của một điểm trong thế giới trên màn hình, hoặc null nếu ở sau lưng. */
    private static float[] project(Vec3 at, int w, int h) {
        Vector4f v = new Vector4f((float) (at.x - camera.x), (float) (at.y - camera.y), (float) (at.z - camera.z), 1).mul(VIEW);
        return v.w < 0.05f ? null : new float[] {(v.x / v.w * 0.5f + 0.5f) * w, (0.5f - v.y / v.w * 0.5f) * h};
    }

    private static void marks(GuiGraphics g, Font font, LocalPlayer player, RpgData data, int w, int h) {
        float soft = 0.35f + 0.65f * calm;
        for (RpgMob mob : Guide.foes()) {
            if (mob.isAlive() && !mob.boss()) {
                float[] p = project(mob.getPosition(Minecraft.getInstance().getFrameTime()).add(0, mob.getBbHeight() + 0.7, 0), w, h);
                if (p != null && mob.distanceToSqr(player) > 9) {
                    g.pose().pushPose();
                    g.pose().translate(p[0], p[1], 0);
                    g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45));
                    g.fill(-3, -3, 3, 3, 0xC0200808);
                    g.fill(-2, -2, 2, 2, 0xFFE85A48);
                    g.pose().popPose();
                }
            }
        }
        Goals.Goal goal = Guide.goal();
        Quests.Quest quest = Quests.ALL.get(data.tracked);
        if (goal != null && quest != null) {
            List<Vec3> parts = Goals.parts(data, data.tracked);
            Vec3 at = goal.who() != null ? goal.who().getPosition(Minecraft.getInstance().getFrameTime()) : goal.at();
            boolean here = goal.kind() == Goals.Kind.FIGHT && !Guide.foes().isEmpty() && at.distanceTo(player.position()) < 26;
            if (!parts.isEmpty() && at.distanceTo(player.position()) < 40) {
                for (Vec3 part : parts) {
                    mark(g, font, player, part.add(0, 1.5, 0), Goals.Kind.USE, quest.main(), 12, soft, w, h);
                }
            } else if (!here) {
                mark(g, font, player, at.add(0, goal.tall(), 0), goal.kind(), quest.main(), 16, soft, w, h);
            }
        }
        Guide.Detour detour = Guide.detour();
        if (detour != null) {
            float[] p = project(detour.at().add(0, 2.4, 0), w, h);
            if (p != null) {
                Icon.PIN.draw(g, p[0], p[1], 16, soft, 0);
                tiny(g, font, Goals.far(detour.at()), p[0], p[1] + 10, 0xFFBFE4F8, soft);
            }
        }
    }

    private static void mark(GuiGraphics g, Font font, LocalPlayer player, Vec3 at, Goals.Kind kind, boolean main, float size, float soft, int w, int h) {
        float[] p = project(at, w, h);
        if (p == null || p[0] < -20 || p[0] > w + 20) {
            return;
        }
        double far = at.distanceTo(player.getEyePosition());
        // Đứng sát rồi thì dấu mờ đi, không che mặt người đang nói.
        float alpha = soft * (float) Mth.clamp((far - 1.6) / 2, 0.25, 1);
        float x = p[0], y = Mth.clamp(p[1], 34, h - 70);
        Icon.quest(g, kind, main, x, y, size, alpha);
        if (far > 7) {
            tiny(g, font, Goals.far(at), x, y + size / 2 + 2, main ? 0xFFFFE3A0 : 0xFFB4ECE8, alpha);
        }
    }

    private static void tiny(GuiGraphics g, Font font, String text, float x, float y, int color, float alpha) {
        int a = Math.max(8, (int) (255 * alpha));
        g.pose().pushPose();
        g.pose().translate(x - font.width(text) / 2f, y, 0);
        g.drawString(font, text, 0, 0, color & 0xFFFFFF | a << 24);
        g.pose().popPose();
    }

    // ---- việc đang theo

    /**
     * Việc đang ghim: một dòng nhỏ không khung ngay dưới bản đồ nhỏ. Khi sang bước mới thì hiện to, đủ chữ trong vài giây rồi
     * thu lại. Lúc đánh nhau thì mờ đi.
     */
    private static void board(GuiGraphics g, Font font, RpgData data, int w, int y) {
        Quests.Quest quest = Quests.ALL.get(data.tracked);
        Quests.Stage stage = Quests.stage(data, data.tracked);
        Guide.Detour detour = Guide.detour();
        if (stage == null && detour == null) {
            pinned = null;
            return;
        }
        long now = System.currentTimeMillis();
        String step = detour != null ? "" : data.tracked + ":" + data.quests.get(data.tracked);
        if (!step.equals(pinned)) {
            fresh = step.isEmpty() ? 0 : now;
            pinned = step;
        }
        boolean wide = now - fresh < 5500 && calm > 0.5f;
        grown = Mth.clamp(grown + (wide ? 0.1f : -0.08f), 0, 1);
        Vec3 to = Guide.target();
        String far = to == null || Goals.metres(to) < 5 ? "" : Goals.far(to);
        if (detour == null && Guide.goal() != null && Guide.goal().who() instanceof io.github.ducklearnit.vaeloria.npc.NpcEntity npc && npc.inBed()) {
            far = "đang ngủ"; // gọi cũng không dậy, sáng mới nói chuyện được
        }
        float seen = 0.5f + 0.5f * calm;
        if (grown < 1) {
            String count = stage != null && detour == null && stage.amount() > 1 ? " " + Math.min(stage.amount(), count(data, stage)) + "/" + stage.amount() : "";
            float small = Sheet.step(-1);
            int right = (int) ((w - 7) / small), room = (int) (Math.min(224, w * 0.42f) / small), a = (int) (255 * seen * (1 - grown)) << 24;
            String text = brief(font, detour != null ? detour.name() : stage.text(), room - font.width(count) - (far.isEmpty() ? 0 : font.width(far) + 6)) + count;
            if ((a >>> 24) > 8) {
                g.pose().pushPose();
                g.pose().translate(0, y, 0);
                g.pose().scale(small, small, 1);
                int x = right;
                if (!far.isEmpty()) {
                    x -= font.width(far);
                    g.drawString(font, far, x, 2, 0xB8B2A0 | (int) ((a >>> 24) * 0.7f) << 24);
                    x -= 6;
                }
                x -= font.width(text);
                g.drawString(font, text, x, 2, 0xFFF3DC | a);
                sign(g, quest, detour, x - 9, 6, 13, seen * (1 - grown));
                g.pose().popPose();
            }
        }
        if (grown > 0.03f && stage != null && detour == null) {
            int a = Math.max(8, (int) (255 * grown)) << 24, room = Math.min(180, w / 3), color = quest.main() ? Ui.GOLD : Ui.TEAL;
            int shift = Math.round((1 - grown) * 14), line = y + 2;
            String name = font.plainSubstrByWidth(quest.name(), room);
            g.drawString(font, name, w - 7 - font.width(name) + shift, line, color & 0xFFFFFF | a);
            sign(g, quest, null, w - 17 - font.width(name) + shift, line + 4, 15, grown);
            for (FormattedCharSequence part : font.split(Component.literal(stage.text()), room)) {
                line += 11;
                g.drawString(font, part, w - 7 - font.width(part) + shift, line, 0xFFF3DC | a);
            }
            if (to != null && GuideConfig.trail() == GuideConfig.ASKED && Goals.metres(to) > 14 && grown >= 1) {
                String ask = "chỉ đường";
                int x = w - 7 - font.width(ask);
                g.drawString(font, ask, x, line + 15, Ui.MUTED);
                key(g, font, Use.key(), x - 5 - keyWide(font, Use.key()), line + 13);
            }
        }
    }

    private static String pinned;
    private static long fresh;
    private static float grown;

    private static void sign(GuiGraphics g, Quests.Quest quest, Guide.Detour detour, float x, float y, float size, float alpha) {
        if (detour != null) {
            Icon.PIN.draw(g, x, y, size, alpha, 0);
        } else {
            Goals.Goal goal = Guide.goal();
            Icon.quest(g, goal == null ? Goals.Kind.GO : goal.kind(), quest.main(), x, y, size, alpha);
        }
    }

    /** Rút câu cho vừa một dòng: bỏ vế sau dấu chấm hay dấu phẩy trước, vẫn dài thì cắt ở chữ cuối cùng còn đủ chỗ. */
    private static String brief(Font font, String text, int room) {
        if (font.width(text) <= room) {
            return text;
        }
        for (String mark : new String[] {". ", ", ", " rồi "}) {
            int at = text.indexOf(mark);
            int wide = at < 0 ? 0 : font.width(text.substring(0, at));
            if (wide > room * 0.7f && wide <= room) {
                return text.substring(0, at);
            }
        }
        String cut = font.plainSubstrByWidth(text, room - font.width("..."));
        int space = cut.lastIndexOf(' ');
        return (space > 0 ? cut.substring(0, space) : cut) + "...";
    }

    /** Số đã làm của bước này. */
    static int count(RpgData data, Quests.Stage stage) {
        if (stage.type().equals("collect")) {
            LocalPlayer player = Minecraft.getInstance().player;
            return player == null ? 0 : player.getInventory().countItem(Quests.parse(stage.target()).getItem());
        }
        for (var entry : data.counts.entrySet()) {
            if (Quests.stage(data, entry.getKey()) == stage) {
                return entry.getValue();
            }
        }
        return 0;
    }

    // ---- phím thao tác

    static int keyWide(Font font, String key) {
        return Math.max(12, font.width(key) + 7);
    }

    static void key(GuiGraphics g, Font font, String key, int x, int y) {
        int wide = keyWide(font, key);
        g.fill(x, y, x + wide, y + 13, 0xFF17130C);
        g.fill(x + 1, y + 1, x + wide - 1, y + 10, 0xFFF0E4C8);
        g.fill(x + 1, y + 10, x + wide - 1, y + 12, 0xFFB59B68);
        g.drawString(font, key, x + (wide - font.width(key) + 1) / 2, y + 2, 0xFF2A1C0E, false);
    }

    private static void hint(GuiGraphics g, Font font, int w, int h) {
        Use.Act act = Use.act();
        label = Mth.clamp(label + (act != null ? 0.2f : -0.2f), 0, 1);
        if (act != null) {
            shown = act;
        }
        if (label <= 0.05f || shown == null) {
            return;
        }
        String key = Use.key(), verb = shown.verb(), name = shown.name();
        int wide = keyWide(font, key), a = (int) (255 * label) << 24, x = w / 2 + 12, y = h / 2 + 12;
        List<FormattedCharSequence> lines = font.split(Component.literal(verb), Math.min(190, w / 2 - 60));
        int text = lines.stream().mapToInt(font::width).max().orElse(0) + (name.isEmpty() ? 0 : font.width(" " + name));
        g.fillGradient(x - 3, y - 3, x + wide + text + 10, y + 6 + lines.size() * 10, (int) (200 * label) << 24 | 0x14161D, (int) (160 * label) << 24 | 0x101218);
        key(g, font, key, x, y);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), x + wide + 5, y + 2 + i * 10, Ui.INK & 0xFFFFFF | a);
        }
        if (!name.isEmpty()) {
            g.drawString(font, " " + name, x + wide + 5 + font.width(verb), y + 2, Ui.GOLD & 0xFFFFFF | a);
        }
    }

    // ---- thông báo

    private static void notices(GuiGraphics g, Font font) {
        long now = System.currentTimeMillis();
        ClientState.NOTICES.removeIf(notice -> now - notice.at() > 5200);
        int y = 60;
        for (ClientState.Notice notice : ClientState.NOTICES) {
            float age = (now - notice.at()) / 1000f;
            float slide = age < 0.3f ? 1 - age / 0.3f : age > 4.8f ? (age - 4.8f) / 0.4f : 0;
            List<FormattedCharSequence> lines = font.split(notice.detail(), 180);
            int wide = Math.max(font.width(notice.title()), lines.stream().mapToInt(font::width).max().orElse(0)) + 20, x = -Math.round(slide * (wide + 10)) + 6;
            int tall = 18 + lines.size() * 10;
            Ui.panel(g, x, y, wide, tall);
            g.drawString(font, notice.title(), x + 10, y + 5, Ui.GOLD);
            for (int i = 0; i < lines.size(); i++) {
                g.drawString(font, lines.get(i), x + 10, y + 16 + i * 10, Ui.INK);
            }
            y += tall + 4;
        }
    }

    /** Chỗ người giao việc đang đứng, cho dấu chấm than trên bản đồ. */
    static Vec3 giver(RpgData data, Quests.Quest quest) {
        return quest.giver() == null || !NpcData.NPCS.containsKey(quest.giver()) ? null : Goals.home(data, quest.giver());
    }
}
