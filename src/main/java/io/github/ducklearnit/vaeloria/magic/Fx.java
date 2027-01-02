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
        CLAW,
        /** Mũi tên trúng thịt: {@code time} gộp chỗ trúng và đầu tên. */
        SHAFT,
        /** Sợi dây căng giữa hai điểm trong {@code time} tick; có thực thể thì đầu kia đi theo nó. */
        TETHER,
        /** Đám khói đặc đứng lại {@code time} tick. */
        SMOKE,
        /** Vũng dầu, nhựa hay bóng bị ghim trên đất. */
        SPLAT,
        /** Tiếng chuông lan ra. */
        CHIME,
        /** Hổ phách nổ. */
        BLAST,
        /** Dao bay vòng quanh người. */
        SWALLOWS,
        /** Lưới dây giăng khắp một vùng. */
        NET,
        /** Đòn nặng chạm khiên: vòng lực lan ra từ chỗ chạm; {@code time} là nấc lực. */
        CLANG,
        /** Vật cùn nện trúng. */
        THUD,
        /** Vòng lửa lò rèn tỏa ra trên đất. */
        FORGE,
        /** Bức tường khiên: {@code size} nửa chiều dài, đứng {@code time} tick, quay mặt theo to. */
        WALL,
        /** Giáo hay rìu bay từ at tới to: {@code size} 0 giáo bay đi, 1 rìu bay đi, 2 giáo về, 3 rìu về. */
        THROW,
        /** Bão cát cuốn vào giữa. */
        SANDEYE,
        /** Một đợt nước chạy về phía to: {@code size} nửa bề ngang, {@code time} cao mấy phần mười khối. */
        SWELL
    }

    private static final double RANGE = 72;

    private Fx() {}

    private static byte id(Element element) {
        return (byte) (element == null ? -1 : element.ordinal());
    }

    public static void send(ServerLevel level, Kind kind, Element one, Element two, Vec3 at, Vec3 to, double size, int time, Entity entity) {
        if ((one == Element.FIRE || two == Element.FIRE) && kind != Kind.PUFF && kind != Kind.TRAIL && kind != Kind.CAST) {
            io.github.ducklearnit.vaeloria.combat.Hunt.spark(level, kind == Kind.LINE ? to : at, size);
        }
        VaeloriaNetwork.sendAround(level, at, RANGE, new VaeloriaNetwork.Show((byte) kind.ordinal(), id(one), id(two), at, to, (float) size, time, entity == null ? -1 : entity.getId()));
    }

    public static void at(ServerLevel level, Kind kind, Element one, Element two, Vec3 at, double size) {
        send(level, kind, one, two, at, at, size, 0, null);
    }

    public static void line(ServerLevel level, Element one, Element two, Vec3 from, Vec3 to, double size) {
        send(level, Kind.LINE, one, two, from, to, size, 0, null);
    }
}
