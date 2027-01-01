package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.client.Minecraft;

/** Mở các màn hình theo lệnh của server. */
final class ClientScreens {
    private ClientScreens() {}

    static void talk(VaeloriaNetwork.Talk talk) {
        Minecraft.getInstance().setScreen(new DialogueScreen(talk));
    }

    static void open(VaeloriaNetwork.Open open) {
        Minecraft.getInstance().setScreen(switch (open.screen()) {
            case "scene" -> new SceneScreen(open.arg());
            case "doc" -> new DocScreen(open.arg(), null);
            case "staff" -> new StaffScreen();
            case "forge" -> new ShopScreen("", true);
            default -> new ShopScreen(open.arg(), false);
        });
    }
}
