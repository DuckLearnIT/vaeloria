package io.github.ducklearnit.vaeloria.combat;

import io.github.ducklearnit.vaeloria.combat.Hunt.Act;
import io.github.ducklearnit.vaeloria.core.Breath;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Máy cầm cung để đo cân bằng, chỉ chạy khi gọi bằng lệnh.
 *
 * <p>Lối "ban" ngắm thân, "dau" ngắm đầu, "voi" thả ngay khi dây vừa căng; "chieu:tên" dựng đúng tình huống của một chiêu rồi bắn. Thêm "!" là luôn bắn trượt nhịp thở.
 */
public final class Marksman {
    private final String plan;
    private final boolean human;
    private final Random random = new Random(11);
    private int startAt = -1;
    private int want;
    private int waitUntil;
    private boolean placed;
    public int shots;

    public Marksman(String plan, boolean human) {
        this.plan = plan;
        this.human = human;
    }

    private String art() {
        return plan.startsWith("chieu:") ? plan.substring(6) : "";
    }

    /** Ngắm vào một chỗ trên con quái, tay người thì lệch một chút. */
    private void aim(ServerPlayer player, RpgMob mob, boolean head, double speed) {
        Vec3 at = head ? mob.spots().middle(mob.position(), mob.yBodyRot) : mob.position().add(0, mob.getBbHeight() * 0.58, 0);
        Vec3 to = at.subtract(player.getEyePosition());
        double time = to.length() / speed, lead = human ? 0.8 : 1;
        to = to.add(mob.getDeltaMovement().multiply(1, 0, 1).scale(time * lead)).add(0, 0.016 * time * time + 0.05, 0);
        float yaw = (float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90, pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
        if (human) {
            yaw += random.nextGaussian() * 1.1;
            pitch += random.nextGaussian() * 1.1;
        }
        player.setYRot(yaw);
        player.setXRot(Mth.clamp(pitch, -89, 89));
    }

    public void tick(ServerPlayer player, RpgMob mob) {
        int now = player.tickCount;
        String style = Hunt.held(player), art = art();
        Hunt.State s = Hunt.state(player);
        if (now < waitUntil) {
            return;
        }
        boolean head = plan.startsWith("dau") || art.equals("ten_noi_ten");
        switch (style) {
            case Hunt.BOW, Hunt.SHORT, Hunt.TRAP -> {
                if (style.equals(Hunt.TRAP) && !placed && human) { // đặt sẵn vài cái bẫy trước khi nó tới
                    placed = true;
                    for (int i = 0; i < 2; i++) {
                        s.readyAt = 0;
                        PlayerCombat.state(player).stamina = Math.max(40, PlayerCombat.state(player).stamina);
                        player.setXRot(28 + i * 14);
                        s.trap = 0;
                        player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
                        Hunt.act(player, Act.DRAW, 0);
                        player.setPose(net.minecraft.world.entity.Pose.STANDING);
                    }
                    waitUntil = now + 14;
                    return;
                }
                if (art.equals("da_lui")) {
                    aim(player, mob, false, 3);
                    Hunt.act(player, Act.LEFT, 0);
                    shots++;
                    waitUntil = now + 17;
                    return;
                }
                if (style.equals(Hunt.BOW) && human && mob.distanceTo(player) < 2.4 + mob.getBbWidth() / 2 && now >= s.readyAt) {
                    aim(player, mob, false, 3);
                    int was = s.readyAt;
                    Hunt.act(player, Act.LEFT, 0);
                    if (s.readyAt != was) {
                        startAt = -1;
                        waitUntil = now + 9;
                        return;
                    }
                }
                Breath breath = Breath.of(style).faster(Math.max(1, hasteOf(s, now)));
                if (startAt < 0 || s.drawAt < 0) {
                    if (now < s.readyAt) {
                        return;
                    }
                    Hunt.act(player, Act.DRAW, 0);
                    startAt = now;
                    float turn = art.equals("nin_tho") || art.equals("ba_ngon") ? 1.5f : 0.5f;
                    want = plan.startsWith("voi") || plan.endsWith("!") ? breath.draw() : breath.draw() + Math.round(breath.breath() * turn) + (human ? (int) Math.round(random.nextGaussian() * 2.2) : 0);
                    return;
                }
                if (now - startAt < want) {
                    return;
                }
                aim(player, mob, head, style.equals(Hunt.TRAP) ? 2.4 : style.equals(Hunt.SHORT) ? 2.5 : 3.1);
                setUp(player, s, art, now);
                Hunt.act(player, Act.LOOSE, now - startAt);
                player.setPose(net.minecraft.world.entity.Pose.STANDING);
                startAt = -1;
                shots++;
            }
            case Hunt.KNIFE -> {
                aim(player, mob, head, 2.1);
                int have = Hunt.inHand(s);
                boolean fan = !plan.equals("ban") && !art.equals("phi_thang");
                if (have == 0 || have < 2 && fan) {
                    Hunt.act(player, Act.LEFT, 0);
                    waitUntil = now + 8;
                    return;
                }
                if (s.drawAt < 0) {
                    Hunt.act(player, Act.DRAW, 0);
                    startAt = now;
                    want = fan ? Hunt.FAN + 1 : 2;
                    return;
                }
                if (now - startAt >= want && now >= s.readyAt) {
                    Hunt.act(player, Act.LOOSE, now - startAt);
                    shots++;
                }
            }
            case Hunt.CROSS -> {
                int to = switch (art) {
                    case "ban_gan" -> 1;
                    case "pha_giap" -> 2;
                    default -> 3;
                };
                if (s.notch >= to && !(art.equals("hai_canh") && !s.twin)) {
                    Hunt.act(player, Act.LOOSE, 0);
                    aim(player, mob, head, 3.4);
                    setUp(player, s, art, now);
                    Hunt.act(player, Act.LEFT, 0);
                    waitUntil = now + 7;
                    shots++;
                    return;
                }
                if (s.drawAt < 0) {
                    Hunt.act(player, Act.DRAW, 0);
                    return;
                }
                if (!s.missed && s.notch < 3 && (!human || random.nextFloat() < 0.45f) && Math.abs(s.wound - Hunt.NOTCHES[s.notch]) < 2 && !plan.startsWith("voi")) { // bấm theo nhịp
                    Hunt.act(player, Act.LEFT, 0);
                }
            }
            default -> { }
        }
    }

    private static float hasteOf(Hunt.State s, int now) {
        return now < s.windUntil ? 2 : now < s.calmUntil && s.calm > 0 ? 1.6f : 1;
    }

    /** Dựng đúng hoàn cảnh để chiêu ra, vì máy đứng yên một chỗ. */
    private static void setUp(ServerPlayer player, Hunt.State s, String art, int now) {
        switch (art) {
            case "quy_ban", "xuyen_hang" -> player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
            case "cau_vong" -> player.setXRot(-62);
            case "ba_mui_lien" -> dodge(s, now, '<');
            case "xoay_nguoi" -> dodge(s, now, '^');
            case "giat_lui" -> dodge(s, now, 'v');
            case "nhay_ban" -> player.setOnGround(false);
            case "truot_goi" -> s.slideUntil = now + 10;
            case "chay_vong" -> s.step = new Vec3(0.2, 0, 0);
            default -> { }
        }
    }

    private static void dodge(Hunt.State s, int now, char way) {
        s.dodgedAt = now - 3;
        s.dodged = way;
    }
}
