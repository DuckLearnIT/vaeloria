package io.github.ducklearnit.vaeloria.platform.client;

import com.mojang.brigadier.CommandDispatcher;
import io.github.ducklearnit.vaeloria.platform.Event;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

/** Lúc đăng ký lệnh chạy ở máy khách. */
public class RegisterClientCommandsEvent extends Event {
    private final CommandDispatcher<FabricClientCommandSource> dispatcher;

    public RegisterClientCommandsEvent(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        this.dispatcher = dispatcher;
    }

    public CommandDispatcher<FabricClientCommandSource> getDispatcher() {
        return dispatcher;
    }
}
