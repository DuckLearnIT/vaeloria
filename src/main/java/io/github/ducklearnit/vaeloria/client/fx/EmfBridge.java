package io.github.ducklearnit.vaeloria.client.fx;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;

/**
 * Có cài Entity Model Features thì nó tính lại dáng người sau mod này và đè mất động tác. Ở đây bảo nó nghỉ trên người nào đang diễn động tác của mod.
 * Gọi qua tên hàm nên mod không cần EMF để build hay để chạy.
 */
public final class EmfBridge {
    private EmfBridge() {}

    public static void connect() {
        if (FabricLoader.getInstance().isModLoaded("entity_model_features")) {
            install();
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
