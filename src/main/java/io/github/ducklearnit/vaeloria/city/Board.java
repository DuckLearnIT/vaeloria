package io.github.ducklearnit.vaeloria.city;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;

/**
 * Bảng chọn vẽ bằng khung rương ba hàng: mỗi ô là một việc bấm được, không lấy ra được món nào.
 * Dùng cho bảng việc của hội, nhà băng, sàn đấu giá. Không cần mã phía máy khách.
 */
final class Board extends ChestMenu {
    private static final int ROWS = 3;

    record Tile(ItemStack icon, Consumer<ServerPlayer> click) {}

    /** Nội dung bảng, tính lại sau mỗi lần bấm. {@link #tick} chạy mỗi tick khi bảng còn mở. */
    interface Page {
        void fill(ServerPlayer player, Map<Integer, Tile> tiles);

        /** @return đúng nếu bảng cần vẽ lại */
        default boolean tick(ServerPlayer player) {
            return false;
        }
    }

    private final ServerPlayer owner;
    private final Page page;
    private final Map<Integer, Tile> tiles = new TreeMap<>();

    private Board(int id, Inventory inventory, ServerPlayer owner, Page page) {
        super(MenuType.GENERIC_9x3, id, inventory, new SimpleContainer(ROWS * 9), ROWS);
        this.owner = owner;
        this.page = page;
        refresh();
    }

    static void open(ServerPlayer player, String title, Page page) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new Board(id, inventory, player, page), Component.literal(title)));
    }

    private void refresh() {
        tiles.clear();
        page.fill(owner, tiles);
        for (int i = 0; i < ROWS * 9; i++) {
            Tile tile = tiles.get(i);
            getContainer().setItem(i, tile == null ? ItemStack.EMPTY : tile.icon);
        }
    }

    @Override
    public void broadcastChanges() {
        if (owner != null && owner.containerMenu == this && page.tick(owner)) {
            refresh();
        }
        super.broadcastChanges();
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        Tile tile = tiles.get(slot);
        if (type == ClickType.PICKUP && tile != null && tile.click != null && player == owner) {
            tile.click.accept(owner);
            if (owner.containerMenu == this) {
                owner.level().playSound(null, owner.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.3f, 1);
                refresh();
            }
        }
        sendAllDataToRemote(); // máy khách tưởng đã nhấc món đồ, gửi lại cho đúng
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }

    // ---- ô

    static ItemStack icon(ItemStack stack, String name, ChatFormatting color, String... lines) {
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(Style.EMPTY.withItalic(false).withColor(color)));
        List<Component> lore = new ArrayList<>();
        for (String line : lines) {
            if (line != null) {
                lore.add(Component.literal(line).withStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.GRAY)));
            }
        }
        stack.set(DataComponents.LORE, new ItemLore(lore));
        stack.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).withTooltip(false));
        return stack;
    }

    static ItemStack icon(Item item, String name, String... lines) {
        return icon(new ItemStack(item), name, ChatFormatting.GOLD, lines);
    }

    static Tile back(Consumer<ServerPlayer> to) {
        return new Tile(icon(Items.ARROW, "Quay lại"), to);
    }
}
