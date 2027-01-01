package io.github.ducklearnit.vaeloria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.combat.Training;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.core.CombatData;
import io.github.ducklearnit.vaeloria.magic.Magic;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Máu, thể lực, Vân, la bàn, nhiệm vụ đang theo, thanh boss, tên vùng và thông báo. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Hud {
    private static float shownHealth = -1;
    private static String region = "";
    private static String regionTitle = "";
    private static String regionDetail = "";
    private static long regionAt;

    private Hud() {}

    /** Ẩn máu, giáp, đói và kinh nghiệm của game gốc. */
    @SubscribeEvent
    public static void onVanilla(RenderGuiOverlayEvent.Pre event) {
        var id = event.getOverlay().id();
        if (id.equals(VanillaGuiOverlay.PLAYER_HEALTH.id()) || id.equals(VanillaGuiOverlay.ARMOR_LEVEL.id()) || id.equals(VanillaGuiOverlay.FOOD_LEVEL.id())
                || id.equals(VanillaGuiOverlay.EXPERIENCE_BAR.id()) || id.equals(VanillaGuiOverlay.MOUNT_HEALTH.id()) || id.equals(VanillaGuiOverlay.JUMP_BAR.id())) {
            event.setCanceled(true);
        }
    }

    static void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        int flash = io.github.ducklearnit.vaeloria.client.fx.Effects.flashColor();
        if (flash >>> 24 > 3) { // phép lớn nổ gần thì lóe rất nhẹ
            g.fill(0, 0, width, height, flash);
        }
        RpgData data = ClientState.DATA;
        Ui.gather(g, () -> {
            if (!player.isSpectator()) {
                vitals(g, mc.font, player, data, width, height);
                Pen.render(g, mc.font, player, width, height);
                Fence.render(g, mc.font, player, width, height, partial);
                Archery.render(g, mc.font, player, width, height, partial);
                Brace.render(g, mc.font, player, width, height, partial);
            }
            compass(g, mc.font, player, data, width, partial);
        });
        if (!mc.options.renderDebug) {
            MapArt.mini(g, mc, player, data, width, partial);
        }
        Ui.gather(g, () -> {
            if (!mc.options.renderDebug) {
                tracker(g, mc.font, data, width);
            }
            boss(g, mc, player, width);
            numbers(g, mc, width, height, partial);
            notices(g, mc.font, width);
            title(g, mc.font, player, width, height);
        });
        Stage.render(g, mc.font, width, height, partial);
    }

    private static void vitals(GuiGraphics g, Font font, LocalPlayer player, RpgData data, int width, int height) {
        int x = width / 2 - 91, y = height - 39;
        float part = player.getHealth() / player.getMaxHealth();
        shownHealth = shownHealth < 0 ? part : Math.max(part, shownHealth - 0.004f);
        Ui.bar(g, x, y, 182, 7, shownHealth, 0xFFE8D8A0, 0xFFC8A860);
        g.fillGradient(x, y, x + Math.round(182 * Mth.clamp(part, 0, 1)), y + 7, part < 0.3f ? 0xFFFF5A48 : 0xFFD8483E, part < 0.3f ? 0xFFB02018 : 0xFF8E2420);
        small(g, font, Math.round(player.getHealth()) + " / " + Math.round(player.getMaxHealth()), x + 91, y + 1, Ui.INK, true);
        boolean tired = System.currentTimeMillis() - ClientState.tiredAt < 350;
        Ui.bar(g, x, y + 10, 118, 3, ClientState.stamina / 100, tired ? 0xFFFF7A5A : 0xFFB8D86A, tired ? 0xFFC83A2A : 0xFF6E9A34);
        Ui.bar(g, x + 122, y + 10, 60, 3, ClientState.van / 100f, ClientState.van >= 50 ? 0xFFA8F4F0 : 0xFF6FB8C0, ClientState.van >= 50 ? 0xFF3AB0C0 : 0xFF2E6E80);
        g.fill(x + 152, y + 10, x + 153, y + 13, 0xFFFFFFFF);
        if (Magic.mage(data)) {
            Ui.bar(g, x, y + 14, 182, 2, ClientState.mana / Math.max(1, ClientState.maxMana), 0xFFC8B0FF, 0xFF7A5AD0);
        }
        g.fill(x - 24, y - 3, x - 4, y + 17, Ui.BRONZE);
        g.fillGradient(x - 23, y - 2, x - 5, y + 16, 0xFF2A2E38, 0xFF15171D);
        Ui.centered(g, font, String.valueOf(data.level), x - 14, y + 3, Ui.GOLD);
        float xp = data.level >= Balance.MAX_LEVEL ? 1 : data.xp / (float) Balance.xpToNext(data.level);
        g.fill(x - 23, y + 15, x - 23 + Math.round(18 * xp), y + 16, Ui.TEAL);
        small(g, font, data.copper + " đồng", x + 188, y + 3, 0xFFE09A62, false);
        skill(g, font, player, data, x - 48, y - 3);
    }

    /** Ô chiêu riêng: hình món đang cầm, tối dần theo thời gian hồi; vũ khí đổi hệ có thêm vạch màu của hệ. */
    private static void skill(GuiGraphics g, Font font, LocalPlayer player, RpgData data, int x, int y) {
        CombatData.Style style = PlayerCombat.style(player);
        if (style != null && "element".equals(style.right())) {
            g.fill(x - 4, y, x - 1, y + 20, ClientState.element.color);
            small(g, font, ClientState.element.title, x - 8 - Math.round(font.width(ClientState.element.title) * 0.7f), y + 7, ClientState.element.color, false);
        }
        if (Magic.staff(player).getItem() instanceof io.github.ducklearnit.vaeloria.item.StaffItem && Magic.canDraw(data, player.getMainHandItem())) {
            engraved(g, font, player, x, y);
            return;
        }
        CombatData.Skill skill = CombatData.SKILLS.get(Training.slot(data, style));
        if (skill == null) {
            return;
        }
        g.fill(x, y, x + 20, y + 20, CombatData.JOBS.get(style.job()).rgb());
        g.fillGradient(x + 1, y + 1, x + 19, y + 19, 0xFF2A2E38, 0xFF15171D);
        g.renderItem(player.getMainHandItem(), x + 2, y + 2);
        long left = ClientState.skillAt - System.currentTimeMillis();
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        if (left > 0) {
            int cover = Math.round(18 * Math.min(1, left / (skill.cooldown() * 50f)));
            g.fill(x + 1, y + 19 - cover, x + 19, y + 19, 0xB0101218);
            Ui.centered(g, font, String.valueOf((left + 999) / 1000), x + 10, y + 6, Ui.INK);
        }
        small(g, font, ClientSetup.SKILL.getTranslatedKeyMessage().getString(), x + 15, y + 15, left <= 0 ? Ui.GOLD : Ui.MUTED, false);
        g.pose().popPose();
    }

    /** Phép khắc sẵn trong trượng: nét của phép, tối đi khi nét khắc đang nguội. */
    private static void engraved(GuiGraphics g, Font font, LocalPlayer player, int x, int y) {
        io.github.ducklearnit.vaeloria.magic.Spell spell = io.github.ducklearnit.vaeloria.magic.Spell.ALL.get(io.github.ducklearnit.vaeloria.item.StaffItem.engraved(player.getMainHandItem()));
        if (spell == null) {
            return;
        }
        long left = io.github.ducklearnit.vaeloria.item.StaffItem.restUntil(player.getMainHandItem()) - player.level().getGameTime();
        g.fill(x, y, x + 20, y + 20, spell.element().color | 0xFF000000);
        g.fillGradient(x + 1, y + 1, x + 19, y + 19, 0xFF2A2E38, 0xFF15171D);
        Ui.stroke(g, spell.glyph().shape(), x + 10, y + 10, 6, 1.4f, spell.element().color & 0xFFFFFF | (left > 0 ? 0x60 : 0xFF) << 24);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        if (left > 0) {
            Ui.centered(g, font, String.valueOf((left + 19) / 20), x + 10, y + 6, Ui.INK);
        }
        small(g, font, ClientSetup.SKILL.getTranslatedKeyMessage().getString(), x + 15, y + 15, left <= 0 ? Ui.GOLD : Ui.MUTED, false);
        g.pose().popPose();
    }

    private static void small(GuiGraphics g, Font font, String text, int x, int y, int color, boolean center) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.7f, 0.7f, 1);
        g.drawString(font, text, center ? -font.width(text) / 2 : 0, 0, color);
        g.pose().popPose();
    }

    private static void compass(GuiGraphics g, Font font, LocalPlayer player, RpgData data, int width, float partial) {
        int cx = width / 2, half = 90;
        g.fillGradient(cx - half, 4, cx + half, 16, 0x90101218, 0x40101218);
        g.fill(cx - half, 16, cx + half, 17, 0x808C6A3A);
        float yaw = Mth.wrapDegrees(player.getViewYRot(partial));
        String[] names = {"N", "TN", "T", "TB", "B", "ĐB", "Đ", "ĐN"};
        for (int i = 0; i < 8; i++) {
            mark(g, font, names[i], Mth.wrapDegrees(i * 45 - yaw), cx, half, i % 2 == 0 ? Ui.INK : 0xFF8E8672, 6);
        }
        Vec3 goal = goal(data);
        if (goal != null) {
            float angle = (float) Math.toDegrees(Math.atan2(goal.z - player.getZ(), goal.x - player.getX())) - 90;
            float off = Mth.clamp(Mth.wrapDegrees(angle - yaw), -84, 84);
            int x = cx + Math.round(off / 90 * half);
            g.pose().pushPose();
            g.pose().translate(x, 17, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(45));
            g.fill(-3, -3, 3, 3, 0xFF3A2A10);
            g.fill(-2, -2, 2, 2, Ui.GOLD);
            g.pose().popPose();
            int distance = (int) Math.sqrt(goal.distanceToSqr(player.position()));
            if (distance > 6) {
                small(g, font, distance + " m", x, 22, Ui.GOLD, true);
            }
        }
        g.fill(cx, 13, cx + 1, 17, Ui.GOLD);
    }

    private static void mark(GuiGraphics g, Font font, String text, float off, int cx, int half, int color, int y) {
        if (Math.abs(off) < 86) {
            int fade = (int) (255 * (1 - Math.abs(off) / 90)) << 24;
            g.drawString(font, text, cx + Math.round(off / 90 * half) - font.width(text) / 2, y, color & 0xFFFFFF | Math.max(fade, 0x18000000), false);
        }
    }

    /** Nơi cần tới của bước đang theo: điểm ghi riêng, hoặc chỗ của người cần gặp. */
    static Vec3 goal(RpgData data) {
        Quests.Stage stage = Quests.stage(data, data.tracked);
        if (stage == null) {
            return null;
        }
        if (stage.at() != null) {
            return NpcData.position(stage.at());
        }
        if (stage.type().equals("talk") && NpcData.NPCS.containsKey(stage.target())) {
            NpcData.Npc npc = NpcData.NPCS.get(stage.target());
            NpcData.Station station = npc.now(Minecraft.getInstance().level, flag -> data.flags.contains("world:" + flag));
            return station == null ? null : NpcData.position(station.at());
        }
        return stage.type().equals("reach") ? NpcData.position(stage.target()) : null;
    }

    private static float calm = 1;

    /** Đang có quái nhắm vào mình ở gần: bảng nhiệm vụ thu lại còn một dòng mờ sát mép. */
    private static boolean fighting() {
        LocalPlayer player = Minecraft.getInstance().player;
        return !player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(11), m -> m.isAlive() && (m.isAggressive() || m.move() != null)).isEmpty();
    }

    private static void tracker(GuiGraphics g, Font font, RpgData data, int width) {
        Quests.Quest quest = Quests.ALL.get(data.tracked);
        Quests.Stage stage = Quests.stage(data, data.tracked);
        if (quest == null || stage == null) {
            return;
        }
        String text = stage.text() + (stage.amount() > 1 ? " (" + Math.min(stage.amount(), count(data, stage)) + "/" + stage.amount() + ")" : "");
        List<FormattedCharSequence> lines = font.split(Component.literal(text), 150);
        int x = width - 164, y = 96;
        calm = Mth.clamp(calm + (fighting() ? -0.06f : 0.03f), 0, 1);
        if (calm < 0.5f) {
            String name = font.plainSubstrByWidth(quest.name(), 110);
            g.drawString(font, name, width - 6 - font.width(name), y, (quest.main() ? Ui.GOLD : Ui.TEAL) & 0xFFFFFF | 0x60000000, false);
            return;
        }
        g.fillGradient(x - 6, y - 5, width, y + 14 + lines.size() * 10, 0x70101218, 0x30101218);
        g.fill(x - 6, y - 5, x - 5, y + 14 + lines.size() * 10, quest.main() ? Ui.GOLD : Ui.TEAL);
        g.drawString(font, font.plainSubstrByWidth(quest.name(), 158), x, y, quest.main() ? Ui.GOLD : Ui.TEAL);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(font, lines.get(i), x, y + 12 + i * 10, Ui.INK);
        }
    }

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

    private static void boss(GuiGraphics g, Minecraft mc, LocalPlayer player, int width) {
        RpgMob boss = null;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof RpgMob mob && mob.boss() && mob.isAlive() && mob.distanceToSqr(player) < 40 * 40) {
                boss = mob;
            }
        }
        if (boss == null) {
            return;
        }
        int x = width / 2 - 110, y = 44;
        Ui.centered(g, mc.font, boss.kind().title, width / 2, y - 12, Ui.GOLD);
        Ui.bar(g, x, y, 220, 6, boss.getHealth() / boss.getMaxHealth(), boss.stunned() ? 0xFFFFE88A : 0xFFC04848, boss.stunned() ? 0xFFD0A030 : 0xFF6A1A28);
        g.fill(x + 110, y - 1, x + 111, y + 7, 0xA0000000);
    }

    private static void numbers(GuiGraphics g, Minecraft mc, int width, int height, float partial) {
        long now = System.currentTimeMillis();
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
        for (Iterator<ClientState.Number> it = ClientState.NUMBERS.iterator(); it.hasNext();) {
            ClientState.Number number = it.next();
            float t = (now - number.at()) / 900f;
            Entity entity = mc.level.getEntity(number.entity());
            if (t > 1 || entity == null) {
                it.remove();
                continue;
            }
            Vec3 at = entity == mc.player && mc.options.getCameraType().isFirstPerson() ? null : entity.getPosition(partial).add(0, entity.getBbHeight() * 0.85, 0).subtract(camera);
            float sx = width / 2f, sy = height / 2f - 30;
            if (at != null) {
                org.joml.Vector3f v = at.toVector3f().rotate(new org.joml.Quaternionf(mc.gameRenderer.getMainCamera().rotation()).conjugate());
                if (v.z <= 0.1f) {
                    continue;
                }
                float scale = (float) (height / 2f / Math.tan(Math.toRadians(mc.options.fov().get()) / 2));
                sx = width / 2f + v.x / v.z * scale * -1;
                sy = height / 2f - v.y / v.z * scale;
            }
            int alpha = Mth.clamp((int) (255 * (1.6f - 1.6f * t)), 8, 255) << 24;
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(sx + number.drift() * 40 * t, sy - 26 * t, 0);
            float size = (number.text().endsWith("!") ? 1.7f : 1.2f) * (1 + 0.5f * Math.max(0, 0.15f - t) / 0.15f);
            pose.scale(size, size, 1);
            g.drawString(mc.font, number.text(), -mc.font.width(number.text()) / 2, 0, number.color() & 0xFFFFFF | alpha);
            pose.popPose();
        }
    }

    private static void notices(GuiGraphics g, Font font, int width) {
        long now = System.currentTimeMillis();
        ClientState.NOTICES.removeIf(notice -> now - notice.at() > 5200);
        int y = 74;
        for (ClientState.Notice notice : ClientState.NOTICES) {
            float age = (now - notice.at()) / 1000f;
            float slide = age < 0.3f ? 1 - age / 0.3f : age > 4.8f ? (age - 4.8f) / 0.4f : 0;
            int wide = Math.min(270, Math.max(font.width(notice.title()), font.width(notice.detail())) + 20), x = -Math.round(slide * (wide + 10)) + 6;
            List<FormattedCharSequence> lines = font.split(notice.detail(), 190);
            int tall = 18 + lines.size() * 10;
            Ui.panel(g, x, y, wide, tall);
            g.drawString(font, notice.title(), x + 9, y + 5, Ui.GOLD);
            for (int i = 0; i < lines.size(); i++) {
                g.drawString(font, lines.get(i), x + 9, y + 16 + i * 10, Ui.INK);
            }
            y += tall + 4;
        }
    }

    private static void title(GuiGraphics g, Font font, LocalPlayer player, int width, int height) {
        WorldMap map = WorldMap.get();
        int x = player.getBlockX(), z = player.getBlockZ();
        WorldMap.Town town = map.townAt(x, z, 0);
        String place = town != null ? town.name() : null;
        var mark = io.github.ducklearnit.vaeloria.story.Travel.landmarkAt(player.position());
        if (mark != null) {
            place = mark.name();
        }
        String id = place != null ? place : map.regionId(x, z);
        if (!id.equals(region) && !id.equals("road") && !id.equals("river") && !id.equals("town")) {
            WorldMap.Region info = map.region(id);
            region = id;
            regionTitle = place != null ? place : info == null ? "" : info.name();
            regionDetail = mark != null ? mark.note() : place != null ? "" : info == null || info.min() == info.max() || id.equals("storm") ? "" : "Cấp " + info.min() + " đến " + info.max();
            regionAt = System.currentTimeMillis();
        }
        float age = (System.currentTimeMillis() - regionAt) / 1000f;
        if (age > 4 || regionTitle.isEmpty()) {
            return;
        }
        int alpha = Mth.clamp((int) (255 * Math.min(age / 0.6f, (4 - age) / 0.8f)), 5, 255) << 24;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(width / 2f, height * 0.24f, 0);
        pose.scale(2, 2, 1);
        g.drawString(font, regionTitle, -font.width(regionTitle) / 2, 0, 0xF2E3C0 | alpha);
        pose.popPose();
        int line = Math.min(120, font.width(regionTitle) + 20);
        g.fill(width / 2 - line, (int) (height * 0.24f) + 20, width / 2 + line, (int) (height * 0.24f) + 21, 0xE0B563 | alpha);
        Ui.centered(g, font, regionDetail, width / 2, (int) (height * 0.24f) + 26, 0xB5A88F | alpha);
    }
}
