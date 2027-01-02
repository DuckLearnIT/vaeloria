package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.item.GearItem;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.Trade;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Danh sách hai trang dùng chung cho quầy hàng (Mua, Bán) và lò rèn (Rèn mới, Nâng cấp). */
final class ShopScreen extends Screen {
    private static final int ROW = 24;
    private static final int ROWS = 7;

    /** Một dòng bấm được. {@code cost} là nguyên liệu, {@code price} dương là phải trả, âm là nhận về. */
    private record Row(ItemStack stack, Component name, List<String> cost, int price, boolean ok, String verb, String arg) {}

    private final String shop;
    private final boolean forge;
    private boolean second;
    private int scroll;
    private int left;
    private int top;
    private static final int WIDE = 270;
    private static final int TALL = 222;

    ShopScreen(String shop, boolean forge) {
        super(Component.literal(forge ? "Lò rèn" : Trade.shop(shop).name()));
        this.shop = shop;
        this.forge = forge;
    }

    @Override
    protected void init() {
        left = (width - WIDE) / 2;
        top = (height - TALL) / 2;
    }

    private List<Row> rows() {
        List<Row> rows = new ArrayList<>();
        Inventory bag = minecraft.player.getInventory();
        int copper = ClientState.DATA.copper;
        if (forge && !second) {
            List<Trade.Recipe> recipes = Trade.recipes();
            for (int i = 0; i < recipes.size(); i++) {
                Trade.Recipe r = recipes.get(i);
                if ((r.when() == null || ClientState.world(r.when())) && io.github.ducklearnit.vaeloria.story.Dialogues.holds(ClientState.DATA, ClientState::world, r.job())) {
                    ItemStack stack = Quests.parse(r.item());
                    rows.add(new Row(stack, stack.getHoverName(), r.cost(), r.copper(), copper >= r.copper() && Trade.has(minecraft.player, r.cost()), "forge", String.valueOf(i)));
                }
            }
        } else if (forge) {
            for (int i = 0; i < bag.getContainerSize(); i++) {
                ItemStack stack = bag.getItem(i);
                if (io.github.ducklearnit.vaeloria.combat.Edge.has(stack) && io.github.ducklearnit.vaeloria.combat.Edge.left(stack) < 0.95f) {
                    rows.add(new Row(stack, Component.literal("Mài ").append(stack.getHoverName()), List.of(), Trade.WHET, copper >= Trade.WHET, "whet", String.valueOf(i)));
                }
                if (stack.getItem() instanceof GearItem && GearItem.plus(stack) < GearItem.MAX_PLUS) {
                    List<String> cost = Trade.upgradeCost(stack);
                    rows.add(new Row(stack, stack.getHoverName().copy().append(" → +" + (GearItem.plus(stack) + 1)), cost, Trade.upgradeCopper(stack),
                            copper >= Trade.upgradeCopper(stack) && Trade.has(minecraft.player, cost), "upgrade", String.valueOf(i)));
                }
            }
        } else if (!second) {
            List<Trade.Offer> offers = Trade.shop(shop).sells();
            for (int i = 0; i < offers.size(); i++) {
                ItemStack stack = Quests.parse(offers.get(i).item());
                rows.add(new Row(stack, stack.getHoverName(), List.of(), offers.get(i).price(), copper >= offers.get(i).price(), "buy", shop + ":" + i));
            }
        } else {
            for (int i = 0; i < bag.items.size(); i++) {
                ItemStack stack = bag.items.get(i);
                if (Trade.buyPrice(stack) > 0) {
                    rows.add(new Row(stack, stack.getHoverName().copy().append(" x" + stack.getCount()), List.of(), -Trade.buyPrice(stack), true, "sell", String.valueOf(i)));
                }
            }
        }
        return rows;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderTransparentBackground(g);
        Ui.panel(g, left, top, WIDE, TALL);
        g.drawString(font, title, left + 12, top + 9, Ui.GOLD);
        String purse = ClientState.DATA.copper + " đồng";
        g.drawString(font, purse, left + WIDE - 12 - font.width(purse), top + 9, 0xFFE09A62);
        String[] tabs = forge ? new String[] {"Rèn mới", "Nâng cấp"} : new String[] {"Mua", "Bán"};
        for (int i = 0; i < 2; i++) {
            boolean on = second == (i == 1);
            g.fillGradient(left + 10 + i * 84, top + 23, left + 90 + i * 84, top + 38, on ? 0xFF4A3A1E : 0xFF23262E, on ? 0xFF2E2414 : 0xFF191B21);
            Ui.centered(g, font, tabs[i], left + 50 + i * 84, top + 27, on ? 0xFFFFE9B8 : Ui.MUTED);
        }
        List<Row> rows = rows();
        scroll = Math.max(0, Math.min(scroll, rows.size() - ROWS));
        ItemStack tip = null;
        for (int i = 0; i < ROWS && i + scroll < rows.size(); i++) {
            Row row = rows.get(i + scroll);
            int y = top + 43 + i * ROW;
            boolean over = mouseX >= left + 10 && mouseX < left + WIDE - 10 && mouseY >= y && mouseY < y + ROW - 2;
            g.fill(left + 10, y, left + WIDE - 10, y + ROW - 2, over && row.ok ? 0xC0423620 : 0x80262932);
            g.renderItem(row.stack, left + 14, y + 3);
            g.drawString(font, font.plainSubstrByWidth(row.name.getString(), 136), left + 36, y + 7, row.ok ? Ui.INK : 0xFF8A8478);
            int x = left + WIDE - 16;
            String price = (row.price < 0 ? "+" + -row.price : String.valueOf(row.price)) + "đ";
            x -= font.width(price);
            g.drawString(font, price, x, y + 7, row.price < 0 ? 0xFF9AD07A : ClientState.DATA.copper >= row.price ? 0xFFE09A62 : 0xFFE05A4A);
            for (String entry : row.cost) {
                ItemStack need = Quests.parse(entry);
                boolean enough = minecraft.player.getInventory().countItem(need.getItem()) >= need.getCount();
                x -= 22;
                g.renderItem(need, x, y + 3);
                String n = String.valueOf(need.getCount());
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.drawString(font, n, x + 17 - font.width(n), y + 12, enough ? 0xFFFFFFFF : 0xFFFF6A5A);
                g.pose().popPose();
                if (mouseX >= x && mouseX < x + 16 && over) {
                    tip = need;
                }
            }
            if (over && tip == null) {
                tip = row.stack;
            }
        }
        if (rows.isEmpty()) {
            Ui.centered(g, font, forge ? "Chưa có gì để rèn." : "Bạn chưa có món nào quầy này mua.", left + WIDE / 2, top + 110, Ui.MUTED);
        }
        if (rows.size() > ROWS) {
            int bar = 168 * ROWS / rows.size();
            g.fill(left + WIDE - 7, top + 43 + scroll * 168 / rows.size(), left + WIDE - 5, top + 43 + scroll * 168 / rows.size() + bar, Ui.BRONZE);
        }
        if (tip != null) {
            g.renderTooltip(font, tip, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (y >= top + 23 && y < top + 38 && x >= left + 10 && x < left + 174) {
            second = x >= left + 92;
            scroll = 0;
            return true;
        }
        int index = (int) Math.floor((y - top - 43) / ROW);
        List<Row> rows = rows();
        if (x >= left + 10 && x < left + WIDE - 10 && index >= 0 && index < ROWS && index + scroll < rows.size() && rows.get(index + scroll).ok) {
            Row row = rows.get(index + scroll);
            VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request(row.verb, row.arg));
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double amount) {
        scroll -= (int) Math.signum(amount);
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
