package io.github.ducklearnit.vaeloria.client;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.fx.Effects;
import io.github.ducklearnit.vaeloria.core.Element;
import io.github.ducklearnit.vaeloria.magic.Fx;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.network.VaeloriaNetwork;
import io.github.ducklearnit.vaeloria.npc.FilmActor;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.registry.ModEntities;
import io.github.ducklearnit.vaeloria.story.Films;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Cutscene, phía máy khách: máy quay, diễn viên, ai lên hình ai không. Người chơi thật đứng yên ở chỗ cũ, chỉ con mắt được dời đi.
 * Đồng hồ chạy theo máy khách và được kéo nhẹ về đồng hồ của máy chủ, nên hình và các việc trong thế giới luôn khớp.
 */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID, value = Dist.CLIENT)
final class Film {
    /** Số tick màn tối dần rồi sáng dần ở hai đầu cảnh. */
    private static final int CUT = 8;
    private static final int SLOW = Integer.getInteger("vaeloria.slow", 1);

    static String id;
    private static Films.Film film;
    private static float now;
    private static float rate = 1;
    private static int silence;
    private static boolean still;
    /** Sau cảnh: màn đen còn phủ bao nhiêu tick nữa. */
    private static int outro;
    private static float black;
    private static float blackOld;
    private static final Map<String, FilmRole> ROLES = new LinkedHashMap<>();
    private static final Map<Entity, Boolean> HIDDEN = new java.util.IdentityHashMap<>();
    private static final List<ClientState.Notice> LATER = new ArrayList<>();
    private static final java.util.Set<Entity> BLOCKING = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private static int take = -1;
    private static int sparks;
    private static int noises;
    private static Entity eye;
    private static boolean filming;
    private static float yaw, pitch, roll, fov;
    private static Object world;
    static String vote = "";

    private Film() {}

    static boolean on() {
        return film != null;
    }

    /** Đang nhìn qua máy quay, không phải qua mắt người chơi. */
    static boolean filming() {
        return filming;
    }

    static float seconds(float partial) {
        return (now + (still ? 0 : partial * rate)) / 20f;
    }

    static List<Films.Mist> mists() {
        return film == null || film.mists() == null ? List.of() : film.mists();
    }

    /** Các lệnh của máy chủ, {@code false} nếu không phải việc của cảnh quay. */
    static boolean cue(VaeloriaNetwork.Cue cue) {
        switch (cue.kind()) {
            case "film" -> {
                try {
                    start(cue.text(), false, 0);
                } catch (RuntimeException broken) { // cảnh hỏng thì coi như đã bỏ qua, không được làm sập game
                    com.mojang.logging.LogUtils.getLogger().error("Không quay được cảnh {}", cue.text(), broken);
                    clear();
                    Curtain.down = false;
                    VaeloriaNetwork.sendToServer(new VaeloriaNetwork.Request("film_skip", ""));
                }
            }
            case "film_still" -> start(cue.text(), true, cue.value());
            case "film_at" -> {
                if (cue.text().equals(id)) {
                    silence = 0;
                    rate = Mth.clamp(1 + (cue.value() - now) * 0.03f, 0.6f, 1.5f);
                    if (Math.abs(cue.value() - now) > 50) {
                        now = cue.value();
                    }
                }
            }
            case "film_vote" -> vote = cue.value() / 100 + "/" + cue.value() % 100;
            case "film_end" -> {
                if (cue.text().equals(id)) {
                    stop();
                }
            }
            case "film_sound" -> sound(cue.text(), cue.value() / 100f, 1);
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void sound(String name, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(ResourceLocation.tryParse(name), SoundSource.RECORDS, volume, pitch,
                SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    /** Tiếng bước chân của diễn viên, theo đúng nhịp chân và loại nền đang bước. */
    private static void steps(Minecraft mc) {
        for (FilmRole role : ROLES.values()) {
            int step = (int) (role.walked / 0.95f);
            if (step != role.step && role.shown && !role.prop() && role.beast == null) {
                double far = role.at.distanceTo(eye.position());
                if (far < 18 && role.speed > 0.4f) {
                    net.minecraft.world.level.block.SoundType type = mc.level.getBlockState(net.minecraft.core.BlockPos.containing(role.at.x, role.at.y - 0.3, role.at.z)).getSoundType();
                    sound(type.getStepSound().getLocation().toString(), (float) (0.3 * (1 - far / 18)), type.getPitch() * (0.95f + 0.1f * mc.level.random.nextFloat()));
                }
            }
            role.step = step;
        }
    }

    private static void start(String name, boolean frozen, int at) {
        Minecraft mc = Minecraft.getInstance();
        Films.reload();
        Films.Film next = Films.get(name);
        if (next == null || mc.player == null || mc.level == null) {
            return;
        }
        if (film != null) {
            clear();
        }
        id = name;
        film = next;
        world = mc.level;
        now = at;
        rate = 1;
        silence = 0;
        still = frozen;
        outro = 0;
        sparks = 0;
        noises = 0;
        vote = "";
        Curtain.down = true;
        mc.player.closeContainer();
        mc.setScreen(new FilmScreen());
        eye = new net.minecraft.world.entity.Marker(EntityType.MARKER, mc.level);
        int key = -7000;
        for (Map.Entry<String, Films.Cast> entry : film.cast().entrySet()) {
            FilmActor actor = new FilmActor(ModEntities.FILM_ACTOR.get(), mc.level);
            actor.setId(key--);
            FilmRole role = new FilmRole(entry.getValue(), actor, mc.player);
            actor.role = role;
            ROLES.put(entry.getKey(), role);
            role.place(at / 20f, ROLES);
            actor.setPos(role.at);
            mc.level.putNonPlayerEntity(actor.getId(), actor);
        }
        if (film.music() != null) {
            Ambience.score(film.music());
        }
        if (frozen) {
            filming = true;
            mc.setCameraEntity(eye);
            black = blackOld = 0;
        }
        slow(SLOW);
    }

    /** Đang đứng hình để soi khung: bấm phím nào cũng thoát. */
    static boolean dismiss() {
        if (still) {
            clear();
            outro = 0;
            black = blackOld = 0;
            Curtain.down = false;
        }
        return still;
    }

    /** Trả lại mọi thứ. Màn đen giữ thêm một nhịp để che lúc con mắt về lại chỗ người chơi. */
    private static void stop() {
        boolean was = film != null;
        clear();
        if (was) {
            outro = CUT + 10;
            black = blackOld = 1;
        }
    }

    private static void clear() {
        Minecraft mc = Minecraft.getInstance();
        ROLES.values().forEach(role -> {
            if (mc.level != null && mc.level.getEntity(role.actor.getId()) == role.actor) {
                mc.level.removeEntity(role.actor.getId(), Entity.RemovalReason.DISCARDED);
            }
        });
        ROLES.clear();
        HIDDEN.forEach((entity, invisible) -> entity.setInvisible(invisible));
        HIDDEN.clear();
        BLOCKING.clear();
        take = -1;
        film = null;
        id = null;
        filming = false;
        eye = null;
        if (mc.player != null) {
            mc.setCameraEntity(mc.player);
        }
        long stamp = System.currentTimeMillis();
        LATER.forEach(notice -> ClientState.NOTICES.add(new ClientState.Notice(notice.title(), notice.detail(), stamp)));
        LATER.clear();
        Ambience.score(null);
        if (mc.screen instanceof FilmScreen) {
            mc.setScreen(null);
        }
        slow(1);
    }

    /** Dựng video trên máy yếu: cả game chạy chậm lại {@code times} lần rồi tua nhanh khi ghép phim. Chỉ dùng với -Dvaeloria.slow. */
    private static void slow(int times) {
        if (SLOW > 1) {
            net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(net.minecraft.client.Timer.class,
                    net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getInstance(), "f_90991_"), 50f * times, "f_92521_");
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) throws InterruptedException {
        if (SLOW > 1 && film != null && event.phase == TickEvent.Phase.END) {
            Thread.sleep(50L * SLOW - 10);
        }
    }

    // ---- nhịp

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (film != null && (mc.level == null || mc.player == null || mc.level != world)) {
            clear(); // rời thế giới giữa cảnh
            Curtain.down = false;
            outro = 0;
            return;
        }
        if (mc.level == null) {
            Curtain.down = false;
            outro = 0;
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        blackOld = black;
        if (film == null) {
            outro = Math.max(0, outro - 1);
            black = outro > CUT ? 1 : outro / (float) CUT;
            if (Curtain.down && outro == 0 && !FilmScreen.holding()) { // phím bỏ qua còn đang đè thì chưa trả phím cho game
                Curtain.down = false;
            }
            return;
        }
        if (!still) {
            now += rate;
            if (++silence > 200) { // máy chủ im hẳn, đừng để người chơi kẹt trong cảnh
                stop();
                return;
            }
        }
        float end = film.ticks();
        black = still ? 0 : now < CUT ? now / CUT : now < 2 * CUT ? 2 - now / CUT : now > end - CUT ? Math.min(1, (now - end + CUT) / (CUT - 1)) : 0;
        for (float[] fade : film.fades() == null ? List.<float[]>of() : film.fades()) {
            float t = now / 20f - fade[0];
            black = Math.max(black, t < 0 ? 0 : t < fade[1] ? t / fade[1] : t < fade[1] + fade[2] ? 1 : Mth.clamp(1 - (t - fade[1] - fade[2]) / fade[3], 0, 1));
        }
        if (!filming && now >= CUT) {
            filming = true;
            mc.setCameraEntity(eye);
        }
        if (mc.screen == null) {
            mc.setScreen(new FilmScreen());
        }
        while (!ClientState.NOTICES.isEmpty()) {
            LATER.add(ClientState.NOTICES.poll()); // thông báo nhiệm vụ để dành tới hết cảnh
        }
        if (filming) {
            hide(mc);
        }
        List<Films.Noise> heard = film.noises() == null ? List.of() : film.noises();
        while (!still && noises < heard.size() && heard.get(noises).t() <= now / 20f) {
            Films.Noise n = heard.get(noises++);
            if (n.id().equals("nhac_tat")) {
                Ambience.score("none");
            } else if (now / 20f - n.t() < 1) {
                sound(n.id(), n.volume(), n.pitch() == 0 ? 1 : n.pitch());
            }
        }
        if (filming && !still) {
            steps(mc);
        }
        List<Films.Spark> list = film.sparks() == null ? List.of() : film.sparks();
        while (sparks < list.size() && list.get(sparks).t() <= now / 20f) {
            Films.Spark s = list.get(sparks++);
            Vec3 at = new Vec3(s.at()[0], s.at()[1], s.at()[2]), to = s.to() == null ? at : new Vec3(s.to()[0], s.to()[1], s.to()[2]);
            Effects.show(new VaeloriaNetwork.Show((byte) Fx.Kind.valueOf(s.kind()).ordinal(), (byte) Element.valueOf(s.element()).ordinal(), (byte) -1, at, to, s.size(), s.time(), -1));
        }
    }

    // ---- ai lên hình

    private static boolean offstage(Entity entity) {
        return BLOCKING.contains(entity) || entity instanceof Player || entity instanceof RpgMob && !film.mobs() || entity == Minecraft.getInstance().player.getVehicle()
                || entity instanceof NpcEntity npc && film.hide() != null && film.hide().contains(npc.npcId())
                || entity instanceof io.github.ducklearnit.vaeloria.rules.LanternHorse horse && horse.distanceToSqr(Minecraft.getInstance().player) < 64;
    }

    /** Mỗi máy quay một lần: dân đứng chắn trước ống kính hoặc đứng trùng chỗ diễn viên thì tránh đi, tới máy sau lại hiện. */
    private static void clearLens(Minecraft mc) {
        Films.Shot shot = film.shots().get(take);
        BLOCKING.clear();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof net.minecraft.world.entity.LivingEntity) || entity instanceof RpgMob) {
                continue;
            }
            Vec3 body = entity.position().add(0, entity.getBbHeight() * 0.55, 0);
            boolean blocks = ROLES.values().stream().anyMatch(role -> role.shown && !role.prop() && role.at.distanceToSqr(entity.position()) < 0.5);
            for (int i = 0; i <= 8 && !blocks; i++) {
                Vec3 at = along(shot.path(), i / 8f), look = along(shot.look(), i / 8f), d = look.subtract(at);
                double far = d.length(), u = Mth.clamp(body.subtract(at).dot(d) / (far * far), 0, Math.min(1, 7 / far));
                Vec3 off = at.add(d.scale(u)).subtract(body);
                double reach = 0.55 + 0.75 * Math.max(0, 1 - u * far / 3); // càng sát máy càng phải thoáng
                Vec3 near = body.subtract(at);
                blocks = near.length() < 2.6 && near.dot(d) > 0 || Math.hypot(off.x, off.z) < reach && Math.abs(off.y) < entity.getBbHeight() * 0.6 + 0.3 && u * far < far - 0.5;
            }
            if (blocks) {
                BLOCKING.add(entity);
            }
        }
    }

    private static void hide(Minecraft mc) {
        HIDDEN.entrySet().removeIf(entry -> {
            boolean back = !offstage(entry.getKey());
            if (back) {
                entry.getKey().setInvisible(entry.getValue());
            }
            return back;
        });
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (offstage(entity)) {
                HIDDEN.putIfAbsent(entity, entity.isInvisible());
                entity.setInvisible(true); // bỏ cả bóng đổ dưới chân
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (filming && film != null && offstage(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHand(RenderHandEvent event) {
        if (filming) {
            event.setCanceled(true);
        }
    }

    /** Giao diện thường tắt hẳn khi đang quay; chữ của cảnh do FilmScreen vẽ. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGui(RenderGuiEvent.Pre event) {
        if (filming) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGuiDone(RenderGuiEvent.Post event) {
        if (film == null && outro > 0) {
            veil(event.getGuiGraphics(), event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight(), event.getPartialTick());
        }
    }

    static void veil(net.minecraft.client.gui.GuiGraphics g, int width, int height, float partial) {
        float a = Mth.lerp(partial, blackOld, black);
        if (a > 0.004f) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            g.fill(0, 0, width, height, (int) (Mth.clamp(a, 0, 1) * 255) << 24);
            g.pose().popPose();
        }
    }

    // ---- máy quay

    @SubscribeEvent
    public static void onFrame(TickEvent.RenderTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.START || film == null || eye == null || mc.level == null || mc.player == null) {
            return;
        }
        float t = seconds(mc.isPaused() ? 0 : event.renderTickTime);
        ROLES.values().forEach(role -> role.place(t, ROLES));
        ROLES.values().forEach(role -> {
            role.actor.setPos(role.at);
            role.actor.setOldPosAndRot();
        });
        aim(t);
    }

    private static void aim(float t) {
        List<Films.Shot> shots = film.shots();
        int i = 0;
        while (i + 1 < shots.size() && shots.get(i + 1).t() <= t) {
            i++;
        }
        Films.Shot shot = shots.get(i);
        if (take != i) {
            take = i;
            clearLens(Minecraft.getInstance());
            if (filming) {
                hide(Minecraft.getInstance());
            }
        }
        float end = i + 1 < shots.size() ? shots.get(i + 1).t() : film.length();
        float k = Mth.clamp((t - shot.t()) / Math.max(0.01f, end - shot.t()), 0, 1), raw = k;
        switch (shot.ease() == null ? "" : shot.ease()) {
            case "inout" -> k = k * k * (3 - 2 * k);
            case "out" -> k = 1 - (1 - k) * (1 - k);
            case "in" -> k = k * k;
            default -> { }
        }
        Vec3 at = along(shot.path(), k), look = along(shot.look(), k), d = look.subtract(at);
        float hand = shot.hand();
        yaw = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90 + hand * (Mth.sin(t * 1.3f) * 0.6f + Mth.sin(t * 2.9f + 1) * 0.25f);
        pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))) + hand * (Mth.sin(t * 1.7f + 2) * 0.45f + Mth.sin(t * 3.7f) * 0.18f);
        roll = shot.roll() == null ? 0 : Mth.lerp(k, shot.roll()[0], shot.roll()[shot.roll().length - 1]);
        fov = shot.fov() == null ? 55 : Mth.lerp(k, shot.fov()[0], shot.fov()[shot.fov().length - 1]);
        eye.setPos(at);
        eye.setYRot(yaw);
        eye.setXRot(pitch);
        eye.setOldPosAndRot();
    }

    /** Đường cong mượt đi qua mọi điểm (Catmull-Rom), chia đều theo độ dài để máy không lúc nhanh lúc chậm. */
    private static Vec3 along(double[][] points, float k) {
        int n = points.length - 1;
        if (n == 0) {
            return new Vec3(points[0][0], points[0][1], points[0][2]);
        }
        double total = 0;
        double[] length = new double[n];
        for (int i = 0; i < n; i++) {
            length[i] = Math.max(1e-3, Math.sqrt(Math.pow(points[i + 1][0] - points[i][0], 2) + Math.pow(points[i + 1][1] - points[i][1], 2) + Math.pow(points[i + 1][2] - points[i][2], 2)));
            total += length[i];
        }
        double want = k * total;
        int i = 0;
        while (i < n - 1 && want > length[i]) {
            want -= length[i++];
        }
        float u = (float) Mth.clamp(want / length[i], 0, 1);
        double[] a = points[Math.max(0, i - 1)], b = points[i], c = points[i + 1], d = points[Math.min(n, i + 2)];
        double[] out = new double[3];
        for (int j = 0; j < 3; j++) {
            // Tiếp tuyến tính theo độ dài từng đoạn, để chỗ nối đoạn dài với đoạn ngắn không bị giật.
            double before = i == 0 ? length[i] : length[i - 1], after = i == n - 1 ? length[i] : length[i + 1];
            double m0 = i == 0 ? c[j] - b[j] : (c[j] - a[j]) / (before + length[i]) * length[i], m1 = i == n - 1 ? c[j] - b[j] : (d[j] - b[j]) / (length[i] + after) * length[i];
            double u2 = u * u, u3 = u2 * u;
            out[j] = (2 * u3 - 3 * u2 + 1) * b[j] + (u3 - 2 * u2 + u) * m0 + (-2 * u3 + 3 * u2) * c[j] + (u3 - u2) * m1;
        }
        return new Vec3(out[0], out[1], out[2]);
    }

    /** Chạy trước các bộ rung màn hình, để chúng rung trên góc máy này. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        if (filming) {
            event.setYaw(yaw);
            event.setPitch(pitch);
            event.setRoll(roll);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (filming) {
            event.setFOV(fov);
        }
    }
}
