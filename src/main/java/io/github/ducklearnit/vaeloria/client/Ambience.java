package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.music.Jukebox;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.platform.SubscribeEvent;
import io.github.ducklearnit.vaeloria.platform.TickEvent;
import io.github.ducklearnit.vaeloria.platform.client.PlaySoundEvent;
import io.github.ducklearnit.vaeloria.story.Flags;
import io.github.ducklearnit.vaeloria.world.Continent;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;

/** Âm thanh nền theo nơi đứng: gió, suối, dế đêm, chim ngày, cối xay, chợ. Nhạc nằm ở {@link Jukebox}. Mọi âm ở đây đều tự tổng hợp cho mod. */
final class Ambience {
    private static final Loop[] LOOPS = new Loop[7];
    private static final String[] NAMES = {"wind", "river", "crickets", "mill", "windmill", "market", "drone"};
    private static final float[] LEVEL = new float[7];
    private static final String[] MARKETS = {"lantern_tree", "market_dongvang", "market_benlieu", "market_bachthanh", "bt_plaza"};
    /** Âm lượng của guồng nước và cối gió gần nhất, do phần vẽ bánh báo về. */
    private static final float[] WHEEL = new float[2];
    private static LocalPlayer listener;
    private static int birds = 100;
    private static float water;

    /** Có mod AmbientSounds thì gió, dế và chim để mod đó lo. Mod đó không có tiếng sông suối nên tiếng nước vẫn là của mình. */
    private static final boolean QUIET = FabricLoader.getInstance().isModLoaded("ambientsounds");

    private Ambience() {}

    /** Nhạc của cutscene thay nhạc đang chạy, tên là một cảnh nhạc trong music.json; null là trả lại như thường. {@code "none"} là lặng nhạc. */
    static void score(String track) {
        Jukebox.film(track);
    }

    static void wheel(net.minecraft.world.phys.Vec3 at, boolean water, float speed) {
        if (listener != null) {
            int slot = water ? 0 : 1;
            WHEEL[slot] = Math.max(WHEEL[slot], Math.min(1, speed / 18) * (1 - (float) Math.sqrt(at.distanceToSqr(listener.position())) / (water ? 26f : 34f)));
        }
    }

    private static SoundEvent sound(String id) {
        return SoundEvent.createVariableRangeEvent(Vaeloria.id(id));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase != TickEvent.Phase.END || player == null || mc.level == null || mc.isPaused()) {
            return;
        }
        if (listener != player) { // vào thế giới khác hoặc vừa hồi sinh
            listener = player;
            java.util.Arrays.fill(LOOPS, null);
        }
        if (!Continent.is(mc.level)) { // thế giới thường giữ tiếng và nhạc của game gốc
            return;
        }
        BlockPos pos = player.blockPosition();
        RandomSource random = mc.level.random;
        float sky = mc.level.getBrightness(LightLayer.SKY, pos.above()) / 15f;
        long time = mc.level.getDayTime() % 24000;
        boolean day = time < 12500 || time > 23000;
        WorldMap map = WorldMap.get();
        if (player.tickCount % 10 == 0) {
            water = 0;
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 4, r = 5 + i / 8 * 6;
                if (map.height(pos.getX() + (int) (Math.cos(a) * r), pos.getZ() + (int) (Math.sin(a) * r)) < WorldMap.SEA_LEVEL - 1) {
                    water = Math.max(water, 1 - i / 8 * 0.3f);
                }
            }
            water *= Math.max(0, 1 - Math.abs(player.getY() - WorldMap.SEA_LEVEL) / 22f) * (0.35f + 0.65f * sky);
        }
        LEVEL[0] = sky * net.minecraft.util.Mth.clamp((float) (player.getY() - 82) / 80f, 0.06f, 0.8f);
        LEVEL[1] = water * 0.24f;
        boolean hushed = ClientState.world("mist") || ClientState.world("den_roi");
        LEVEL[2] = day || hushed ? 0 : sky * 0.28f;
        if (QUIET) {
            LEVEL[0] = LEVEL[2] = 0;
            if (player.tickCount % 20 == 0) {
                Wilds.mute(hushed);
            }
        }
        LEVEL[3] = WHEEL[0] * 0.38f;
        LEVEL[4] = WHEEL[1] * 0.42f;
        WHEEL[0] *= 0.97f;
        WHEEL[1] *= 0.97f;
        LEVEL[5] = 0;
        if (day && !mc.level.isRaining() || ClientState.world("le_dang") || !ClientState.world("le_xong") && !hushed) {
            for (String market : MARKETS) {
                var at = NpcData.position(market);
                boolean asleep = market.equals("lantern_tree") && ClientState.world("morning") && !ClientState.world("w1");
                if (at != null && !asleep) {
                    LEVEL[5] = Math.max(LEVEL[5], 0.42f * (1 - (float) Math.sqrt(at.distanceToSqr(player.position())) / 34f));
                }
            }
        }
        var deep = NpcData.position("ham3");
        LEVEL[6] = deep != null && player.getY() < 64 && Math.hypot(player.getX() - deep.x, player.getZ() - deep.z) < 75 ? 0.3f : hushed ? 0.25f : 0;
        for (int i = 0; i < LOOPS.length; i++) {
            if (LEVEL[i] > 0.02f && (LOOPS[i] == null || LOOPS[i].isStopped())) {
                LOOPS[i] = new Loop(sound("ambient." + NAMES[i]), i, player);
                mc.getSoundManager().play(LOOPS[i]);
            }
        }
        if (!QUIET && day && sky > 0.6f && !hushed && --birds <= 0) {
            birds = 60 + random.nextInt(200);
            mc.getSoundManager().play(new SimpleSoundInstance(sound("ambient.bird"), SoundSource.AMBIENT, 0.35f, 0.85f + random.nextFloat() * 0.35f, random,
                    player.getX() + random.nextInt(25) - 12, player.getY() + 5 + random.nextInt(6), player.getZ() + random.nextInt(25) - 12));
        }
        Jukebox.tick(mc, player, Flags.world(mc.level, ClientState::world), hushed, mc.screen instanceof DialogueScreen);
    }

    /** Nhạc gốc của game nhường chỗ cho nhạc của từng nơi. */
    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound != null && Continent.is(Minecraft.getInstance().level) && sound.getSource() == SoundSource.MUSIC && sound.getLocation().getNamespace().equals("minecraft")) {
            event.setSound(null);
        }
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final int slot;
        private final LocalPlayer player;

        Loop(SoundEvent event, int slot, LocalPlayer player) {
            super(event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
            this.slot = slot;
            this.player = player;
            looping = true;
            relative = true;
            attenuation = Attenuation.NONE;
            volume = 0.01f;
        }

        @Override
        public void tick() {
            if (player.isRemoved() || volume < 0.012f && LEVEL[slot] < 0.02f) {
                stop();
                return;
            }
            volume += (LEVEL[slot] - volume) * 0.04f;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }
}
