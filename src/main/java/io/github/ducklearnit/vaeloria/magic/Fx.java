package io.github.ducklearnit.vaeloria.magic;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Máy chủ báo cho người chơi ở gần diễn một hiệu ứng. Hình dáng và chuyển động nằm hết ở phía người chơi, trong client/fx. */
public final class Fx {
    public enum Kind {
        /** Nổ ở một điểm, {@code size} là bán kính. */
        BURST,
        /** Trúng nhẹ. */
        HIT,
        /** Tia từ điểm này sang điểm kia. */
        LINE,
        /** Mặt sóng chạy ra từ chân theo hình quạt; {@code to} là hướng, {@code time} là nửa góc tính bằng độ. */
        FRONT,
        /** Từ trời giáng xuống. */
        STRIKE,
        /** Phép vừa rời tay. */
        CAST,
        /** Vệt bám theo một người đang lướt. */
        TRAIL,
        /** Một làn nhỏ. */
        PUFF,
        /** Cột phun từ dưới đất lên. */
        ERUPT,
        /** Phép vỡ giữa chừng. */
        FIZZLE,
        /** Hai phép khắc nhau vỡ tan. */
        CLASH,
        /** Lưỡi thép trúng đích: tia lửa văng theo hướng chém; {@code time} là loại kiếm. */
        SPARK,
        /** Hai lưỡi chạm nhau; {@code time} 1 là đúng hướng và đúng nhịp. */
        GUARD,
        /** Bụi dưới chân lúc né. */
        STEP,
        /** Vòng chấn động dưới đất, đất đá văng lên. */
        QUAKE,
        /** Nhát chém rời lưỡi bay đi: từ at tới to trong {@code time} tick. */
        CRESCENT,
        /** Vết nứt chạy trên đất từ at tới to trong {@code time} tick. */
        RIFT,
        /** Những đường chém mảnh hiện lên quanh một điểm. */
        LINES,
        /** Bóng nắng đứng lại. */
        GHOST,
        /** Nhát của quái: {@code time} là hướng. */
        CLAW
    }

    private static final double RANGE = 72;

    private Fx() {}

    private static byte id(Element element) {
        return (byte) (element == null ? -1 : element.ordinal());
    }

    public static void send(ServerLevel level, Kind kind, Element one, Element two, Vec3 at, Vec3 to, double size, int time, Entity entity) {
        VaeloriaNetwork.sendAround(level, at, RANGE, new VaeloriaNetwork.Show((byte) kind.ordinal(), id(one), id(two), at, to, (float) size, time, entity == null ? -1 : entity.getId()));
    }

    public static void at(ServerLevel level, Kind kind, Element one, Element two, Vec3 at, double size) {
        send(level, kind, one, two, at, at, size, 0, null);
    }

    public static void line(ServerLevel level, Element one, Element two, Vec3 from, Vec3 to, double size) {
        send(level, Kind.LINE, one, two, from, to, size, 0, null);
    }
}
