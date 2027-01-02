package io.github.ducklearnit.vaeloria.platform.client;

import io.github.ducklearnit.vaeloria.platform.Event;
import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;

/** Vừa đọc phím đi của người chơi, còn sửa được. */
public class MovementInputUpdateEvent extends Event {
    private final Player entity;
    private final Input input;

    public MovementInputUpdateEvent(Player entity, Input input) {
        this.entity = entity;
        this.input = input;
    }

    public Player getEntity() {
        return entity;
    }

    public Input getInput() {
        return input;
    }
}
