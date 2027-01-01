package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.core.Glyph;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** Bản sao số liệu của người chơi để vẽ. Lớp này không đụng tới lớp máy khách nên an toàn khi nạp trên server. */
public final class ClientState {
    public static final RpgData DATA = new RpgData();
    public static float stamina = 100;
    public static int van;
    /** Lúc chiêu riêng hồi xong, tính bằng mili giây. */
    public static long skillAt;
    public static Element element = Element.FIRE;
    public static long blockedAt;
    public static final Deque<Notice> NOTICES = new ArrayDeque<>();
    public static final List<Number> NUMBERS = new ArrayList<>();
    public static long tiredAt;

    public record Notice(Component title, Component detail, long at) {}

    /** Số sát thương bay lên từ một thực thể. */
    public record Number(int entity, String text, int color, long at, float drift) {}

    private ClientState() {}

    public static void data(CompoundTag tag) {
        DATA.load(tag);
        van = DATA.van;
    }

    public static void vitals(VaeloriaNetwork.Vitals vitals) {
        stamina = vitals.stamina();
        van = vitals.van();
        skillAt = System.currentTimeMillis() + vitals.skill() * 50L;
        element = Element.values()[vitals.element()];
    }

    /** Các nét đã vẽ, phép đang chờ phóng và độ chuẩn. */
    public static List<Glyph> glyphs = List.of();
    public static String ready = "";
    public static float accuracy;
    public static long runeAt;
    public static long coolAt;
    static long castAt;
    public static float mana = -1;
    public static float maxMana = 100;
    public static int stones;

    public static void rune(VaeloriaNetwork.Rune rune) {
        glyphs = rune.glyphs().stream().map(i -> Glyph.values()[i]).toList();
        ready = rune.ready();
        accuracy = rune.accuracy();
        runeAt = System.currentTimeMillis();
        coolAt = runeAt + rune.rest() * 50L;
        castAt = runeAt - rune.gathered() * 50L;
    }

    public static void show(VaeloriaNetwork.Show show) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> io.github.ducklearnit.vaeloria.client.fx.Effects.show(show));
    }

    public static void swing(VaeloriaNetwork.Swing swing) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> io.github.ducklearnit.vaeloria.client.fx.Swings.show(swing));
    }

    /** Ống tên, số dao, nấc nỏ, số bẫy của chính mình. */
    public static VaeloriaNetwork.Quiver quiver = new VaeloriaNetwork.Quiver(0, 999, 6, 0, 0, false, 0, 1, 0, 0, 0);
    public static long quiverAt;
    /** Tên chiêu vừa dùng, hiện dưới tâm ngắm. */
    public static String lastArt = "";
    public static long artAt;

    public static void aim(VaeloriaNetwork.Aim aim) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> io.github.ducklearnit.vaeloria.client.fx.Draws.show(aim));
    }

    public static void stand(VaeloriaNetwork.Stand stand) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> io.github.ducklearnit.vaeloria.client.fx.Stands.show(stand));
    }

    public static void trail(VaeloriaNetwork.Trail trail) {
        Footprints.trail(trail);
    }

    public static void quiver(VaeloriaNetwork.Quiver now) {
        quiver = now;
        quiverAt = System.currentTimeMillis();
    }

    public static void mana(VaeloriaNetwork.Mana now) {
        mana = now.mana();
        maxMana = now.max();
        stones = now.stones();
    }

    public static void toast(VaeloriaNetwork.Toast toast) {
        NOTICES.add(new Notice(toast.title(), toast.detail(), System.currentTimeMillis()));
        while (NOTICES.size() > 4) {
            NOTICES.poll();
        }
    }

    public static void talk(VaeloriaNetwork.Talk talk) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientScreens.talk(talk));
    }

    public static void open(VaeloriaNetwork.Open open) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientScreens.open(open));
    }

    public static void cue(VaeloriaNetwork.Cue cue) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Stage.cue(cue));
    }

    /** Cờ cốt truyện của thế giới, theo bản sao vừa nhận. */
    public static boolean world(String flag) {
        return DATA.flags.contains("world:" + flag);
    }

    public static void effect(VaeloriaNetwork.Effect effect) {
        long now = System.currentTimeMillis();
        float drift = (float) (Math.random() - 0.5);
        switch (effect.kind()) {
            case "hit" -> NUMBERS.add(new Number(effect.entity(), String.valueOf(Math.round(effect.amount())), 0xFFF4E8D0, now, drift));
            case "crit" -> NUMBERS.add(new Number(effect.entity(), Math.round(effect.amount()) + "!", 0xFFFFB03A, now, drift));
            case "weak" -> NUMBERS.add(new Number(effect.entity(), Math.round(effect.amount()) + " yếu!", 0xFF9AD070, now, drift));
            case "e0", "e1", "e2", "e3", "e4", "e5", "e6", "e7", "e0+", "e1+", "e2+" -> NUMBERS.add(new Number(effect.entity(), Math.round(effect.amount()) + (effect.kind().length() > 2 ? " khắc" : ""),
                    Element.values()[effect.kind().charAt(1) - '0'].color, now, drift));
            case "open" -> NUMBERS.add(new Number(effect.entity(), Math.round(effect.amount()) + " hở!", 0xFFFFE27A, now, drift));
            case "heal" -> NUMBERS.add(new Number(effect.entity(), "+" + Math.round(effect.amount()), 0xFF8AE06A, now, drift));
            case "block" -> {
                blockedAt = now;
                NUMBERS.add(new Number(effect.entity(), "Chặn", 0xFFE0C890, now, 0));
            }
            case "dodge" -> NUMBERS.add(new Number(effect.entity(), "Né", 0xFF9AD8F0, now, 0));
            case "parry" -> NUMBERS.add(new Number(effect.entity(), "Đỡ!", 0xFFFFFFFF, now, 0));
            case "tired" -> tiredAt = now;
            default -> {
                if (effect.kind().startsWith("art:")) {
                    lastArt = effect.kind().substring(4);
                    artAt = now;
                }
            }
        }
        NUMBERS.removeIf(number -> now - number.at() > 1100);
    }
}
