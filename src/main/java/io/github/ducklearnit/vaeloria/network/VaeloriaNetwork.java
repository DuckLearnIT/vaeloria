package io.github.ducklearnit.vaeloria.network;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.client.ClientState;
import io.github.ducklearnit.vaeloria.combat.PlayerCombat;
import io.github.ducklearnit.vaeloria.rpg.RpgData;
import io.github.ducklearnit.vaeloria.story.Dialogues;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import io.github.ducklearnit.vaeloria.world.Continent;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/** Kênh mạng của mod. Máy khách chỉ gửi ý định, server quyết định rồi gửi số về để vẽ. */
public final class VaeloriaNetwork {
    /** Đổi số này khi đổi nội dung gói tin, để hai bản mod khác nhau không vào chung thế giới. */
    private static final String PROTOCOL = "8";
    private static final Map<Class<?>, CustomPacketPayload.Type<Packet<?>>> TYPES = new HashMap<>();

    /** Vỏ bọc chung để mọi gói tin của mod đi qua mạng của game. */
    private record Packet<T>(Type<Packet<?>> type, T message) implements CustomPacketPayload {}

    public record Data(CompoundTag tag) {}

    public record Vitals(float stamina, int van, int skill, int element) {}

    public record Toast(Component title, Component detail) {}

    public record Talk(int entity, String npc, String text, List<String> options) {}

    public record Choice(int index) {}

    /** Mở màn hình lò rèn hoặc quầy hàng. */
    public record Open(String screen, String arg) {}

    /** Yêu cầu từ màn hình: mua, bán, rèn, dịch chuyển, theo dõi nhiệm vụ. */
    public record Request(String verb, String arg) {}

    public record Action(PlayerCombat.Move move, float strafe, float forward) {}

    /** Hiệu ứng nhìn thấy: chữ sát thương, vệt chém. */
    public record Effect(String kind, int entity, float amount) {}

    /** Lệnh dàn cảnh: sub (phụ đề, {@code who} là người nói), title, fade, shake, bell. {@code value} là số tick. */
    public record Cue(String kind, String who, String text, int value) {}

    /** Một nét vẽ phép: các điểm x, y theo độ quay camera. {@code as} là mã phép khi đang đặt nét tắt, rỗng là vẽ để ra phép. */
    public record Stroke(String as, float[] points) {}

    /** Các nét đã nhận, phép đang chờ phóng (rỗng là chưa có), độ chuẩn và số tick phép đó còn phải hồi. */
    public record Rune(List<Integer> glyphs, String ready, float accuracy, int rest, int gathered) {}

    /** {@code stones} là số viên đá đang bay quanh, chuột trái sẽ bắn chúng. */
    public record Mana(float mana, float max, int stones) {}

    /** Một hiệu ứng phép cần diễn, xem {@link io.github.ducklearnit.vaeloria.magic.Fx}. */
    public record Show(byte kind, byte one, byte two, net.minecraft.world.phys.Vec3 at, net.minecraft.world.phys.Vec3 to, float size, int time, int entity) {}

    /** Kiếm Sĩ: một việc của tay cầm kiếm, xem {@link io.github.ducklearnit.vaeloria.combat.Blade.Act}. */
    public record Sword(byte act, byte cut, byte hand) {}

    /** Một nhát kiếm cần diễn. {@code flags}: 1 đúng nhịp, 2 cả vòng, 4 chiêu, 8 đòn nặng. {@code typed} là chuỗi nhát đang nối. */
    public record Swing(int entity, byte style, byte cut, byte hand, byte flags, float reach, int time, String art, String typed) {}

    /** Cung Thủ: một việc của tay, xem {@link io.github.ducklearnit.vaeloria.combat.Hunt.Act}. */
    public record Hunting(byte act, int value) {}

    /** Một người đang kéo, bắn, ném hay đặt bẫy, để diễn động tác. */
    public record Aim(int entity, byte what, int value) {}

    /** Ống tên của chính người chơi: đầu tên hay loại bẫy đang chọn, còn mấy cái, dao trong tay, nấc nỏ, số bẫy, kéo nhanh bao nhiêu lần, tuyệt kỹ còn bao lâu. */
    public record Quiver(int pick, int stock, int knives, int notch, float wound, boolean twin, int traps, float haste, int calm, int shots, int wind) {}

    /** Đường dấu chân quanh một ổ quái; không có điểm nào là xóa đi. */
    public record Trail(String id, byte kind, int count, float[] points) {}

    /** Tiên Phong: một việc của tay, xem {@link io.github.ducklearnit.vaeloria.combat.Bulwark.Act}. */
    public record Standing(byte act, int value) {}

    /** Một người đang thủ, đánh, quay xích hay tóm quái, xem {@link io.github.ducklearnit.vaeloria.combat.Bulwark.Show}. */
    public record Stand(int entity, byte what, int value) {}

    private VaeloriaNetwork() {}

    public static void register() {
        toClient(Data.class, (m, b) -> b.writeNbt(m.tag), b -> new Data(b.readNbt()), m -> ClientState.data(m.tag));
        toClient(Vitals.class, (m, b) -> b.writeFloat(m.stamina).writeInt(m.van).writeInt(m.skill).writeInt(m.element),
                b -> new Vitals(b.readFloat(), b.readInt(), b.readInt(), b.readInt()), ClientState::vitals);
        toClient(Toast.class, (m, b) -> {
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(b, m.title);
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(b, m.detail);
        }, b -> new Toast(ComponentSerialization.TRUSTED_STREAM_CODEC.decode(b), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(b)), ClientState::toast);
        toClient(Talk.class, (m, b) -> {
            b.writeVarInt(m.entity).writeUtf(m.npc).writeUtf(m.text);
            b.writeCollection(m.options, FriendlyByteBuf::writeUtf);
        }, b -> new Talk(b.readVarInt(), b.readUtf(), b.readUtf(), b.readList(FriendlyByteBuf::readUtf)), ClientState::talk);
        toClient(Open.class, (m, b) -> b.writeUtf(m.screen).writeUtf(m.arg), b -> new Open(b.readUtf(), b.readUtf()), ClientState::open);
        toClient(Effect.class, (m, b) -> b.writeUtf(m.kind).writeVarInt(m.entity).writeFloat(m.amount), b -> new Effect(b.readUtf(), b.readVarInt(), b.readFloat()), ClientState::effect);
        toClient(Cue.class, (m, b) -> b.writeUtf(m.kind).writeUtf(m.who).writeUtf(m.text).writeVarInt(m.value), b -> new Cue(b.readUtf(), b.readUtf(), b.readUtf(), b.readVarInt()), ClientState::cue);
        toClient(Rune.class, (m, b) -> {
            b.writeCollection(m.glyphs, FriendlyByteBuf::writeVarInt);
            b.writeUtf(m.ready).writeVarInt(m.rest).writeVarInt(m.gathered).writeFloat(m.accuracy);
        }, b -> {
            List<Integer> glyphs = b.readList(FriendlyByteBuf::readVarInt);
            String ready = b.readUtf();
            int rest = b.readVarInt(), gathered = b.readVarInt();
            return new Rune(glyphs, ready, b.readFloat(), rest, gathered);
        }, ClientState::rune);
        toClient(Mana.class, (m, b) -> b.writeVarInt(m.stones).writeFloat(m.mana).writeFloat(m.max), b -> {
            int stones = b.readVarInt();
            return new Mana(b.readFloat(), b.readFloat(), stones);
        }, ClientState::mana);
        toClient(Show.class, (m, b) -> {
            b.writeByte(m.kind).writeByte(m.one).writeByte(m.two);
            b.writeDouble(m.at.x).writeDouble(m.at.y).writeDouble(m.at.z);
            b.writeFloat((float) (m.to.x - m.at.x)).writeFloat((float) (m.to.y - m.at.y)).writeFloat((float) (m.to.z - m.at.z)).writeFloat(m.size);
            b.writeVarInt(m.time).writeVarInt(m.entity + 1);
        }, b -> {
            byte kind = b.readByte(), one = b.readByte(), two = b.readByte();
            net.minecraft.world.phys.Vec3 at = new net.minecraft.world.phys.Vec3(b.readDouble(), b.readDouble(), b.readDouble()), to = at.add(b.readFloat(), b.readFloat(), b.readFloat());
            float size = b.readFloat();
            int time = b.readVarInt();
            return new Show(kind, one, two, at, to, size, time, b.readVarInt() - 1);
        }, ClientState::show);
        toServer(Stroke.class, (m, b) -> {
            b.writeUtf(m.as);
            b.writeVarInt(m.points.length);
            for (float point : m.points) {
                b.writeFloat(point);
            }
        }, b -> {
            String as = b.readUtf(64);
            float[] points = new float[Math.min(512, Math.max(0, b.readVarInt()))];
            for (int i = 0; i < points.length; i++) {
                points[i] = b.readFloat();
            }
            return new Stroke(as, points);
        }, (p, m) -> io.github.ducklearnit.vaeloria.magic.Magic.stroke(p, m.as, m.points));
        toClient(Swing.class, (m, b) -> {
            b.writeVarInt(m.entity).writeByte(m.style).writeByte(m.cut).writeByte(m.hand).writeByte(m.flags);
            b.writeFloat(m.reach);
            b.writeVarInt(m.time).writeUtf(m.art).writeUtf(m.typed);
        }, b -> new Swing(b.readVarInt(), b.readByte(), b.readByte(), b.readByte(), b.readByte(), b.readFloat(), b.readVarInt(), b.readUtf(), b.readUtf()), ClientState::swing);
        toServer(Sword.class, (m, b) -> b.writeByte(m.act).writeByte(m.cut).writeByte(m.hand), b -> new Sword(b.readByte(), b.readByte(), b.readByte()), (p, m) -> {
            var acts = io.github.ducklearnit.vaeloria.combat.Blade.Act.values();
            var cuts = io.github.ducklearnit.vaeloria.core.Cut.values();
            if (m.act >= 0 && m.act < acts.length && m.cut >= 0 && m.cut < cuts.length) {
                io.github.ducklearnit.vaeloria.combat.Blade.act(p, acts[m.act], cuts[m.cut], m.hand);
            }
        });
        toClient(Trail.class, (m, b) -> {
            b.writeUtf(m.id).writeVarInt(m.kind).writeVarInt(m.count).writeVarInt(m.points.length);
            for (float point : m.points) {
                b.writeFloat(point);
            }
        }, b -> {
            String id = b.readUtf();
            byte kind = (byte) b.readVarInt();
            int count = b.readVarInt();
            float[] points = new float[b.readVarInt()];
            for (int i = 0; i < points.length; i++) {
                points[i] = b.readFloat();
            }
            return new Trail(id, kind, count, points);
        }, ClientState::trail);
        toServer(Hunting.class, (m, b) -> b.writeVarInt(m.act).writeVarInt(m.value), b -> new Hunting((byte) b.readVarInt(), b.readVarInt()), (p, m) -> {
            var acts = io.github.ducklearnit.vaeloria.combat.Hunt.Act.values();
            if (m.act >= 0 && m.act < acts.length) {
                io.github.ducklearnit.vaeloria.combat.Hunt.act(p, acts[m.act], m.value);
            }
        });
        toClient(Aim.class, (m, b) -> b.writeVarInt(m.entity).writeVarInt(m.what).writeVarInt(m.value), b -> new Aim(b.readVarInt(), (byte) b.readVarInt(), b.readVarInt()), ClientState::aim);
        toClient(Quiver.class, (m, b) -> b.writeVarInt(m.pick).writeVarInt(m.stock).writeVarInt(m.knives).writeVarInt(m.notch).writeVarInt(m.traps).writeVarInt(m.calm).writeVarInt(m.shots).writeVarInt(m.wind)
                .writeBoolean(m.twin).writeFloat(m.wound).writeFloat(m.haste), b -> {
            int pick = b.readVarInt(), stock = b.readVarInt(), knives = b.readVarInt(), notch = b.readVarInt(), traps = b.readVarInt(), calm = b.readVarInt(), shots = b.readVarInt(), wind = b.readVarInt();
            boolean twin = b.readBoolean();
            float wound = b.readFloat();
            return new Quiver(pick, stock, knives, notch, wound, twin, traps, b.readFloat(), calm, shots, wind);
        }, ClientState::quiver);
        toServer(Standing.class, (m, b) -> b.writeVarInt(m.act).writeVarInt(m.value), b -> new Standing((byte) b.readVarInt(), b.readVarInt()), (p, m) -> {
            var acts = io.github.ducklearnit.vaeloria.combat.Bulwark.Act.values();
            if (m.act >= 0 && m.act < acts.length) {
                io.github.ducklearnit.vaeloria.combat.Bulwark.act(p, acts[m.act], m.value);
            }
        });
        toClient(Stand.class, (m, b) -> b.writeVarInt(m.entity).writeVarInt(m.what).writeVarInt(m.value), b -> new Stand(b.readVarInt(), (byte) b.readVarInt(), b.readVarInt()), ClientState::stand);
        toServer(Choice.class, (m, b) -> b.writeVarInt(m.index), b -> new Choice(b.readVarInt()), (p, m) -> Dialogues.choose(p, m.index));
        toServer(Request.class, (m, b) -> b.writeUtf(m.verb).writeUtf(m.arg), b -> new Request(b.readUtf(64), b.readUtf(256)), Requests::handle);
        toServer(Action.class, (m, b) -> b.writeEnum(m.move).writeFloat(m.strafe).writeFloat(m.forward),
                b -> new Action(b.readEnum(PlayerCombat.Move.class), b.readFloat(), b.readFloat()), (p, m) -> PlayerCombat.act(p, m.move, m.strafe, m.forward));
        ServerPlayConnectionEvents.JOIN.register((connection, sender, server) -> welcome(connection));
    }

    @SuppressWarnings("unchecked")
    private static <T> CustomPacketPayload.Type<Packet<?>> type(Class<T> message, PayloadTypeRegistry<RegistryFriendlyByteBuf> side, BiConsumer<T, RegistryFriendlyByteBuf> encode, Function<RegistryFriendlyByteBuf, T> decode) {
        CustomPacketPayload.Type<Packet<?>> type = new CustomPacketPayload.Type<>(Vaeloria.id("v" + PROTOCOL + "/" + message.getSimpleName().toLowerCase(Locale.ROOT)));
        side.register(type, StreamCodec.of((buffer, packet) -> encode.accept((T) packet.message, buffer), buffer -> new Packet<>(type, decode.apply(buffer))));
        TYPES.put(message, type);
        return type;
    }

    private static <T> void toClient(Class<T> message, BiConsumer<T, RegistryFriendlyByteBuf> encode, Function<RegistryFriendlyByteBuf, T> decode, Consumer<T> handle) {
        CustomPacketPayload.Type<Packet<?>> type = type(message, PayloadTypeRegistry.playS2C(), encode, decode);
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientReceiver.register(type, packet -> handle.accept(message.cast(packet.message)));
        }
    }

    private static <T> void toServer(Class<T> message, BiConsumer<T, RegistryFriendlyByteBuf> encode, Function<RegistryFriendlyByteBuf, T> decode, BiConsumer<ServerPlayer, T> handle) {
        ServerPlayNetworking.registerGlobalReceiver(type(message, PayloadTypeRegistry.playC2S(), encode, decode), (packet, context) -> {
            if (context.player().isAlive()) {
                handle.accept(context.player(), message.cast(packet.message));
            }
        });
    }

    /** Để riêng một lớp vì máy chủ không có phần mạng của máy khách. */
    private static final class ClientReceiver {
        static <P extends CustomPacketPayload> void register(CustomPacketPayload.Type<P> type, Consumer<P> handle) {
            ClientPlayNetworking.registerGlobalReceiver(type, (packet, context) -> handle.accept(packet));
        }

        static void send(CustomPacketPayload packet) {
            if (Minecraft.getInstance().getConnection() != null) {
                ClientPlayNetworking.send(packet);
            }
        }
    }

    private static CustomPacketPayload wrap(Object message) {
        return new Packet<>(TYPES.get(message.getClass()), message);
    }

    /** Máy khách thiếu mod hoặc khác bản thì mời ra, kẻo vào rồi mà chẳng thấy gì. */
    private static void welcome(ServerGamePacketListenerImpl connection) {
        if (!ServerPlayNetworking.canSend(connection, TYPES.get(Data.class))) {
            connection.disconnect(Component.literal("Bản mod Vaeloria trên máy bạn khác với máy chủ."));
        }
    }

    public static void send(ServerPlayer player, Object message) {
        if (player.connection != null) {
            ServerPlayNetworking.send(player, wrap(message));
        }
    }

    public static void sendNear(net.minecraft.world.entity.Entity entity, Object message) {
        if (entity.level().isClientSide) {
            return;
        }
        CustomPacketPayload packet = wrap(message);
        PlayerLookup.tracking(entity).forEach(player -> ServerPlayNetworking.send(player, packet));
        if (entity instanceof ServerPlayer self && !PlayerLookup.tracking(entity).contains(self)) {
            ServerPlayNetworking.send(self, packet);
        }
    }

    public static void sendAround(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 at, double range, Object message) {
        CustomPacketPayload packet = wrap(message);
        PlayerLookup.around(level, at, range).forEach(player -> ServerPlayNetworking.send(player, packet));
    }

    public static void sendToServer(Object message) {
        ClientReceiver.send(wrap(message));
    }

    /** Gửi tiến trình kèm cờ thế giới (thêm đầu "world:") để máy khách vẽ dấu nhiệm vụ. */
    public static void sendData(ServerPlayer player, RpgData data) {
        CompoundTag tag = data.save();
        ListTag flags = tag.getList("flags", Tag.TAG_STRING);
        WorldStory.get(player.serverLevel()).flags().forEach(flag -> flags.add(StringTag.valueOf("world:" + flag)));
        if (Continent.is(player.server.overworld())) {
            flags.add(StringTag.valueOf(Continent.FLAG));
        }
        send(player, new Data(tag));
    }

    public static void toast(ServerPlayer player, Component title, Component detail) {
        send(player, new Toast(title, detail));
    }

    public static void sendDialogue(ServerPlayer player, int entity, String npc, String text, List<String> options) {
        send(player, new Talk(entity, npc, text, options));
    }
}
