package io.github.ducklearnit.vaeloria.city;

import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.Map;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Nhà Băng Ấn Đồng: gửi đồng để gục không mất, thuê két cất đồ, đổi tiền bốn vương quốc theo giá mỗi ngày. */
final class Bank {
    private static final int RENT = 60;
    private static final int[] AMOUNTS = {10, 50, 200};
    private static final int LIMIT = 40;
    private static final String[][] COINS = {
        {"kazenori", "Xu Lá Trúc", "Tiền Kazenori, khoét lỗ vuông để xâu dây"},
        {"qasir", "Đồng Cân Hổ Phách", "Tiền Qasir, mỗi đồng đều bị cân lại"},
        {"skjold", "Mẩu Sắt Lò Chung", "Tiền Skjold, chặt ra từ một thanh sắt"}};

    private Bank() {}

    static void open(ServerPlayer player) {
        Board.open(player, "Nhà Băng Ấn Đồng", (p, tiles) -> fill(p, tiles));
    }

    private static void fill(ServerPlayer player, Map<Integer, Board.Tile> tiles) {
        CityData.Person person = CityData.of(player);
        int carried = PlayerRpg.get(player).copper, saved = person.get("tien");
        tiles.put(4, new Board.Tile(Board.icon(Items.GOLD_NUGGET, "Sổ của bạn", "Đang gửi: " + saved + " đồng", "Trong túi: " + carried + " đồng", "Đồng gửi ở đây không mất khi bạn gục."), null));
        for (int i = 0; i < AMOUNTS.length; i++) {
            int amount = AMOUNTS[i];
            tiles.put(9 + i, new Board.Tile(Board.icon(Items.COPPER_INGOT, "Gửi " + amount), p -> move(p, amount)));
            tiles.put(15 + i, new Board.Tile(Board.icon(Items.RAW_COPPER, "Rút " + amount), p -> move(p, -amount)));
        }
        tiles.put(12, new Board.Tile(Board.icon(Items.COPPER_BLOCK, "Gửi hết"), p -> move(p, PlayerRpg.get(p).copper)));
        tiles.put(14, new Board.Tile(Board.icon(Items.RAW_COPPER_BLOCK, "Rút hết"), p -> move(p, -CityData.of(p).get("tien"))));
        boolean rented = person.get("ket") > 0;
        tiles.put(22, new Board.Tile(rented ? Board.icon(Items.CHEST, "Mở két", "54 ngăn, chỉ mình bạn mở được.")
                : Board.icon(Items.IRON_DOOR, "Thuê két: " + RENT + " đồng", "Trả một lần, dùng mãi. 54 ngăn.", "Mở ở đâu có người của nhà băng cũng được."), Bank::vault));
    }

    /** @param amount dương là gửi vào, âm là rút ra */
    private static void move(ServerPlayer player, int amount) {
        CityData.Person person = CityData.of(player);
        int real = amount > 0 ? Math.min(amount, PlayerRpg.get(player).copper) : -Math.min(-amount, person.get("tien"));
        if (real != 0) {
            person.add("tien", real);
            PlayerRpg.addCopper(player, -real);
            City.ring(player);
        }
    }

    private static void vault(ServerPlayer player) {
        CityData.Person person = CityData.of(player);
        if (person.get("ket") == 0) {
            if (City.pay(player, RENT)) {
                person.set("ket", 1);
                City.toast(player, "Đã thuê két", "Số két của bạn: " + (100 + Math.floorMod(player.getUUID().hashCode(), 800)));
            }
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ChestMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x6, id, inventory, person.vault, 6) {
            @Override
            public boolean stillValid(Player who) {
                return who.isAlive();
            }
        }, Component.literal("Két của bạn")));
    }

    // ---- đổi tiền

    /** Giá một đồng nước ngoài tính bằng mười phần đồng, dao động theo ngày. */
    static int rate(long day, int coin) {
        Random random = new Random(day * 31 + coin * 7919L);
        double wave = Math.sin(day * (0.7 + coin * 0.23) + coin) * 0.18 + (random.nextDouble() - 0.5) * 0.14;
        return (int) Math.round(new int[] {60, 90, 75}[coin] * (1 + wave));
    }

    static void exchange(ServerPlayer player) {
        Board.open(player, "Đổi tiền, giá hôm nay", (p, tiles) -> {
            CityData.Person person = CityData.of(p);
            long day = CityData.day(p);
            for (int i = 0; i < COINS.length; i++) {
                int coin = i, price = rate(day, i), old = rate(day - 1, i), have = person.get("xu:" + COINS[i][0]);
                int buy = (int) Math.ceil(price * 5 / 10.0 * 1.04), sell = (int) Math.floor(price * 5 / 10.0 * 0.96);
                ItemStack icon = new ItemStack(i == 0 ? Items.BAMBOO : i == 1 ? Items.HONEYCOMB : Items.IRON_NUGGET);
                tiles.put(2 + i * 9, new Board.Tile(Board.icon(icon, COINS[i][1], ChatFormatting.GOLD, COINS[i][2], "Bạn có: " + have + " trên " + LIMIT,
                        price > old ? "Hôm nay lên giá" : price < old ? "Hôm nay xuống giá" : "Giá như hôm qua"), null));
                tiles.put(4 + i * 9, new Board.Tile(Board.icon(Items.LIME_DYE, "Mua 5", "Hết " + buy + " đồng"), q -> {
                    if (CityData.of(q).get("xu:" + COINS[coin][0]) + 5 > LIMIT) {
                        City.say(q, "Nhà băng chỉ cho giữ " + LIMIT + " đồng mỗi loại.");
                    } else if (City.pay(q, buy)) {
                        CityData.of(q).add("xu:" + COINS[coin][0], 5);
                        City.ring(q);
                    }
                }));
                tiles.put(6 + i * 9, new Board.Tile(Board.icon(Items.RED_DYE, "Bán 5", "Nhận " + sell + " đồng"), q -> {
                    if (CityData.of(q).get("xu:" + COINS[coin][0]) >= 5) {
                        CityData.of(q).add("xu:" + COINS[coin][0], -5);
                        PlayerRpg.addCopper(q, sell);
                        City.ring(q);
                    }
                }));
            }
        });
    }
}
