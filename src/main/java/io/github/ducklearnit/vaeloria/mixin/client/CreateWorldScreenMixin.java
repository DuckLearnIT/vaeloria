package io.github.ducklearnit.vaeloria.mixin.client;

import io.github.ducklearnit.vaeloria.world.Continent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tạo thế giới mới thì chọn sẵn Lục địa Vaeloria. Muốn thế giới thường thì đổi ở mục Kiểu thế giới. */
@Mixin(CreateWorldScreen.class)
abstract class CreateWorldScreenMixin {
    @Inject(method = "openFresh", at = @At("TAIL"))
    private static void vaeloria$choose(Minecraft mc, Screen last, CallbackInfo info) {
        if (mc.screen instanceof CreateWorldScreen screen) {
            WorldCreationUiState state = screen.getUiState();
            state.getNormalPresetList().stream().filter(type -> type.preset() != null && type.preset().is(Continent.PRESET)).findFirst().ifPresent(state::setWorldType);
        }
    }
}
