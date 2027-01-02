package io.github.ducklearnit.vaeloria.mixin;

import io.github.ducklearnit.vaeloria.platform.EntityJoinLevelEvent;
import io.github.ducklearnit.vaeloria.platform.EventBus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PersistentEntitySectionManager.class)
abstract class EntitySectionMixin {
    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void vaeloria$join(EntityAccess access, boolean disk, CallbackInfoReturnable<Boolean> info) {
        if (access instanceof Entity entity && EventBus.post(new EntityJoinLevelEvent(entity, disk)).isCanceled()) {
            info.setReturnValue(false);
        }
    }
}
