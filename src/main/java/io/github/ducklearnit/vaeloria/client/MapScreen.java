package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Bản đồ lớn: kéo để di chuyển, lăn chuột để phóng, bấm đền nghỉ đã mở để tới đó. */
final class MapScreen extends Screen {
    private static double zoom = 1.2;
    private double centerX;
    private double centerZ;
    private double pressX;
    private double pressY;

    MapScreen() {
        super(Component.translatable("key.vaeloria.map"));
    }

    @Override
    protected void init() {
        if (centerX == 0 && centerZ == 0 && minecraft.player != null) {
            centerX = MapArt.u(minecraft.player.getX());
            centerZ = MapArt.u(minecraft.player.getZ());
        }
    }

    private double sx(double worldX) {
        return width / 2.0 + (MapArt.u(worldX) - centerX) * zoom;
    }

    private double sy(double worldZ) {
        return height / 2.0 + (MapArt.u(worldZ) - centerZ) * zoom;
    }

    private void clamp() {
        centerX = Mth.clamp(centerX, 0, MapArt.PIXELS);
        centerZ = Mth.clamp(centerZ, 0, MapArt.PIXELS);
    }

    private String shrineAt(double x, double y) {
        for (String id : Travel.SHRINES.keySet()) {
            Vec3 at = NpcData.position(id);
            if (at != null && Math.abs(sx(at.x) - x) < 7 && Math.abs(sy(at.z) - y) < 7) {
                return id;
            }
        }
        return null;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, width, height, 0xFF1D3340);
        g.enableScissor(0, 0, width, height);
        g.pose().pushPose();
        g.pose().translate(width / 2.0 - centerX * zoom, height / 2.0 - centerZ * zoom, 0);
        g.pose().scale((float) zoom, (float) zoom, 1);
        g.blit(MapArt.SHEET, 0, 0, 0, 0, MapArt.PIXELS, MapArt.PIXELS, MapArt.PIXELS, MapArt.PIXELS);
        g.pose().popPose();
        WorldMap.get().towns().values().forEach(town -> {
            if (town.kingdom().equals("aurelia")) {
                label(g, town.name(), (int) sx(town.x()), (int) sy(town.z() - town.radius()) - 6, town.kind().equals("capital") ? 1.2f : 1);
            }
        });
        for (Map.Entry<String, Travel.Landmark> entry : Travel.LANDMARKS.entrySet()) {
            Vec3 at = NpcData.position(entry.getValue().at());
            if (at != null && ClientState.DATA.places.contains(entry.getKey())) {
                int x = (int) sx(at.x), y = (int) sy(at.z);
                g.fill(x - 3, y - 3, x + 4, y + 4, 0xFF241A10);
                g.fill(x - 2, y - 2, x + 3, y + 3, 0xFFE0B563);
                if (zoom > 0.7 || Math.hypot(mouseX - x, mouseY - y) < 8) {
                    label(g, entry.getValue().name(), x, y + 7, 0.8f);
                }
            }
        }
        for (Map.Entry<String, String> entry : Travel.SHRINES.entrySet()) {
            Vec3 at = NpcData.position(entry.getKey());
            if (at != null) {
                MapArt.shrine(g, (int) sx(at.x), (int) sy(at.z), ClientState.DATA.places.contains(entry.getKey()));
            }
        }
        if (minecraft.player != null) {
            MapArt.arrow(g, (float) sx(minecraft.player.getX()), (float) sy(minecraft.player.getZ()), minecraft.player.getYRot(), 1.6f);
        }
        g.disableScissor();
        g.fillGradient(0, 0, width, 22, 0xD0101218, 0x00101218);
        g.drawString(font, title, 10, 7, Ui.GOLD);
        String help = "Kéo để di chuyển, lăn chuột để phóng, bấm đền nghỉ để tới";
        g.drawString(font, help, width - 10 - font.width(help), 7, Ui.MUTED);
        String shrine = shrineAt(mouseX, mouseY);
        if (shrine != null) {
            boolean open = ClientState.DATA.places.contains(shrine);
            g.renderTooltip(font, Component.literal(Travel.SHRINES.get(shrine) + (open ? " (bấm để tới)" : " (chưa mở)")), mouseX, mouseY);
        }
    }

    private void label(GuiGraphics g, String text, int x, int y, float size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 5);
        g.pose().scale(size, size, 1);
        int w = font.width(text);
        g.fill(-w / 2 - 4, -2, w / 2 + 4, 10, 0xB0241A10);
        g.drawString(font, text, -w / 2, 0, 0xFFF6E8C8, false);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        pressX = x;
        pressY = y;
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        String shrine = shrineAt(x, y);
        if (Math.hypot(x - pressX, y - pressY) < 4 && shrine != null && ClientState.DATA.places.contains(shrine)) {
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("travel", shrine));
            onClose();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        centerX -= dx / zoom;
        centerZ -= dy / zoom;
        clamp();
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        double before = zoom;
        zoom = Mth.clamp(zoom * Math.pow(1.25, amount), 0.3, 5);
        centerX += (x - width / 2.0) * (1 / before - 1 / zoom);
        centerZ += (y - height / 2.0) * (1 / before - 1 / zoom);
        clamp();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (ClientSetup.MAP.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
