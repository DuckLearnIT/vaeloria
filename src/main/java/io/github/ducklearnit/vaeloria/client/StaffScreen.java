package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.item.StaffItem;
import io.github.ducklearnit.vaeloria.magic.Spellcraft;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Trade;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Bàn ráp trượng: thay thân, lõi, đầu và sửa chỗ nứt của cây trượng đang cầm. */
final class StaffScreen extends Screen {
    private static final int WIDE = 400;
    private static final int TALL = 218;
    private static final int ROW = 27;
    private static final String[] SLOTS = {"shaft", "core", "head"};
    private static final String[] TITLES = {"Thân", "Lõi", "Đầu"};
    private int left;
    private int top;

    StaffScreen() {
        super(Component.literal("Bàn ráp trượng"));
    }

    @Override
    protected void init() {
        left = (width - WIDE) / 2;
        top = (height - TALL) / 2;
    }

    private static int count(int slot) {
        return slot == 0 ? StaffItem.Shaft.values().length : slot == 1 ? StaffItem.Core.values().length : StaffItem.Head.values().length;
    }

    private static String title(int slot, int i) {
        return slot == 0 ? StaffItem.Shaft.values()[i].title : slot == 1 ? StaffItem.Core.values()[i].title : StaffItem.Head.values()[i].title;
    }

    private static String about(int slot, int i) {
        return slot == 0 ? StaffItem.Shaft.values()[i].about : slot == 1 ? StaffItem.Core.values()[i].about : StaffItem.Head.values()[i].about;
    }

    private ItemStack staff() {
        return minecraft.player.getMainHandItem();
    }

    private boolean pays(int slot, int i) {
        return ClientState.DATA.copper >= Spellcraft.price(SLOTS[slot], i) && Trade.has(minecraft.player, Spellcraft.cost(SLOTS[slot], i));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        Ui.panel(g, left, top, WIDE, TALL);
        g.drawString(font, title, left + 12, top + 9, Ui.GOLD);
        String purse = ClientState.DATA.copper + " đồng";
        g.drawString(font, purse, left + WIDE - 12 - font.width(purse), top + 9, 0xFFE09A62);
        if (!(staff().getItem() instanceof StaffItem)) {
            Ui.centered(g, font, "Hãy cầm cây trượng của bạn trên tay rồi quay lại.", left + WIDE / 2, top + 100, Ui.MUTED);
            return;
        }
        ItemStack tip = null;
        for (int slot = 0; slot < 3; slot++) {
            int x = left + 10 + slot * 128, now = StaffItem.part(staff(), SLOTS[slot], count(slot));
            g.drawString(font, TITLES[slot], x + 2, top + 25, Ui.TEAL);
            for (int i = 0; i < count(slot); i++) {
                int y = top + 36 + i * ROW;
                boolean over = mouseX >= x && mouseX < x + 124 && mouseY >= y && mouseY < y + ROW - 2, on = i == now, pays = pays(slot, i);
                g.fill(x, y, x + 124, y + ROW - 2, on ? 0xFF4A3A1E : over && pays ? 0xC0423620 : 0x80262932);
                g.drawString(font, title(slot, i), x + 4, y + 3, on ? 0xFFFFE9B8 : pays ? Ui.INK : 0xFF8A8478);
                if (on) {
                    g.drawString(font, "Đang lắp", x + 4, y + 14, Ui.GOLD);
                    continue;
                }
                int cx = x + 4;
                String price = Spellcraft.price(SLOTS[slot], i) + "đ";
                g.drawString(font, price, cx, y + 14, ClientState.DATA.copper >= Spellcraft.price(SLOTS[slot], i) ? 0xFFE09A62 : 0xFFE05A4A);
                cx = x + 122;
                for (String entry : Spellcraft.cost(SLOTS[slot], i)) {
                    ItemStack need = Quests.parse(entry);
                    cx -= 20;
                    g.renderItem(need, cx, y + 5);
                    g.renderItemDecorations(font, need, cx, y + 5);
                    if (!Trade.has(minecraft.player, List.of(entry))) {
                        g.pose().pushPose();
                        g.pose().translate(0, 0, 250);
                        g.fill(cx, y + 21, cx + 16, y + 22, 0xFFE05A4A);
                        g.pose().popPose();
                    }
                    if (over && mouseX >= cx && mouseX < cx + 16) {
                        tip = need;
                    }
                }
                if (over && tip == null) {
                    g.pose().pushPose();
                    g.pose().translate(0, 0, 300);
                    g.renderTooltip(font, Component.literal(about(slot, i)), mouseX, mouseY);
                    g.pose().popPose();
                }
            }
        }
        g.pose().pushPose();
        g.pose().translate(left + 38, top + 122, 0);
        g.pose().scale(4.2f, 4.2f, 4.2f);
        g.renderItem(staff(), 0, 0);
        g.pose().popPose();
        int y = top + TALL - 20, cost = Spellcraft.mendPrice(staff());
        Ui.bar(g, left + 12, y + 3, 150, 5, StaffItem.left(staff()), 0xFF9AD07A, 0xFF4A7A3A);
        g.drawString(font, StaffItem.broken(staff()) ? "Đã gãy" : "Độ bền " + Math.round(StaffItem.left(staff()) * 100) + "%", left + 170, y + 1, StaffItem.broken(staff()) ? 0xFFE05A4A : Ui.INK);
        if (cost > 0) {
            boolean over = mouseX >= left + 270 && mouseX < left + WIDE - 12 && mouseY >= y - 3 && mouseY < y + 12, pays = ClientState.DATA.copper >= cost;
            g.fill(left + 270, y - 3, left + WIDE - 12, y + 12, over && pays ? 0xFF6A5426 : 0xFF2E2414);
            Ui.centered(g, font, "Sửa hết " + cost + " đồng", left + 270 + (WIDE - 282) / 2, y + 1, pays ? 0xFFFFE9B8 : 0xFF8A8478);
        }
        if (tip != null) {
            g.renderTooltip(font, tip, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!(staff().getItem() instanceof StaffItem)) {
            return super.mouseClicked(x, y, button);
        }
        if (y >= top + TALL - 23 && y < top + TALL - 8 && x >= left + 270 && x < left + WIDE - 12) {
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("mend", ""));
            return true;
        }
        int slot = (int) Math.floor((x - left - 10) / 128), i = (int) Math.floor((y - top - 36) / ROW);
        if (slot >= 0 && slot < 3 && i >= 0 && i < count(slot) && pays(slot, i)) {
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("staff", SLOTS[slot] + ":" + i));
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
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
