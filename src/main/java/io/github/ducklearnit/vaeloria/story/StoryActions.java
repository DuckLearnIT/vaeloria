package io.github.ducklearnit.vaeloria.story;

import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rules.Mounts;
import net.minecraft.server.level.ServerPlayer;

/** Các hành động đặc biệt của hội thoại: mở quầy hàng, lò rèn, chạy đoạn kể. */
final class StoryActions {
    private StoryActions() {}

    static void run(ServerPlayer player, String verb, String arg) {
        switch (verb) {
            case "shop" -> VaeloriaNetwork.send(player, new VaeloriaNetwork.Open("shop", arg));
            case "staff" -> VaeloriaNetwork.send(player, new VaeloriaNetwork.Open("staff", ""));
            case "forge" -> VaeloriaNetwork.send(player, new VaeloriaNetwork.Open("forge", ""));
            case "play" -> Director.play(player.serverLevel(), arg);
            case "doc" -> Interacts.read(player, arg);
            case "valve" -> Director.valve(player, Integer.parseInt(arg));
            case "dam" -> Director.dam(player, Integer.parseInt(arg));
            case "flip" -> Director.flip(player, arg);
            case "tp" -> {
                double[] at = io.github.ducklearnit.vaeloria.npc.NpcData.anchor(arg);
                player.stopRiding();
                player.teleportTo(player.serverLevel(), at[0], at[1], at[2], (float) at[3], 0);
            }
            case "sub" -> VaeloriaNetwork.send(player, new VaeloriaNetwork.Cue("sub", "", arg.replace('_', ' '), 60 + arg.length()));
            case "buff" -> {
                PlayerCombat.state(player).boostUntil = player.tickCount + 3600;
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("Rêu ấm dưới tay. Thể lực hồi nhanh hơn trong 3 phút."), true);
            }
            case "xp" -> io.github.ducklearnit.vaeloria.rpg.PlayerRpg.addXp(player, Integer.parseInt(arg));
            case "heal" -> player.setHealth(player.getMaxHealth());
            case "scene" -> Scenes.play(player, arg);
            case "horse" -> Mounts.unlock(player);
            case "job", "side" -> {
                io.github.ducklearnit.vaeloria.rpg.RpgData data = io.github.ducklearnit.vaeloria.rpg.PlayerRpg.get(player);
                var job = io.github.ducklearnit.vaeloria.core.CombatData.JOBS.get(arg);
                if (verb.equals("side")) {
                    data.side = arg;
                } else {
                    data.job = arg;
                    data.side = data.side.equals(arg) ? "" : data.side;
                }
                VaeloriaNetwork.toast(player, net.minecraft.network.chat.Component.literal(verb.equals("side") ? "Nghề phụ: " + job.name() : "Bạn đã là " + job.name()),
                        net.minecraft.network.chat.Component.literal(job.about() == null ? "" : job.about()));
                io.github.ducklearnit.vaeloria.magic.Fx.at(player.serverLevel(), io.github.ducklearnit.vaeloria.magic.Fx.Kind.BURST, io.github.ducklearnit.vaeloria.core.Element.LIGHT, null, player.position().add(0, 1, 0), 2.4);
                player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 1, 0.8f);
                io.github.ducklearnit.vaeloria.rpg.PlayerRpg.changed(player);
            }
            case "lend" -> { // đồ tập: ai đã có rồi thì thôi
                if (Quests.countItem(player, "vaeloria:" + arg) == 0) {
                    Quests.give(player, "vaeloria:" + arg);
                    player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
                }
            }
            case "art" -> {
                io.github.ducklearnit.vaeloria.core.Art art = io.github.ducklearnit.vaeloria.core.Art.ALL.get(arg);
                io.github.ducklearnit.vaeloria.combat.Blade.learn(player, art, io.github.ducklearnit.vaeloria.combat.Bulwark.is(art.style()) ? "Ông Harek chỉ cho bạn." : io.github.ducklearnit.vaeloria.combat.Hunt.is(art.style()) ? "Kaelen chỉ cho bạn." : "Người lính chỉ cho bạn.");
            }
            case "sluice" -> Sluice.start(player);
            case "yard" -> Yard.borrow(player, arg);
            case "spar" -> Yard.spar(player, arg);
            case "give" -> Quests.give(player, "vaeloria:" + arg);
            default -> { // các dịch vụ trong kinh đô nằm ở gói city
                if (!io.github.ducklearnit.vaeloria.city.City.act(player, verb, arg)) {
                    throw new IllegalArgumentException("Chưa có hành động hội thoại " + verb);
                }
            }
        }
    }
}
