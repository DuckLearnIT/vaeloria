package io.github.ducklearnit.vaeloria.client;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.ducklearnit.vaeloria.Vaeloria;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Máy quay đứng riêng để quay video thử: /mayquay x y z ngang dọc, /mayquay để tắt. Chỉ có khi chạy với -Dvaeloria.quay=true. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
public final class FilmCamera {
    private FilmCamera() {
    }

    @SubscribeEvent
    static void register(RegisterClientCommandsEvent event) {
        if (!Boolean.getBoolean("vaeloria.quay")) {
            return;
        }
        var number = DoubleArgumentType.doubleArg();
        event.getDispatcher().register(Commands.literal("mayquay").executes(c -> off())
                .then(Commands.argument("x", number).then(Commands.argument("y", number).then(Commands.argument("z", number)
                        .then(Commands.argument("ngang", number).then(Commands.argument("doc", number).executes(FilmCamera::on)))))));
    }

    private static int off() {
        Minecraft mc = Minecraft.getInstance();
        mc.setCameraEntity(mc.player);
        return 1;
    }

    private static int on(CommandContext<CommandSourceStack> c) {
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

    private static double of(CommandContext<CommandSourceStack> c, String name) {
        return DoubleArgumentType.getDouble(c, name);
    }
}
