package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.world.InteractionHand;

/** Chuột và phím trong lúc chơi. */
public abstract class InputEvent extends Event {
    public static class MouseScrollingEvent extends InputEvent {
        private final double scrollDelta;

        public MouseScrollingEvent(double scrollDelta) {
            this.scrollDelta = scrollDelta;
        }

        public double getScrollDelta() {
            return scrollDelta;
        }
    }

    public static class InteractionKeyMappingTriggered extends InputEvent {
        private final boolean attack;
        private final InteractionHand hand;
        private boolean swing;

        public InteractionKeyMappingTriggered(boolean attack, InteractionHand hand, boolean swing) {
            this.attack = attack;
            this.hand = hand;
            this.swing = swing;
        }

        public boolean isAttack() {
            return attack;
        }

        public InteractionHand getHand() {
            return hand;
        }

        public boolean shouldSwingHand() {
            return swing;
        }

        public void setSwingHand(boolean swing) {
            this.swing = swing;
        }

        public boolean isUseItem() {
            return !attack;
        }
    }
}
