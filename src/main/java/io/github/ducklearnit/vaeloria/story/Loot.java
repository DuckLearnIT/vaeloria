package io.github.ducklearnit.vaeloria.story;

import io.github.ducklearnit.vaeloria.core.Balance;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.rpg.PlayerRpg;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/** Đồ rơi của quái, đưa thẳng vào túi người hạ để không mất xuống khe. */
final class Loot {
    private record Drop(String item, double chance, int max) {}

    private static final Map<MobKind, List<Drop>> TABLE = new EnumMap<>(Map.ofEntries(
            Map.entry(MobKind.DESERTER, List.of(new Drop("deserter_badge", 0.6, 1), new Drop("solbrook_iron", 0.25, 1), new Drop("tilda_bread", 0.12, 1))),
            Map.entry(MobKind.DESERTER_ARCHER, List.of(new Drop("deserter_badge", 0.5, 1), new Drop("reed_fiber", 0.4, 2))),
            Map.entry(MobKind.CULTIST, List.of(new Drop("grey_cloth", 0.7, 2), new Drop("willow_tonic", 0.12, 1))),
            Map.entry(MobKind.TOMB_HUSK, List.of(new Drop("moss_bone", 0.75, 2))),
            Map.entry(MobKind.WOLF, List.of(new Drop("boar_tusk", 0.6, 1), new Drop("maple_resin", 0.2, 1))),
            Map.entry(MobKind.BOAR, List.of(new Drop("boar_tusk", 0.7, 2))),
            Map.entry(MobKind.CRAWLER, List.of(new Drop("crawler_shell", 0.7, 1), new Drop("reed_fiber", 0.3, 1))),
            Map.entry(MobKind.REWEAVER, List.of(new Drop("grey_cloth", 0.4, 1), new Drop("willow_tonic", 0.15, 1))),
            Map.entry(MobKind.STONE_BOAR, List.of(new Drop("stone_back", 1, 1), new Drop("boar_tusk", 1, 3))),
            Map.entry(MobKind.MUD_TOAD, List.of(new Drop("mist_sac", 1, 1), new Drop("crawler_shell", 1, 4))),
            Map.entry(MobKind.IRON_HAWK, List.of(new Drop("iron_feather", 1, 1), new Drop("whitestone_ingot", 1, 2))),
            Map.entry(MobKind.THORN_STAG, List.of(new Drop("thorn_antler", 1, 1), new Drop("maple_resin", 1, 4))),
            Map.entry(MobKind.RORIK, List.of(new Drop("deserter_cleaver", 1, 1), new Drop("rorik_ring", 1, 1), new Drop("deserter_badge", 1, 4))),
            Map.entry(MobKind.BROODMOTHER, List.of(new Drop("broodmother_eye", 1, 1), new Drop("crawler_shell", 1, 5))),
            Map.entry(MobKind.SERVITOR, List.of(new Drop("servitor_core", 1, 1), new Drop("stone_shard", 1, 4))),
            Map.entry(MobKind.VAELEN, List.of(new Drop("vaelen_insignia", 1, 1))),
            Map.entry(MobKind.GUARDIAN, List.of(new Drop("guardian_core", 1, 1), new Drop("stone_shard", 1, 6)))));

    private Loot() {}

    static void drop(ServerPlayer player, RpgMob mob) {
        RandomSource random = mob.getRandom();
        for (Drop drop : TABLE.getOrDefault(mob.kind(), List.of())) {
            if (random.nextDouble() < drop.chance) {
                Quests.give(player, "vaeloria:" + drop.item + "*" + (drop.chance >= 1 ? drop.max : 1 + random.nextInt(drop.max)));
            }
        }
        int base = 2 + mob.level_();
        PlayerRpg.get(player).copper += switch (mob.kind().rank) {
            case NORMAL -> base / 2 + random.nextInt(base);
            case ELITE -> base * 8;
            case BOSS -> base * 25;
        };
    }
}
