package io.github.ducklearnit.vaeloria.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.magic.Bench;
import io.github.ducklearnit.vaeloria.magic.Magic;
import io.github.ducklearnit.vaeloria.magic.Spell;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import io.github.ducklearnit.vaeloria.story.Encounters;
import io.github.ducklearnit.vaeloria.story.Quests;
import io.github.ducklearnit.vaeloria.story.WorldStory;
import io.github.ducklearnit.vaeloria.world.BakedRebuild;
import io.github.ducklearnit.vaeloria.world.WorldMap;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lệnh thử nghiệm, chỉ dành cho người có quyền cheat. */
@Mod.EventBusSubscriber(modid = Vaeloria.MOD_ID)
public final class RpgDebugCommand {
    private RpgDebugCommand() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("rpgdebug")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("where")
                        .executes(RpgDebugCommand::where))
                .then(Commands.literal("tp")
                        .then(Commands.argument("pos", Vec3Argument.vec3())
                                .executes(RpgDebugCommand::teleport))
                        .then(Commands.argument("place", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(NpcData.anchors().keySet(), builder))
                                .executes(RpgDebugCommand::teleportToTown)))
                .then(Commands.literal("rebuild")
                        .then(Commands.argument("chunks", IntegerArgumentType.integer(0, 12))
                                .executes(RpgDebugCommand::rebuild)))
                .then(Commands.literal("phim") // chạy một cutscene; thêm số tick thì đứng hình ở đó để soi khung
                        .then(Commands.argument("film", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(io.github.ducklearnit.vaeloria.story.Films.names(), builder))
                                .executes(context -> {
                                    io.github.ducklearnit.vaeloria.story.Director.replay(context.getSource().getLevel(), StringArgumentType.getString(context, "film"));
                                    return 1;
                                })
                                .then(Commands.argument("tick", IntegerArgumentType.integer(0, 2000)).executes(context -> {
                                    io.github.ducklearnit.vaeloria.network.VaeloriaNetwork.send(context.getSource().getPlayerOrException(), new io.github.ducklearnit.vaeloria.network.VaeloriaNetwork.Cue("film_still", "",
                                            StringArgumentType.getString(context, "film"), IntegerArgumentType.getInteger(context, "tick")));
                                    return 1;
                                }))))
                .then(Commands.literal("level")
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 45)).executes(RpgDebugCommand::level)))
                .then(Commands.literal("copper")
                        .then(Commands.argument("amount", IntegerArgumentType.integer()).executes(RpgDebugCommand::copper)))
                .then(Commands.literal("job")
                        .then(Commands.argument("job", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(io.github.ducklearnit.vaeloria.core.CombatData.JOBS.keySet(), builder))
                                .executes(RpgDebugCommand::job)))
                .then(Commands.literal("side")
                        .then(Commands.argument("job", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(io.github.ducklearnit.vaeloria.core.CombatData.JOBS.keySet(), builder))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    PlayerRpg.get(player).side = StringArgumentType.getString(context, "job");
                                    PlayerRpg.changed(player);
                                    return 1;
                                })))
                .then(Commands.literal("phep")
                        .then(Commands.argument("spell", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(Spell.ALL.keySet(), builder))
                                .executes(context -> {
                                    Magic.test(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "spell"), 0.85f);
                                    return 1;
                                })
                                .then(Commands.argument("uses", IntegerArgumentType.integer(0, 999)).executes(context -> {
                                    String spell = StringArgumentType.getString(context, "spell");
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    Spell.ALL.keySet().stream().filter(id -> spell.equals("all") || spell.equals(id)).forEach(id -> PlayerRpg.get(player).mastery.put("p:" + id, IntegerArgumentType.getInteger(context, "uses")));
                                    PlayerRpg.changed(player);
                                    return 1;
                                }))))
                .then(Commands.literal("chieu") // học chiêu kiếm: tên chiêu, hoặc all
                        .then(Commands.argument("art", StringArgumentType.word()).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            String id = StringArgumentType.getString(context, "art");
                            io.github.ducklearnit.vaeloria.core.Art.ALL.values().stream().filter(a -> !a.keys().isEmpty() && (id.equals("all") || id.equals(a.id()))).forEach(a -> PlayerRpg.get(player).arts.merge(a.id(), 0, (x, y) -> id.equals("all") ? x : x + 100)); // gọi tên một chiêu thì mỗi lần thêm 100 lần dùng
                            if (id.equals("none")) {
                                PlayerRpg.get(player).arts.clear();
                            }
                            PlayerRpg.changed(player);
                            return 1;
                        })))
                .then(Commands.literal("do")
                        .then(Commands.argument("plan", StringArgumentType.string())
                                .then(Commands.argument("kind", StringArgumentType.word())
                                        .then(Commands.argument("count", IntegerArgumentType.integer(0, 9)).executes(RpgDebugCommand::bench)))))
                .then(Commands.literal("luc").executes(context -> { // dồn đầy lực cho vũ khí Tiên Phong
                    io.github.ducklearnit.vaeloria.combat.Bulwark.full(context.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("van")
                        .then(Commands.argument("van", IntegerArgumentType.integer(0, 100)).executes(RpgDebugCommand::van)))
                .then(Commands.literal("quest")
                        .then(Commands.argument("quest", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(Quests.ALL.keySet(), builder))
                                .then(Commands.argument("stage", IntegerArgumentType.integer(-1, 1000)).executes(RpgDebugCommand::quest))))
                .then(Commands.literal("flag")
                        .then(Commands.literal("list").executes(RpgDebugCommand::flags))
                        .then(Commands.argument("name", StringArgumentType.string())
                                .then(Commands.argument("on", BoolArgumentType.bool()).executes(RpgDebugCommand::flag))))
                .then(Commands.literal("boss")
                        .then(Commands.literal("reset").then(Commands.argument("encounter", StringArgumentType.word()).executes(RpgDebugCommand::resetEncounter)))));
    }

    private static int where(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        BlockPos pos = player.blockPosition();
        String biome = player.serverLevel().getBiome(pos).unwrapKey()
                .map(key -> key.location().toString())
                .orElse("?");
        reply(context, Component.translatable("command.vaeloria.where", pos.getX(), pos.getY(), pos.getZ(),
                player.serverLevel().dimension().location().toString(), biome));
        return 1;
    }

    private static int teleport(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Vec3 target = Vec3Argument.getVec3(context, "pos");
        player.teleportTo(player.serverLevel(), target.x, target.y, target.z, player.getYRot(), player.getXRot());
        return where(context);
    }

    private static int teleportToTown(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String name = StringArgumentType.getString(context, "place");
        WorldMap.Town town = WorldMap.get().towns().get(name);
        Vec3 anchor = NpcData.position(name);
        if (anchor != null) {
            player.teleportTo(player.serverLevel(), anchor.x, anchor.y, anchor.z, player.getYRot(), player.getXRot());
            return where(context);
        }
        if (town == null) {
            context.getSource().sendFailure(Component.translatable("command.vaeloria.no_place"));
            return 0;
        }
        player.teleportTo(player.serverLevel(), town.x() + 0.5, town.y() + 1, town.z() + 0.5, player.getYRot(), player.getXRot());
        return where(context);
    }

    private static int rebuild(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        int joints = BakedRebuild.around(player.serverLevel(), player.blockPosition(), IntegerArgumentType.getInteger(context, "chunks"));
        reply(context, Component.literal("Đã dựng lại, nối hình " + joints + " khối."));
        return 1;
    }

    private static int level(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PlayerRpg.get(player).level = IntegerArgumentType.getInteger(context, "level");
        PlayerRpg.get(player).xp = 0;
        PlayerRpg.changed(player);
        player.setHealth(player.getMaxHealth());
        return 1;
    }

    private static int job(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PlayerRpg.get(player).job = StringArgumentType.getString(context, "job");
        PlayerRpg.changed(player);
        return 1;
    }

    /** Đo phép: count 0 là bắn bia đứng yên, lớn hơn là máy tự đánh ngần ấy con. Kết quả nằm trong nhật ký game. */
    private static int bench(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String plan = StringArgumentType.getString(context, "plan");
        int count = IntegerArgumentType.getInteger(context, "count");
        if (plan.equals("stop")) {
            Bench.stop();
            return 1;
        }
        if (plan.equals("nhip")) {
            Bench.human = count == 0;
            Bench.draw = count == 0 ? 19 : count * 5;
            return 1;
        }
        if (StringArgumentType.getString(context, "kind").equals("mix")) {
            Bench.mix(player, plan, Bench.draw, 0.8f);
            return 1;
        }
        MobKind kind = MobKind.valueOf(StringArgumentType.getString(context, "kind").toUpperCase(java.util.Locale.ROOT));
        if (plan.startsWith("kiem:")) { // đo từng chiêu của loại kiếm đang cầm
            String style = io.github.ducklearnit.vaeloria.combat.Bulwark.held(player) != null ? io.github.ducklearnit.vaeloria.combat.Bulwark.held(player) : io.github.ducklearnit.vaeloria.combat.Hunt.held(player) != null ? io.github.ducklearnit.vaeloria.combat.Hunt.held(player) : io.github.ducklearnit.vaeloria.combat.Blade.held(player);
            Bench.arts(player, "bam", kind, count);
            io.github.ducklearnit.vaeloria.core.Art.of(style).forEach(a -> Bench.arts(player, "chieu:" + a.id(), kind, count));
            Bench.arts(player, "tuyet", kind, count);
            return 1;
        }
        if (plan.equals("bia")) { // đứng yên chịu đòn, máu đúng cấp người chơi
            Bench.still(player, kind, count);
            return 1;
        }
        if (plan.equals("quai")) {
            Bench.wild(player, kind, count);
            return 1;
        }
        if (count > 0) {
            Bench.duel(player, plan, plan, kind, count, Bench.draw, 0.8f);
        } else {
            (plan.equals("all") ? List.copyOf(Spell.ALL.keySet()) : List.of(plan.split(","))).forEach(id -> Bench.cast(player, id, kind, 0.8f, 5));
        }
        return 1;
    }

    private static int van(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PlayerRpg.get(player).van = IntegerArgumentType.getInteger(context, "van");
        PlayerRpg.changed(player);
        return 1;
    }

    private static int copper(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        PlayerRpg.addCopper(context.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(context, "amount"));
        return 1;
    }

    /** Bước -1 là xóa nhiệm vụ, 1000 là coi như đã xong. */
    private static int quest(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(context, "quest");
        int stage = IntegerArgumentType.getInteger(context, "stage");
        if (stage < 0) {
            PlayerRpg.get(player).quests.remove(id);
        } else {
            PlayerRpg.get(player).quests.put(id, stage);
            PlayerRpg.get(player).tracked = id;
        }
        PlayerRpg.changed(player);
        return 1;
    }

    private static int flags(CommandContext<CommandSourceStack> context) {
        reply(context, Component.literal(String.join(", ", WorldStory.get(context.getSource().getLevel()).flags())));
        return 1;
    }

    private static int flag(CommandContext<CommandSourceStack> context) {
        WorldStory.get(context.getSource().getLevel()).set(StringArgumentType.getString(context, "name"), BoolArgumentType.getBool(context, "on"));
        return 1;
    }

    private static int resetEncounter(CommandContext<CommandSourceStack> context) {
        Encounters.forget(context.getSource().getLevel(), StringArgumentType.getString(context, "encounter"));
        return 1;
    }

    private static void reply(CommandContext<CommandSourceStack> context, Component message) {
        context.getSource().sendSuccess(() -> message, false);
    }
}
