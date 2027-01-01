package io.github.ducklearnit.vaeloria.client.music;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Nhạc nền. Ba lớp, lớp sau đè lớp trước: nhạc của nơi đang đứng, nhạc đánh nhau, nhạc của phim cắt cảnh.
 * Lớp bị đè chỉ nhỏ dần về không rồi chạy tiếp trong im lặng, nên hết đánh thì bài cũ trở lại đúng chỗ.
 */
public final class Jukebox {
    private static final Logger LOG = LoggerFactory.getLogger("vaeloria/nhac");
    private static final int SWITCH = 60, FIGHT_IN = 14, FIGHT_OUT = 90;

    private static final Deque<String> RECENT = new ArrayDeque<>();
    private static LocalPlayer listener;
    private static Voice place, fight, film;
    private static String scene = "", wanted = "", foe = "", cue;
    private static int pending, rest = 60, heat, calm;
    private static boolean small;
    private static float duck = 1;

    private Jukebox() {}

    /**
     * Phim cắt cảnh gọi lúc mở màn để đổi sang cảnh nhạc riêng trong music.json, gọi với null lúc hết phim.
     * Cảnh không có bài nào thì trong phim không có nhạc.
     */
    public static void film(String id) {
        cue = id;
    }

    /** @param hushed đêm Tĩnh Miên, không có nhạc nơi chốn. {@code talking}: đang mở hội thoại, nhạc nhỏ lại. */
    public static void tick(Minecraft mc, LocalPlayer player, Predicate<String> story, boolean hushed, boolean talking) {
        if (listener != player) { // vào thế giới khác hoặc vừa hồi sinh: các tiếng cũ đã bị game dọn
            boolean fresh = listener == null || listener.level() != player.level();
            listener = player;
            foe = "";
            heat = calm = 0;
            if (fresh) {
                scene = wanted = "";
                place = fight = film = null;
                cue = null;
                rest = 60;
            }
        }
        place = alive(mc, place);
        fight = alive(mc, fight);
        film = alive(mc, film);
        duck += ((talking ? 0.5f : 1) - duck) * 0.05f;
        if (mc.options.getSoundSourceVolume(SoundSource.MUSIC) <= 0 || mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0) {
            return; // người chơi tắt nhạc thì khỏi giải mã cho tốn máy
        }
        boolean dark = dark(player);
        if (player.tickCount % 10 == 0) {
            look(player, story, hushed, dark);
        }
        if (player.tickCount % 5 == 0) {
            danger(mc, player);
        }
        boolean fighting = !foe.isEmpty() && cue == null;
        film(mc, dark);
        fight(mc, fighting, dark);
        place(mc, cue != null || fighting, dark);
    }

    private static boolean dark(LocalPlayer player) {
        long time = player.level().getDayTime() % 24000;
        return time > 12800 && time < 23000;
    }

    private static Voice alive(Minecraft mc, Voice voice) {
        return voice != null && mc.getSoundManager().isActive(voice) ? voice : null;
    }

    // ---- nơi chốn ----

    private static void look(LocalPlayer player, Predicate<String> story, boolean hushed, boolean dark) {
        Place.Spot spot = hushed ? new Place.Spot("hush", true) : Place.of(player, story);
        if (spot.scene().equals(scene)) {
            pending = 0;
            wanted = scene;
            return;
        }
        if (!spot.scene().equals(wanted)) {
            wanted = spot.scene();
            pending = 0;
        }
        // đứng hẳn trong đó một lúc mới đổi, để đi dọc ranh giới không bị giật nhạc
        pending += 10;
        if (!scene.isEmpty() && pending < (hushed ? 10 : spot.small() ? 40 : 160)) {
            return;
        }
        boolean cut = small || spot.small(); // từ đồng sang rừng thì để bài đang phát chạy hết
        LOG.debug("nơi {} -> {}{}", scene, spot.scene(), cut ? "" : " (bài đang phát chạy hết)");
        scene = spot.scene();
        small = spot.small();
        if (cut) {
            if (place != null && !Score.scene(scene).tracks(dark).contains(place.id)) {
                place.leave(hushed ? 30 : SWITCH);
                place = null;
                rest = 30;
            } else if (place == null) {
                rest = Math.min(rest, 60);
            }
        }
    }

    private static void place(Minecraft mc, boolean covered, boolean dark) {
        if (place != null) {
            place.aim(covered ? 0 : duck * Score.scene(scene).volume(), covered ? FIGHT_IN : FIGHT_OUT);
            return;
        }
        if (covered || scene.isEmpty() || --rest > 0) {
            return;
        }
        Score.Scene now = Score.scene(scene);
        rest = 20 * Mth.nextInt(listener.getRandom(), now.rest()[0], now.rest()[1]);
        place = start(mc, now.tracks(dark), false, 50, scene);
        if (place != null) {
            place.aim(duck * now.volume(), 50);
        }
    }

    // ---- đánh nhau ----

    /** Quái thường phải quần nhau hơn hai giây mới có nhạc, tinh anh và trùm thì có ngay. */
    private static void danger(Minecraft mc, LocalPlayer player) {
        RpgMob worst = null;
        if (player.isAlive() && !player.isSpectator()) {
            for (RpgMob mob : player.level().getEntitiesOfClass(RpgMob.class, player.getBoundingBox().inflate(40, 20, 40))) {
                boolean boss = mob.boss();
                if (mob.isAlive() && (mob.isAggressive() || mob.move() != null) && mob.distanceToSqr(player) < (boss ? 1600 : 400)
                        && (worst == null || mob.kind().rank.ordinal() > worst.kind().rank.ordinal())) {
                    worst = mob;
                }
            }
        }
        if (worst == null) {
            heat = Math.max(0, heat - 2);
            if (!foe.isEmpty() && (calm += 5) >= (player.isAlive() ? 120 : 20)) {
                LOG.debug("hết đánh");
                foe = "";
            }
            return;
        }
        calm = 0;
        heat = Math.min(60, heat + 5);
        Balance.Rank rank = worst.kind().rank;
        if (rank == Balance.Rank.NORMAL && heat < 45) {
            return;
        }
        String next = Score.foe(worst.kind().id(), rank.name().toLowerCase(java.util.Locale.ROOT));
        if (foe.isEmpty() || !next.equals(foe) && rank != Balance.Rank.NORMAL) { // đang đánh trùm mà lính xông vào thì giữ nhạc trùm
            LOG.debug("đánh nhau: {} -> {}", worst.kind().id(), next);
            foe = next;
            if (fight != null) {
                fight.leave(20);
                fight = null;
            }
        }
    }

    private static void fight(Minecraft mc, boolean on, boolean dark) {
        if (on && fight == null) {
            fight = start(mc, Score.scene(foe).tracks(dark), true, FIGHT_IN, foe);
        }
        if (fight != null) {
            if (on) {
                fight.aim(Score.scene(foe).volume(), FIGHT_IN);
            } else if (foe.isEmpty()) {
                fight.leave(FIGHT_OUT);
                fight = null;
            } else {
                fight.aim(0, 20);
            }
        }
    }

    // ---- phim ----

    private static String filming = "";

    private static void film(Minecraft mc, boolean dark) {
        String now = cue == null ? "" : cue;
        if (!now.equals(filming)) {
            if (film != null) {
                film.leave(40);
                film = null;
            }
            filming = now;
            if (!now.isEmpty()) {
                film = start(mc, Score.scene(now).tracks(dark), false, 30, now);
            }
        }
        if (film != null) {
            film.aim(Score.scene(now).volume(), 30);
        }
    }

    // ---- phát ----

    private static Voice start(Minecraft mc, List<String> tracks, boolean loop, int ticks, String why) {
        List<String> choice = new ArrayList<>(tracks);
        if (choice.isEmpty()) {
            return null;
        }
        for (String old : RECENT) { // bài vừa nghe thì để sau, trừ khi chỉ còn nó
            if (choice.size() > 1) {
                choice.remove(old);
            }
        }
        String id = choice.get(listener.getRandom().nextInt(choice.size()));
        RECENT.remove(id);
        RECENT.addFirst(id);
        while (RECENT.size() > 6) {
            RECENT.removeLast();
        }
        Score.Track track = Score.track(id);
        Voice voice = new Voice(id, track, loop);
        voice.aim(1, ticks);
        mc.getSoundManager().play(voice);
        LOG.debug("phát {} ({}) cho cảnh {}", id, track.title(), why);
        return voice;
    }

    /** Một bài đang phát, tự to dần nhỏ dần. */
    private static final class Voice extends AbstractTickableSoundInstance {
        final String id;
        private final float loud;
        private float level, goal, step;
        private boolean leaving;

        Voice(String id, Score.Track track, boolean loop) {
            super(SoundEvent.createVariableRangeEvent(new ResourceLocation(track.sound())), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            this.id = id;
            loud = track.volume();
            looping = loop;
            relative = true;
            attenuation = Attenuation.NONE;
            volume = 0;
        }

        void aim(float to, int ticks) {
            if (!leaving) {
                goal = to;
                step = 1f / ticks;
            }
        }

        void leave(int ticks) {
            aim(0, ticks);
            leaving = true;
        }

        @Override
        public void tick() {
            level += Mth.clamp(goal - level, -step, step);
            volume = loud * level * level; // tai nghe theo cấp nhân, bình phương thì chuyển mượt hơn
            if (leaving && level <= 0.001f) {
                stop();
            }
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    @Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void onListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) Score::load);
        }
    }
}
