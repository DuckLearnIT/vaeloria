package io.github.ducklearnit.vaeloria.network;

import io.github.ducklearnit.vaeloria.magic.Spellcraft;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Travel;
import io.github.ducklearnit.vaeloria.rules.Mounts;
import io.github.ducklearnit.vaeloria.story.Trade;
import net.minecraft.server.level.ServerPlayer;

/** Xử lý yêu cầu gửi từ các màn hình của mod. */
final class Requests {
    private Requests() {}

    static void handle(ServerPlayer player, VaeloriaNetwork.Request request) {
        String arg = request.arg();
        try {
            switch (request.verb()) {
                case "track" -> track(player, arg);
                case "buy" -> Trade.buy(player, arg.substring(0, arg.indexOf(':')), Integer.parseInt(arg.substring(arg.indexOf(':') + 1)));
                case "sell" -> Trade.sell(player, Integer.parseInt(arg));
                case "forge" -> Trade.forge(player, Integer.parseInt(arg));
                case "whet" -> Trade.whet(player, Integer.parseInt(arg));
                case "form" -> io.github.ducklearnit.vaeloria.combat.Blade.form(player, arg.substring(0, arg.indexOf(':')), arg.substring(arg.indexOf(':') + 1));
                case "upgrade" -> Trade.upgrade(player, Integer.parseInt(arg));
                case "mount" -> Mounts.call(player);
                case "touch" -> io.github.ducklearnit.vaeloria.story.Interacts.touch(player, arg);
                case "film_skip" -> io.github.ducklearnit.vaeloria.story.Films.skip(player);
                case "travel" -> Travel.go(player, arg);
                case "spell" -> Spellcraft.pick(player, arg.substring(0, arg.indexOf(':')), Integer.parseInt(arg.substring(arg.indexOf(':') + 1)));
                case "engrave" -> Spellcraft.engrave(player, arg);
                case "forget_sign" -> Spellcraft.forget(player, arg);
                case "wrap" -> Spellcraft.wrap(player);
                case "staff" -> Spellcraft.fit(player, arg.substring(0, arg.indexOf(':')), Integer.parseInt(arg.substring(arg.indexOf(':') + 1)));
                case "mend" -> Spellcraft.mend(player);
                default -> { }
            }
        } catch (NumberFormatException | StringIndexOutOfBoundsException ignored) {
            // Gói tin hỏng hoặc bị sửa: bỏ qua, server không đổi gì.
        }
    }

    private static void track(ServerPlayer player, String quest) {
        RpgData data = PlayerRpg.get(player);
        if (data.active(quest)) {
            data.tracked = quest;
            PlayerRpg.changed(player);
        }
    }
}
