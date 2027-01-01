package io.github.ducklearnit.vaeloria.city;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lệnh thử dịch vụ của kinh đô khi chưa muốn đi gặp từng người: /rpgthu dau:1, /rpgthu hoi:maohiem, /rpgthu co:maohiem_1. Cần quyền cheat. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
final class CityCommand {
    private CityCommand() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rpgthu").requires(source -> source.hasPermission(2))
                .then(Commands.argument("viec", StringArgumentType.greedyString()).executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    String act = StringArgumentType.getString(context, "viec");
                    int colon = act.indexOf(':');
                    String verb = colon < 0 ? act : act.substring(0, colon), arg = colon < 0 ? "" : act.substring(colon + 1);
                    if (verb.equals("co")) { // bật cờ riêng của người chơi
                        PlayerRpg.get(player).flags.add(arg);
                        PlayerRpg.changed(player);
                    } else {
                        City.act(player, verb, arg);
                    }
                    return 1;
                })));
    }
}
