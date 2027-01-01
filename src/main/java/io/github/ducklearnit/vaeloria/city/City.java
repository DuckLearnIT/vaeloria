package io.github.ducklearnit.vaeloria.city;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Dịch vụ của các công trình ở Aurelia. Hội thoại gọi vào bằng động từ: ket, doi, daugia, hoi, dau, xe, chua, covat, khac, tap, danh, tra. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class City {
    private static final int[] FAME = {20, 60, 150};
    private static final String[] TITLES = {"Người được nhắc tên", "Khách quen của kinh đô", "Bạn của Bạch Thành"};

    private City() {}

    /** @return sai nếu động từ này không phải của kinh đô */
    public static boolean act(ServerPlayer player, String verb, String arg) {
        switch (verb) {
            case "ket" -> Bank.open(player);
            case "doi" -> Bank.exchange(player);
            case "daugia" -> Auction.open(player);
            case "hoi" -> Guild.open(player, arg);
            case "hang" -> Guild.promote(player, arg);
            case "dau" -> Arena.start(player, arg);
            case "xe" -> coach(player, arg);
            case "chua" -> church(player, arg);
            case "covat" -> Relics.open(player);
            case "khac" -> Masterwork.open(player);
            case "tap" -> Masterwork.spar(player, arg);
            case "danh" -> fame(player, Integer.parseInt(arg));
            case "tra" -> pay(player, Integer.parseInt(arg));
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Trừ đồng; không đủ thì báo và trả về sai. */
    static boolean pay(ServerPlayer player, int copper) {
        if (PlayerRpg.get(player).copper < copper) {
            say(player, "Bạn không đủ đồng.");
            return false;
        }
        PlayerRpg.addCopper(player, -copper);
        return true;
    }

    static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    static void toast(ServerPlayer player, String title, String text) {
        VaeloriaNetwork.toast(player, Component.literal(title), Component.literal(text));
    }

    static void ring(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.PLAYERS, 0.6f, 1);
    }

    static void fame(ServerPlayer player, int amount) {
        CityData.Person person = CityData.of(player);
        int before = person.get("danh"), now = person.add("danh", amount);
        RpgData data = PlayerRpg.get(player);
        for (int i = 0; i < FAME.length; i++) {
            if (now >= FAME[i] && data.flags.add("danh_" + (i + 1)) && before < FAME[i]) {
                toast(player, TITLES[i], "Danh vọng ở Bạch Thành: " + now);
            }
        }
        PlayerRpg.changed(player);
    }

    /** Đi xe trạm: "điểm:giá". Trời trôi thêm chừng một giờ trong game cho mỗi chặng. */
    private static void coach(ServerPlayer player, String arg) {
        String[] parts = arg.split(":");
        double[] at = NpcData.anchor(parts[0]);
        int price = Integer.parseInt(parts[1]);
        if (PlayerRpg.get(player).flags.contains("hd_duong")) { // hội đồng đã cho sửa đường
            price = price * 2 / 3;
        }
        if (at == null || !pay(player, price)) {
            return;
        }
        player.stopRiding();
        VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue("fade", "", "", 50));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4, false, false));
        player.teleportTo(player.serverLevel(), at[0], at[1], at[2], (float) at[3], 0);
        player.serverLevel().setDayTime(player.serverLevel().getDayTime() + 1000);
        player.level().playSound(null, player.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.PLAYERS, 0.8f, 0.9f);
        say(player, "Bánh xe dừng lại. Tới nơi rồi.");
    }

    private static void church(ServerPlayer player, String arg) {
        CityData.Person person = CityData.of(player);
        switch (arg) {
            case "tay" -> { // tẩy uế: gỡ mọi thứ xấu đang dính
                player.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(e -> !e.isBeneficial()).toList().forEach((MobEffect e) -> player.removeEffect(e));
                player.clearFire();
                player.heal(player.getMaxHealth() * 0.5f);
                say(player, "Nước mát chảy qua tay. Người nhẹ hẳn.");
            }
            case "phuoc" -> {
                if (person.get(CityData.today(player, "phuoc")) > 0) {
                    say(player, "Hôm nay bạn đã nhận phước rồi. Mai quay lại.");
                    return;
                }
                if (pay(player, 15)) {
                    person.set(CityData.today(player, "phuoc"), 1);
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 12000, 4, false, false, true));
                    say(player, "Phước lành che cho bạn 20 máu, trong 10 phút.");
                }
            }
            case "hon" -> { // cầu hồn: nhận lại phần đồng rơi ở lần gục gần nhất
                int lost = person.get("roi");
                if (lost <= 0) {
                    say(player, "Chưa ai nhặt được gì của bạn.");
                    return;
                }
                int back = lost * 6 / 10;
                person.set("roi", 0);
                PlayerRpg.addCopper(player, back);
                say(player, "Người ta nhặt lại cho bạn được " + back + " đồng.");
            }
            default -> throw new IllegalArgumentException("chua:" + arg);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.5f, 1.3f);
    }

    /** Nhớ số đồng mang theo lúc gục; đền nghỉ lấy một phần mười. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.isCanceled()) {
            CityData.of(player).set("roi", PlayerRpg.get(player).copper / 10);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CityData.of(player).forget(CityData.day(player));
        }
    }
}
