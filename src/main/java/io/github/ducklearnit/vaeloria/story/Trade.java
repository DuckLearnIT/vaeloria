package io.github.ducklearnit.vaeloria.story;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.item.GearItem;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Quầy hàng và lò rèn. Giá và công thức nằm trong trade.json, server kiểm lại mọi yêu cầu. */
public final class Trade {
    public record Offer(String item, int price) {}

    public record Shop(String name, List<Offer> sells) {}

    /** {@code when}: cờ thế giới phải bật mới rèn được. {@code job}: điều kiện về nghề. */
    public record Recipe(String item, List<String> cost, int copper, String when, String job) {}

    private record Table(LinkedHashMap<String, Shop> shops, LinkedHashMap<String, Integer> buys, List<Recipe> recipes) {}

    private static final Table TABLE = NpcData.read("/data/vaeloria/story/trade.json", new TypeToken<Table>() {});

    private Trade() {}

    public static Shop shop(String id) {
        return TABLE.shops.get(id);
    }

    public static List<Recipe> recipes() {
        return TABLE.recipes;
    }

    /** Giá quầy trả cho một món, 0 là không mua. */
    public static int buyPrice(ItemStack stack) {
        return TABLE.buys.getOrDefault(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(), 0);
    }

    public static boolean has(Player player, List<String> cost) {
        return cost.stream().map(Quests::parse).allMatch(need -> player.getInventory().countItem(need.getItem()) >= need.getCount());
    }

    /** Nguyên liệu để nâng một món từ nấc hiện tại lên nấc kế. */
    public static List<String> upgradeCost(ItemStack stack) {
        int plus = GearItem.plus(stack), tier = ((GearItem) stack.getItem()).gearTier();
        return List.of("vaeloria:" + (tier == 1 ? "solbrook_iron" : "whitestone_ingot") + "*" + (2 + plus),
                "vaeloria:" + (((GearItem) stack.getItem()).weapon() ? "maple_resin" : "boar_tusk") + "*" + (1 + plus));
    }

    public static int upgradeCopper(ItemStack stack) {
        return 15 * ((GearItem) stack.getItem()).gearTier() * (1 + GearItem.plus(stack));
    }

    private static void ring(ServerPlayer player, boolean forge) {
        player.level().playSound(null, player.blockPosition(), forge ? SoundEvents.ANVIL_USE : SoundEvents.VILLAGER_TRADE, SoundSource.PLAYERS, 0.7f, 1);
    }

    public static void buy(ServerPlayer player, String shopId, int index) {
        Shop shop = shop(shopId);
        RpgData data = PlayerRpg.get(player);
        if (shop == null || index < 0 || index >= shop.sells.size() || data.copper < shop.sells.get(index).price) {
            return;
        }
        data.copper -= shop.sells.get(index).price;
        Quests.give(player, shop.sells.get(index).item);
        ring(player, false);
        PlayerRpg.changed(player);
    }

    public static void sell(ServerPlayer player, int slot) {
        if (slot < 0 || slot >= player.getInventory().items.size()) {
            return;
        }
        ItemStack stack = player.getInventory().items.get(slot);
        int price = buyPrice(stack);
        if (price > 0) {
            stack.shrink(1);
            PlayerRpg.addCopper(player, price);
            ring(player, false);
        }
    }

    public static void forge(ServerPlayer player, int index) {
        if (index < 0 || index >= TABLE.recipes.size()) {
            return;
        }
        Recipe recipe = TABLE.recipes.get(index);
        RpgData data = PlayerRpg.get(player);
        if (data.copper < recipe.copper || !has(player, recipe.cost) || !Dialogues.holds(player, recipe.job) || recipe.when != null && !WorldStory.get(player.serverLevel()).has(recipe.when)) {
            return;
        }
        data.copper -= recipe.copper;
        recipe.cost.forEach(entry -> Quests.takeItem(player, entry));
        Quests.give(player, recipe.item);
        ring(player, true);
        VaeloriaNetwork.toast(player, Component.translatable("toast.vaeloria.forged"), Quests.parse(recipe.item).getHoverName());
        PlayerRpg.changed(player);
        Quests.event(player, "forge", recipe.item);
    }

    public static final int WHET = 5;

    /** Nhờ thợ mài: sắc lại như mới. */
    public static void whet(ServerPlayer player, int slot) {
        ItemStack stack = slot < 0 || slot >= player.getInventory().getContainerSize() ? ItemStack.EMPTY : player.getInventory().getItem(slot);
        RpgData data = PlayerRpg.get(player);
        if (!io.github.ducklearnit.vaeloria.combat.Edge.has(stack) || io.github.ducklearnit.vaeloria.combat.Edge.worn(stack) == 0 || data.copper < WHET) {
            return;
        }
        data.copper -= WHET;
        io.github.ducklearnit.vaeloria.combat.Edge.whet(stack, 1);
        ring(player, true);
        PlayerRpg.changed(player);
        Quests.event(player, "whet", "any");
    }

    public static void upgrade(ServerPlayer player, int slot) {
        ItemStack stack = slot < 0 || slot >= player.getInventory().getContainerSize() ? ItemStack.EMPTY : player.getInventory().getItem(slot);
        RpgData data = PlayerRpg.get(player);
        if (!(stack.getItem() instanceof GearItem) || GearItem.plus(stack) >= GearItem.MAX_PLUS || data.copper < upgradeCopper(stack) || !has(player, upgradeCost(stack))) {
            return;
        }
        data.copper -= upgradeCopper(stack);
        upgradeCost(stack).forEach(entry -> Quests.takeItem(player, entry));
        GearItem.setPlus(stack, GearItem.plus(stack) + 1);
        ring(player, true);
        PlayerRpg.changed(player);
        Quests.event(player, "upgrade", "any");
    }
}
