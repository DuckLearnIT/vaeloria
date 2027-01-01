package io.github.ducklearnit.vaeloria.rules;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.Level;

/** Ngựa Đèn: bờm và đuôi ánh vàng như lửa đèn giấy. */
public final class LanternHorse extends Horse {
    public LanternHorse(EntityType<? extends LanternHorse> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
