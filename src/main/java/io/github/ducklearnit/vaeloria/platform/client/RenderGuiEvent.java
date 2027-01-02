package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.client.gui.GuiGraphics;

/** Vẽ giao diện trong lúc chơi. Hủy {@link Pre} thì không vẽ gì cả. */
public abstract class RenderGuiEvent extends Event {
    private final GuiGraphics guiGraphics;
    private final float partialTick;

    protected RenderGuiEvent(GuiGraphics graphics, float partialTick) {
        guiGraphics = graphics;
        this.partialTick = partialTick;
    }

    public GuiGraphics getGuiGraphics() {
        return guiGraphics;
    }

    public float getPartialTick() {
        return partialTick;
    }

    public static class Pre extends RenderGuiEvent {
        public Pre(GuiGraphics graphics, float partialTick) {
            super(graphics, partialTick);
        }
    }

    public static class Post extends RenderGuiEvent {
        public Post(GuiGraphics graphics, float partialTick) {
            super(graphics, partialTick);
        }
    }
}
