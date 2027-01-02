package io.github.ducklearnit.vaeloria.platform;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Chuyển sự kiện tới các hàm đã đăng ký. Sự kiện đã bị hủy thì các hàm sau không nhận nữa. */
public final class EventBus {
    private record Handler(EventPriority priority, MethodHandle call) {}

    private static final Map<Class<?>, Handler[]> HANDLERS = new ConcurrentHashMap<>();
    private static final Handler[] NONE = new Handler[0];

    private EventBus() {}

    public static void register(Class<?> type) {
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(type, MethodHandles.lookup());
            for (Method method : type.getDeclaredMethods()) {
                SubscribeEvent mark = method.getAnnotation(SubscribeEvent.class);
                if (mark == null) {
                    continue;
                }
                if (!Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    throw new IllegalStateException("Hàm nhận sự kiện sai kiểu: " + method);
                }
                Handler handler = new Handler(mark.priority(), lookup.unreflect(method).asType(MethodType.methodType(void.class, Event.class)));
                HANDLERS.merge(method.getParameterTypes()[0], new Handler[] {handler}, EventBus::join);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Không đăng ký được " + type, e);
        }
    }

    private static Handler[] join(Handler[] old, Handler[] more) {
        Handler[] all = Arrays.copyOf(old, old.length + more.length);
        System.arraycopy(more, 0, all, old.length, more.length);
        Arrays.sort(all, Comparator.comparing(Handler::priority)); // sắp ổn định: cùng mức thì theo thứ tự đăng ký
        return all;
    }

    public static boolean listening(Class<? extends Event> type) {
        return HANDLERS.containsKey(type);
    }

    public static <E extends Event> E post(E event) {
        for (Handler handler : HANDLERS.getOrDefault(event.getClass(), NONE)) {
            if (event.isCanceled()) {
                break;
            }
            try {
                handler.call.invokeExact((Event) event);
            } catch (Throwable e) {
                throw EventBus.<RuntimeException>sneaky(e);
            }
        }
        return event;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T sneaky(Throwable e) throws T {
        throw (T) e;
    }
}
