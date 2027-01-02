package io.github.ducklearnit.vaeloria.registry;

import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.block.SeatEntity;
import io.github.ducklearnit.vaeloria.combat.PlayerArrow;
import io.github.ducklearnit.vaeloria.combat.SpellEntity;
import io.github.ducklearnit.vaeloria.magic.PropEntity;
import io.github.ducklearnit.vaeloria.mob.BoltEntity;
import io.github.ducklearnit.vaeloria.mob.MobKind;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import io.github.ducklearnit.vaeloria.npc.NpcEntity;
import io.github.ducklearnit.vaeloria.platform.DeferredRegister;
import io.github.ducklearnit.vaeloria.platform.RegistryObject;
import io.github.ducklearnit.vaeloria.rules.LanternHorse;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Vaeloria.MOD_ID);

    public static final RegistryObject<EntityType<NpcEntity>> NPC = TYPES.register("npc", () ->
            EntityType.Builder.<NpcEntity>of(NpcEntity::new, MobCategory.MISC).sized(0.6f, 1.9f).clientTrackingRange(8).noSave().build("npc"));
    public static final RegistryObject<EntityType<BoltEntity>> BOLT = TYPES.register("bolt", () ->
            EntityType.Builder.<BoltEntity>of(BoltEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(4).updateInterval(2).noSave().build("bolt"));
    public static final RegistryObject<EntityType<SpellEntity>> SPELL = TYPES.register("spell", () ->
            EntityType.Builder.<SpellEntity>of(SpellEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(5).updateInterval(2).noSave().build("spell"));
    public static final RegistryObject<EntityType<PropEntity>> PROP = TYPES.register("spell_prop", () ->
            EntityType.Builder.<PropEntity>of(PropEntity::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(5).updateInterval(3).noSave().build("spell_prop"));
    public static final RegistryObject<EntityType<PlayerArrow>> ARROW = TYPES.register("arrow", () ->
            EntityType.Builder.<PlayerArrow>of(PlayerArrow::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(5).updateInterval(20).noSave().build("arrow"));
    public static final RegistryObject<EntityType<io.github.ducklearnit.vaeloria.combat.Shaft>> SHAFT = TYPES.register("shaft", () ->
            EntityType.Builder.<io.github.ducklearnit.vaeloria.combat.Shaft>of(io.github.ducklearnit.vaeloria.combat.Shaft::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(7).updateInterval(20).noSave().build("shaft"));
    public static final RegistryObject<EntityType<io.github.ducklearnit.vaeloria.combat.Snare>> SNARE = TYPES.register("snare", () ->
            EntityType.Builder.<io.github.ducklearnit.vaeloria.combat.Snare>of(io.github.ducklearnit.vaeloria.combat.Snare::new, MobCategory.MISC).sized(0.9f, 0.3f).clientTrackingRange(5).updateInterval(20).noSave().build("snare"));
    public static final RegistryObject<EntityType<SeatEntity>> SEAT = TYPES.register("seat", () ->
            EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC).sized(0.1f, 0.1f).clientTrackingRange(4).noSave().build("seat"));
    public static final RegistryObject<EntityType<LanternHorse>> HORSE = TYPES.register("lantern_horse", () ->
            EntityType.Builder.<LanternHorse>of(LanternHorse::new, MobCategory.MISC).sized(1.3964844f, 1.6f).clientTrackingRange(10).noSave().build("lantern_horse"));
    public static final RegistryObject<EntityType<io.github.ducklearnit.vaeloria.npc.FilmActor>> FILM_ACTOR = TYPES.register("film_actor", () ->
            EntityType.Builder.<io.github.ducklearnit.vaeloria.npc.FilmActor>of(io.github.ducklearnit.vaeloria.npc.FilmActor::new, MobCategory.MISC).sized(0.6f, 1.9f).noSave().noSummon().build("film_actor"));
    public static final Map<MobKind, RegistryObject<EntityType<RpgMob>>> MOBS = new EnumMap<>(MobKind.class);

    static {
        for (MobKind kind : MobKind.values()) {
            MOBS.put(kind, TYPES.register(kind.id(), () -> EntityType.Builder.<RpgMob>of((type, level) -> new RpgMob(type, level, kind), MobCategory.MONSTER)
                    .sized(kind.width, kind.height).clientTrackingRange(8).build(kind.id())));
        }
    }

    private ModEntities() {}

    public static void register() {
        TYPES.register();
        FabricDefaultAttributeRegistry.register(NPC.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 64).add(Attributes.KNOCKBACK_RESISTANCE, 1));
        FabricDefaultAttributeRegistry.register(HORSE.get(), net.minecraft.world.entity.animal.horse.AbstractHorse.createBaseHorseAttributes());
        MOBS.forEach((kind, type) -> FabricDefaultAttributeRegistry.register(type.get(), RpgMob.attributes(kind)));
    }
}
