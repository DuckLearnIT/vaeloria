package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import io.github.ducklearnit.vaeloria.platform.ItemTooltipEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.platform.client.RegisterClientCommandsEvent;
import io.github.ducklearnit.vaeloria.platform.client.RenderGuiEvent;
import io.github.ducklearnit.vaeloria.platform.client.ScreenInitEvent;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

/** Nối sự kiện máy khách của Fabric API vào {@link EventBus}. */
public final class ClientHooks {
    /** Từ 1.21 mỗi lớp giao diện của game nằm cao hơn lớp trước 200; giao diện của mod phải nằm trên tất cả. */
    private static final float ABOVE = 4000;

    private ClientHooks() {}

    static void register() {
        ClientTickEvents.START_CLIENT_TICK.register(mc -> EventBus.post(new TickEvent.ClientTickEvent(TickEvent.Phase.START)));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> EventBus.post(new TickEvent.ClientTickEvent(TickEvent.Phase.END)));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> EventBus.post(new RegisterClientCommandsEvent(dispatcher)));
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> EventBus.post(new ItemTooltipEvent(stack, lines)));
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> EventBus.post(new ScreenInitEvent(screen)));
    }

    /** Gọi {@code load} mỗi lần game nạp lại gói tài nguyên. */
    public static void onReload(String id, Consumer<ResourceManager> load) {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return Vaeloria.id(id);
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                load.accept(manager);
            }
        });
    }

    /** Vẽ giao diện của mod sau khi game vẽ xong giao diện của nó. */
    public static void hud(GuiGraphics g, float partial) {
        g.pose().pushPose();
        g.pose().translate(0, 0, ABOVE);
        Hud.render(g, partial, g.guiWidth(), g.guiHeight());
        EventBus.post(new RenderGuiEvent.Post(g, partial));
        g.pose().popPose();
        g.flush();
    }
}
