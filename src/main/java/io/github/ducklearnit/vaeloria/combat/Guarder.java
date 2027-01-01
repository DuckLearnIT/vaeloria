package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.combat.Bulwark.Act;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;

/**
 * Máy cầm khiên để đo cân bằng, chỉ chạy khi gọi bằng lệnh.
 *
 * <p>Lối "kiem" đỡ, dồn lực rồi xả như người chơi thường; "bam" chỉ đánh và né, không đỡ, không chiêu; "chieu:tên" dựng đúng tình huống của một chiêu, lực luôn đầy.
 */
public final class Guarder {
    private final String plan;
    private final boolean human;
    private final Random random = new Random(5);
    private RpgMob foe;
    private MobMove seen;
    private int guardAt = -1;
    private int dropAt = -1;
    private int pressAt = -1;
    private int hold;
    private int lean;
    private int waitUntil;
    private int turn;
    public int blows;

    private record MobMove(int id, int started) {}

    public Guarder(String plan, boolean human) {
        this.plan = plan;
        this.human = human;
    }

    private int late(int spread) {
        return human ? (int) Math.round(Math.abs(random.nextGaussian()) * spread) : 0;
    }

    private void lean(ServerPlayer player, int to) {
        lean = to;
        Bulwark.act(player, Act.LEAN, to);
    }

    private void down(ServerPlayer player) {
        if (dropAt >= 0) {
            dropAt = -1;
            guardAt = -1;
            Bulwark.act(player, Act.DROP, 0);
            lean(player, Bulwark.STILL);
        }
    }

    /** Bấm chuột trái, giữ {@code ticks} nhịp rồi thả. */
    private void press(ServerPlayer player, int ticks) {
        Bulwark.act(player, Act.PRESS, 0);
        pressAt = player.tickCount;
        hold = ticks;
        blows++;
    }

    /** @return -1 lùi ra, 0 đứng lại, 1 cứ áp sát */
    public int tick(ServerPlayer player, RpgMob near) {
        int now = player.tickCount;
        String style = Bulwark.held(player);
        Bulwark.State s = Bulwark.state(player);
        double gap = near.distanceTo(player) - near.getBbWidth() / 2;
        if (pressAt >= 0) {
            if (now - pressAt < hold) {
                return style.equals(Bulwark.FLAIL) || style.equals(Bulwark.AXE) ? 1 : 0;
            }
            Bulwark.act(player, Act.RELEASE, now - pressAt);
            pressAt = -1;
        }
        if (plan.startsWith("chieu:")) {
            s.load = Bulwark.FULL;
            alone(player, near, s, style, plan.substring(6));
            return 1;
        }
        boolean fists = plan.equals("bam");
        boolean danger = human && near.winding() && near.distanceTo(player) < near.move().range() + 1.5;
        if (danger) {
            MobMove move = new MobMove(near.getId(), now - near.moveTick);
            boolean fresh = foe != near || seen == null || Math.abs(seen.started - move.started) > 2;
            if (fresh) {
                foe = near;
                seen = move;
                guardAt = now + Math.max(0, near.windup(near.move()) - near.moveTick - 4 + (int) Math.round(random.nextGaussian() * 2.6));
            }
            boolean red = !near.move().parry() && near.boss();
            if (fists || red || random.nextFloat() < 0.002f) {
                down(player);
                return -1;
            }
            if (style.equals(Bulwark.AXE)) { // giữ chuột trái chờ đòn tới rồi chém trả
                if (now >= guardAt && pressAt < 0 && now >= s.readyAt) {
                    press(player, 9);
                }
                return 0;
            }
            if (now >= guardAt && dropAt < 0) {
                lean(player, near.boss() || !near.move().parry() ? Bulwark.STILL : Bulwark.AHEAD);
                Bulwark.act(player, Act.GUARD, 0);
                dropAt = now + 16;
            }
            return dropAt >= 0 ? 0 : 1;
        }
        if (dropAt >= 0) { // vừa đỡ xong: xả lực ngay từ sau khiên
            boolean struck = s.last > 0 || s.load >= 1;
            if (struck && gap < 3 && now >= s.readyAt && now >= waitUntil && !style.equals(Bulwark.FLAIL) && !style.equals(Bulwark.FIST)) {
                lean(player, style.equals(Bulwark.HAMMER) && s.load >= 2 ? Bulwark.AHEAD : style.equals(Bulwark.HAMMER) ? Bulwark.STILL : Bulwark.STILL);
                press(player, 1);
                waitUntil = now + 2;
                dropAt = now + 1;
                return 0;
            }
            if (now >= dropAt || !near.winding()) {
                down(player);
                waitUntil = now + late(3);
            }
            return 0;
        }
        if (now < waitUntil || now < s.readyAt) {
            return 1;
        }
        if (fists) {
            if (gap < 2.4) {
                press(player, 1);
                waitUntil = now + 1 + late(2);
            }
            return 1;
        }
        switch (style) {
            case Bulwark.HAMMER -> {
                if (s.load >= 3.5f && gap < 3.2) {
                    press(player, 15);
                } else if (gap < 2.4) {
                    press(player, 1);
                }
            }
            case Bulwark.TOWER -> {
                if (s.flung != null) {
                    press(player, 1);
                } else if (s.load >= 2 && gap > 4.5 && gap < 12) {
                    press(player, 13);
                } else if (gap < 3) {
                    press(player, 1);
                }
            }
            case Bulwark.FIST -> {
                if (gap < 1.9) {
                    press(player, ++turn % 5 == 0 && !near.boss() ? 13 : 1);
                }
            }
            case Bulwark.FLAIL -> {
                if (gap < 9) {
                    press(player, 26 + random.nextInt(16));
                }
            }
            default -> {
                if (gap < 2.9) {
                    if (s.load >= 3) {
                        lean(player, Bulwark.LEFT);
                        press(player, 1);
                        lean(player, Bulwark.STILL);
                    } else {
                        press(player, ++turn % 3 == 0 ? 15 : 1);
                    }
                }
            }
        }
        waitUntil = now + 1 + late(2);
        return 1;
    }

    /** Dựng tình huống của một chiêu, đánh vào bia đứng yên. */
    private void alone(ServerPlayer player, RpgMob near, Bulwark.State s, String style, String id) {
        int now = player.tickCount;
        if (now < s.readyAt || now < waitUntil) {
            return;
        }
        if (s.flung != null) {
            press(player, 1);
            return;
        }
        int way = switch (id) {
            case "tra_bua" -> Bulwark.AHEAD;
            case "gat_cua", "quet_chan", "moc_khien" -> Bulwark.LEFT;
            case "tieng_de", "dam_qua_khe", "gam" -> Bulwark.STILL;
            default -> -1;
        };
        if (way >= 0) {
            s.last = id.equals("tra_bua") ? 0.6f : s.last;
            lean(player, way);
            Bulwark.act(player, Act.GUARD, 0);
            press(player, 1);
            Bulwark.act(player, Act.DROP, 0);
            waitUntil = now + 2;
            return;
        }
        switch (id) {
            case "huc_khien" -> {
                s.ranAt = now;
                Bulwark.act(player, Act.GUARD, 0);
                Bulwark.act(player, Act.DROP, 0);
                waitUntil = now + 14;
                blows++;
            }
            case "doi_chuong", "phong_giao", "che_cui" -> press(player, 16);
            case "dong_coc", "nen_dat" -> {
                player.setOnGround(false);
                press(player, 1);
            }
            case "tom_nem" -> press(player, 12);
            case "vat_nga" -> {
                Bulwark.dodge(player, 1);
                press(player, 1);
            }
            case "vong_xich", "xich_nong" -> press(player, 60);
            case "keo_ve" -> press(player, 12);
            case "don_ca_hang" -> {
                lean(player, Bulwark.LEFT);
                press(player, 1);
            }
            case "quang_riu", "cot_chan" -> {
                player.setShiftKeyDown(true);
                player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
                press(player, 16);
            }
            default -> press(player, 1);
        }
    }
}
