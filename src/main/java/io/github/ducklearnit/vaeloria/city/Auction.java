package io.github.ducklearnit.vaeloria.city;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Sàn đấu giá sau Nhà Băng: mỗi ngày ba món, trả giá với khách quen. Ai trả sau cùng mà không ai theo thì lấy. */
final class Auction {
    /** {@code worth}: mức khách quen thấy đáng; người ta bỏ cuộc quanh mức đó. */
    record Lot(String item, int start, int worth, String note) {}

    private static final List<Lot> POOL = NpcData.read("/data/vaeloria/story/auction.json", new TypeToken<ArrayList<Lot>>() {});
    private static final String[] RIVALS = {"Bà Halden", "Lái buôn Chợ Vòm", "Ông khách đội mũ", "Quản gia nhà Merrow"};
    private static final int PER_DAY = 3;
    private static final int PATIENCE = 90;

    private Auction() {}

    static List<Lot> today(long day) {
        List<Lot> lots = new ArrayList<>(POOL);
        Collections.shuffle(lots, new Random(day * 7177 + 11));
        return lots.subList(0, PER_DAY);
    }

    static void open(ServerPlayer player) {
        Board.open(player, "Sàn đấu giá hôm nay", (p, tiles) -> {
            List<Lot> lots = today(CityData.day(p));
            for (int i = 0; i < lots.size(); i++) {
                Lot lot = lots.get(i);
                int index = i;
                boolean gone = CityData.of(p).get(CityData.today(p, "dau" + i)) > 0;
                ItemStack icon = Quests.parse(lot.item);
                String name = icon.getHoverName().getString() + (icon.getCount() > 1 ? " x" + icon.getCount() : "");
                tiles.put(11 + i * 2, new Board.Tile(Board.icon(icon, name, gone ? ChatFormatting.DARK_GRAY : ChatFormatting.GOLD, lot.note,
                        gone ? "Đã có người mua." : "Giá gõ đầu: " + lot.start + " đồng", gone ? null : "Bấm để vào phòng đấu"), gone ? null : q -> Board.open(q, name, new Room(q, lot, index))));
            }
            tiles.put(22, new Board.Tile(Board.icon(Items.CLOCK, "Mai có ba món khác"), null));
        });
    }

    private static final class Room implements Board.Page {
        private final Lot lot;
        private final int index;
        private final Random random;
        private final int nerve;
        private int price;
        /** -1: chưa ai trả, -2: bạn, còn lại là số thứ tự khách. */
        private int leader = -1;
        private int wait;
        private int knocks;
        private boolean over;

        Room(ServerPlayer player, Lot lot, int index) {
            this.lot = lot;
            this.index = index;
            random = new Random(CityData.day(player) * 131 + index * 17L + player.getUUID().hashCode());
            nerve = (int) (lot.worth * (0.78 + random.nextDouble() * 0.5));
            price = lot.start;
        }

        private int next() {
            return leader == -1 ? lot.start : price + Math.max(2, Math.round(price * 0.08f));
        }

        @Override
        public boolean tick(ServerPlayer player) {
            if (over || leader == -1) {
                return false;
            }
            wait++;
            if (leader == -2 && wait > 25 && next() <= nerve && random.nextInt(18) == 0) {
                price = next();
                leader = random.nextInt(RIVALS.length);
                wait = knocks = 0;
                player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.6f, 0.9f);
                return true;
            }
            if (wait % PATIENCE == 0 && ++knocks <= 3) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.NEUTRAL, 1, 0.8f);
                if (knocks == 3) {
                    finish(player);
                }
                return true;
            }
            return false;
        }

        private void finish(ServerPlayer player) {
            over = true;
            CityData.of(player).set(CityData.today(player, "dau" + index), 1);
            if (leader == -2 && City.pay(player, price)) {
                Quests.give(player, lot.item);
                City.toast(player, "Gõ búa!", "Món này về tay bạn với giá " + price + " đồng.");
                player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.3f);
            }
        }

        @Override
        public void fill(ServerPlayer player, Map<Integer, Board.Tile> tiles) {
            ItemStack icon = Quests.parse(lot.item);
            tiles.put(4, new Board.Tile(Board.icon(icon, icon.getHoverName().getString(), ChatFormatting.GOLD, lot.note), null));
            String who = leader == -1 ? "Chưa ai trả giá" : leader == -2 ? "Bạn đang dẫn" : RIVALS[leader] + " đang dẫn";
            String call = over ? "Xong rồi." : knocks == 0 ? "Còn ai trả thêm không?" : knocks == 1 ? "Lần thứ nhất…" : "Lần thứ hai…";
            tiles.put(13, new Board.Tile(Board.icon(leader == -2 ? Items.LIME_CONCRETE : Items.PAPER, price + " đồng", who, call), null));
            if (!over && leader != -2) {
                int bid = next();
                boolean poor = PlayerRpg.get(player).copper < bid;
                tiles.put(21, new Board.Tile(Board.icon(Items.BELL, "Trả " + bid + " đồng", poor ? "Bạn không đủ đồng." : "Trong túi: " + PlayerRpg.get(player).copper), poor ? null : p -> {
                    price = bid;
                    leader = -2;
                    wait = knocks = 0;
                }));
            }
            tiles.put(23, Board.back(Auction::open));
        }
    }
}
