package io.github.ducklearnit.vaeloria;

import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.platform.PlayerEvent;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import io.github.ducklearnit.vaeloria.world.Continent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;

/** Lời chào và đồ khởi đầu của người mới vào thế giới lần đầu. */
public final class Greeting {
    private Greeting() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && Continent.is(player.level()) && PlayerRpg.get(player).flags.add("welcomed")) {
            double[] start = NpcData.anchor("start");
            player.connection.teleport(start[0], start[1], start[2], (float) start[3], 0);
            player.setRespawnPosition(Level.OVERWORLD, BlockPos.containing(start[0], start[1], start[2]), (float) start[3], true, false);
            player.sendSystemMessage(Component.translatable("message.vaeloria.greeting", player.getDisplayName(),
                    Component.keybind("key.vaeloria.map"), Component.keybind("key.vaeloria.journal")));
            for (String item : new String[] {"apprentice_sword", "tilda_bread*3", "willow_tonic"}) {
                Quests.give(player, "vaeloria:" + item);
            }
            if (player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
                player.setItemSlot(EquipmentSlot.CHEST, Quests.parse("vaeloria:apprentice_garb"));
            }
            PlayerRpg.addCopper(player, 40);
            WorldStory story = WorldStory.get(player.serverLevel());
            if (!story.has("le_xong")) { // chiều muộn ngày hội, nắng sắp tắt
                player.serverLevel().setDayTime(11900);
                player.serverLevel().setWeatherParameters(24000, 0, false, false);
                Quests.accept(player, "dem");
            } else {
                Quests.accept(player, "sang");
            }
        }
    }
}
