package io.github.ducklearnit.vaeloria.client.fx;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Có cài Entity Model Features thì nó tính lại dáng người sau mod này và đè mất động tác. Ở đây bảo nó nghỉ trên người nào đang diễn động tác của mod.
 * Gọi qua tên hàm nên mod không cần EMF để build hay để chạy.
 */
@Mod.EventBusSubscriber(modid = "vaeloria", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class EmfBridge {
    private EmfBridge() {}

    @SubscribeEvent
    public static void onSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("entity_model_features")) {
            event.enqueueWork(EmfBridge::install);
        }
    }

    private static void install() {
        try {
            for (Method method : Class.forName("traben.entity_model_features.EMFAnimationApi").getMethods()) {
                if (method.getName().equals("registerPauseCondition") && method.getParameterCount() == 1) {
                    Class<?> type = method.getParameterTypes()[0];
                    method.invoke(null, Proxy.newProxyInstance(type.getClassLoader() == null ? EmfBridge.class.getClassLoader() : type.getClassLoader(), new Class<?>[] {type}, (self, call, args) -> switch (call.getName()) {
                        case "hashCode" -> System.identityHashCode(self);
                        case "equals" -> self == args[0];
                        case "toString" -> "Vaeloria";
                        default -> args != null && args.length > 0 && args[0] instanceof LivingEntity who && Motion.busy(who);
                    }));
                    com.mojang.logging.LogUtils.getLogger().info("Vaeloria: đã nối với Entity Model Features");
                    return;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) { // bản EMF khác thì thôi, mod vẫn chạy
            com.mojang.logging.LogUtils.getLogger().warn("Vaeloria: không nối được với Entity Model Features", e);
        }
    }
}
