package io.github.ducklearnit.vaeloria.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Game gốc chỉ cho một chức năng nhận mỗi phím. Mod khác đặt trùng (Iris dùng R chẳng hạn) thì phím của mod này vẫn phải ăn, như hồi chạy Forge. */
@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
    @Shadow
    @Final
    private static Map<String, KeyMapping> ALL;

    @Shadow
    @Final
    private static Map<InputConstants.Key, KeyMapping> MAP;

    @Shadow
    private InputConstants.Key key;

    @Shadow
    private int clickCount;

    @Unique
    private static boolean vaeloria$missed(KeyMapping mapping, InputConstants.Key pressed) {
        return mapping.getCategory().equals("key.categories.vaeloria") && ((KeyMappingMixin) (Object) mapping).key.equals(pressed) && MAP.get(pressed) != mapping;
    }

    @Inject(method = "click", at = @At("HEAD"))
    private static void vaeloria$click(InputConstants.Key pressed, CallbackInfo info) {
        for (KeyMapping mapping : ALL.values()) {
            if (vaeloria$missed(mapping, pressed)) {
                ((KeyMappingMixin) (Object) mapping).clickCount++;
            }
        }
    }

    @Inject(method = "set", at = @At("HEAD"))
    private static void vaeloria$set(InputConstants.Key pressed, boolean down, CallbackInfo info) {
        for (KeyMapping mapping : ALL.values()) {
            if (vaeloria$missed(mapping, pressed)) {
                mapping.setDown(down);
            }
        }
    }
}
