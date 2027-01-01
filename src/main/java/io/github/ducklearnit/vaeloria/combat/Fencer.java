package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.core.Art;
import io.github.ducklearnit.vaeloria.core.Cut;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;

/**
 * Máy cầm kiếm để đo cân bằng, đánh đúng những nhát người chơi đánh được. Chỉ chạy khi gọi bằng lệnh.
 *
 * <p>Lối "bam" chỉ bấm chuột không vẩy; "kiem" nối các chiêu đã học lần lượt, gặp chỗ hở thì chém vào đó; "chieu:tên" chỉ dùng một chiêu. Thêm dấu trừ ở cuối là chỉ né, không đỡ.
 */
public final class Fencer {
    private final String plan;
    private final boolean human;
    /** Chỉ né, không đỡ. */
    private final boolean dodges;
    private final Random random = new Random(7);
    private String queue = "";
    private int turn;
    private int waitUntil;
    private int startAt = -1;
    private int seen = -1;
    private RpgMob foe;
    private int parryAt;
    private boolean parries;
    public int cuts;
    public int arts;

    public Fencer(String plan, boolean human) {
        this.plan = plan.replace("-", "");
        this.dodges = plan.endsWith("-") || plan.equals("bam");
        this.human = human;
    }

    /** Đầy sức và đầy Vân để đo từng chiêu. */
    public static void rested(ServerPlayer player) {
        PlayerCombat.state(player).stamina = PlayerCombat.MAX_STAMINA;
        player.setHealth(player.getMaxHealth());
    }

    public boolean parrying() {
        return parries;
    }

    private int late(int spread) {
        return human ? (int) Math.round(Math.abs(random.nextGaussian()) * spread) : 0;
    }

    /** @return true nếu máy đang bận tránh hay đỡ, không nên bước tới */
    public boolean guard(ServerPlayer player, RpgMob near) {
        int now = player.tickCount;
        String style = Blade.held(player);
        if (!human || !near.winding() || near.distanceTo(player) > near.move().range() + 1.5) {
            return false;
        }
        if (foe != near || now > parryAt + 20) {
            foe = near;
            parries = !dodges && (style.equals(Blade.LONG) || style.equals(Blade.WILLOW)) && near.move().parry() && random.nextFloat() < 0.6f;
            parryAt = now + Math.max(1, near.windup(near.move()) - near.moveTick - 3 + (int) Math.round(random.nextGaussian() * 2.5));
        }
        if (now == parryAt && parries) {
            Blade.act(player, Blade.Act.GUARD, Cut.THRUST, 0);
            Blade.act(player, Blade.Act.TURN, random.nextFloat() < 0.75f ? near.side() : Cut.values()[random.nextInt(5)], 0);
        }
        if (parries && now >= parryAt - 5) { // dừng chém để đỡ
            queue = "";
            return true;
        }
        return !parries;
    }

    private void next(ServerPlayer player, String style, RpgMob near) {
        if (plan.equals("bam")) {
            queue = style.equals(Blade.TWIN) ? "P" : "D";
            return;
        }
        List<Art> known = new ArrayList<>();
        for (Art art : Art.of(style)) {
            if (plan.startsWith("chieu:") ? art.id().equals(plan.substring(6)) : Blade.usable(PlayerRpg.get(player), style).contains(art.id())) {
                if (!art.keys().matches("[*!~]") || plan.startsWith("chieu:")) {
                    known.add(art);
                }
            }
        }
        Cut open = null;
        for (Cut cut : Cut.values()) {
            open = (near.open() & cut.bit()) != 0 ? cut : open;
        }
        if (known.isEmpty() || open != null && open != Cut.THRUST && !style.equals(Blade.TWIN) && !style.equals(Blade.WILLOW) && !plan.startsWith("chieu:")) {
            queue = "" + (open != null && (!human || random.nextFloat() < 0.7f) ? open.key : style.equals(Blade.TWIN) ? "PT".charAt(random.nextInt(2)) : "TPBHD".charAt(random.nextInt(5)));
            return;
        }
        Art art = known.get(turn++ % known.size());
        queue = art.keys();
        arts++;
    }

    public void tick(ServerPlayer player, RpgMob near, boolean close) {
        int now = player.tickCount;
        String style = Blade.held(player);
        Blade.State s = Blade.state(player);
        if (now < waitUntil) {
            return;
        }
        if (plan.equals("chieu:go_chuoi")) {
            if (s.sheathedAt < 0) {
                Blade.act(player, Blade.Act.SHEATHE, Cut.THRUST, 0);
                waitUntil = now + 3;
            } else {
                Blade.act(player, Blade.Act.LOOSE, Cut.THRUST, 0);
                waitUntil = now + 8;
                arts++;
            }
            return;
        }
        if (style.equals(Blade.DRAWN) && startAt < 0) { // tra kiếm cả khi đang đi tới
            Blade.act(player, Blade.Act.SHEATHE, Cut.THRUST, 0);
            if (s.sheathedAt >= 0) {
                startAt = now;
                seen = (int) (Blade.PATIENCE * 0.62f) + late(5);
            }
            return;
        }
        if (style.equals(Blade.GREAT) && startAt < 0) {
            if (near.distanceTo(player) < 7) {
                Blade.act(player, Blade.Act.CHARGE, Cut.THRUST, 0);
                if (s.chargeAt >= 0) {
                    startAt = now;
                    seen = Blade.LEVELS[1] + 1 + late(3);
                }
            }
            return;
        }
        if (!close || startAt >= 0 && now < startAt + seen) {
            return;
        }
        if (queue.isEmpty()) {
            next(player, style, near);
        }
        char key = "*!~".indexOf(queue.charAt(0)) >= 0 ? 'T' : queue.charAt(0);
        if ("<>^v".indexOf(key) >= 0) {
            Blade.dodge(player, key == '<' ? 1 : key == '>' ? -1 : 0, key == '^' ? 1 : key == 'v' ? -1 : 0);
            queue = queue.substring(1);
            waitUntil = now + 5;
            return;
        }
        int beat = Blade.beat(player, s, style);
        if (startAt < 0 && now < s.last + beat + late(3)) {
            return;
        }
        Cut cut = style.equals(Blade.TWIN) ? Cut.values()[random.nextInt(4)] : Cut.of(key);
        int before = s.last;
        Blade.act(player, Blade.Act.CUT, cut, style.equals(Blade.TWIN) && key == 'T' ? 1 : 0);
        if (s.last != before) {
            cuts++;
            queue = queue.substring(1);
            startAt = -1;
        } else if (startAt >= 0) {
            startAt = s.sheathedAt < 0 && s.chargeAt < 0 ? -1 : startAt;
        }
    }
}
