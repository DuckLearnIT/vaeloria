package io.github.ducklearnit.vaeloria.client;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.client.RegisterClientCommandsEvent;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Máy quay đứng riêng để quay video thử: /mayquay x y z ngang dọc, /mayquay để tắt. Chỉ có khi chạy với -Dvaeloria.quay=true. */
public final class FilmCamera {
    private FilmCamera() {
    }

    @SubscribeEvent
    static void register(RegisterClientCommandsEvent event) {
        if (!Boolean.getBoolean("vaeloria.quay")) {
            return;
        }
        var number = DoubleArgumentType.doubleArg();
        event.getDispatcher().register(ClientCommandManager.literal("mayquay").executes(c -> off())
                .then(ClientCommandManager.argument("x", number).then(ClientCommandManager.argument("y", number).then(ClientCommandManager.argument("z", number)
                        .then(ClientCommandManager.argument("ngang", number).then(ClientCommandManager.argument("doc", number).executes(FilmCamera::on)))))));
    }

    private static int off() {
        Minecraft mc = Minecraft.getInstance();
        mc.setCameraEntity(mc.player);
        return 1;
    }

    private static int on(CommandContext<FabricClientCommandSource> c) {
        Minecraft mc = Minecraft.getInstance();
        ArmorStand stand = new ArmorStand(mc.level, of(c, "x"), of(c, "y"), of(c, "z"));
        stand.setPos(of(c, "x"), of(c, "y") - stand.getEyeHeight(), of(c, "z"));
        stand.setYRot((float) of(c, "ngang"));
        stand.setXRot((float) of(c, "doc"));
        stand.yHeadRot = stand.yHeadRotO = stand.yRotO = stand.getYRot();
        stand.xRotO = stand.getXRot();
        stand.setOldPosAndRot();
        mc.setCameraEntity(stand);
        return 1;
    }

    private static double of(CommandContext<FabricClientCommandSource> c, String name) {
        return DoubleArgumentType.getDouble(c, name);
    }
}
