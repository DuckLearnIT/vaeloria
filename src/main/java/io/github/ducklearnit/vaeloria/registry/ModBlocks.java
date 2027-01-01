package io.github.ducklearnit.vaeloria.registry;

import com.google.gson.reflect.TypeToken;
import io.github.ducklearnit.vaeloria.Vaeloria;
import io.github.ducklearnit.vaeloria.block.FurnitureBlock;
import io.github.ducklearnit.vaeloria.block.TableBlock;
import io.github.ducklearnit.vaeloria.block.VeinBlock;
import io.github.ducklearnit.vaeloria.npc.NpcData;
import io.github.ducklearnit.vaeloria.block.WheelBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.RegistryObject;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Vaeloria.MOD_ID);

    private static final Map<String, FurnitureBlock.Spec> FURNITURE =
            NpcData.read("/data/vaeloria/furniture.json", new TypeToken<LinkedHashMap<String, FurnitureBlock.Spec>>() {});

    public static final RegistryObject<Block> WATER_WHEEL = BLOCKS.register("water_wheel", () -> new WheelBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2).sound(SoundType.WOOD).noOcclusion(), true));
    public static final RegistryObject<Block> WINDMILL_SAILS = BLOCKS.register("windmill_sails", () -> new WheelBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2).sound(SoundType.WOOD).noOcclusion(), false));
    public static final RegistryObject<Block> SHALLOW_WATER = BLOCKS.register("shallow_water", () -> new io.github.ducklearnit.vaeloria.block.ShallowWaterBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WATER).strength(-1, 3600000).noCollission().noOcclusion().noLootTable().sound(SoundType.EMPTY)));
    /** Hai khối tạm do phép làm ra, tự trở lại khối cũ. */
    public static final RegistryObject<Block> SPELL_ICE = BLOCKS.register("spell_ice", () -> new io.github.ducklearnit.vaeloria.block.SpellIceBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(-1, 3600000).friction(0.97f).randomTicks().noOcclusion().noLootTable().sound(SoundType.GLASS)));
    public static final RegistryObject<Block> SPELL_FIRE = BLOCKS.register("spell_fire", () -> new io.github.ducklearnit.vaeloria.block.SpellFireBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).strength(-1, 3600000).noCollission().noOcclusion().replaceable().randomTicks().noLootTable().sound(SoundType.WOOL).lightLevel(state -> 14)));
    public static final RegistryObject<Block> BURNT_PLANT = BLOCKS.register("burnt_plant", () -> new io.github.ducklearnit.vaeloria.block.BurntPlantBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1, 3600000).noCollission().noOcclusion().randomTicks().noLootTable().sound(SoundType.GRASS)
                    .lightLevel(state -> io.github.ducklearnit.vaeloria.block.BurntPlantBlock.burning(state) ? 9 : 0)));
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Vaeloria.MOD_ID);
    public static final RegistryObject<BlockEntityType<WheelBlock.Hub>> WHEEL = ENTITIES.register("wheel", () -> BlockEntityType.Builder.of(WheelBlock.Hub::new, WATER_WHEEL.get(), WINDMILL_SAILS.get()).build(null));

    static {
        vein("solbrook_vein", "solbrook_iron", MapColor.STONE);
        vein("whitestone_vein", "whitestone_ingot", MapColor.QUARTZ);
        vein("resin_vein", "maple_resin", MapColor.WOOD);
        FURNITURE.forEach((id, spec) -> BLOCKS.register(id, () -> {
            BlockBehaviour.Properties look = BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8f).sound(SoundType.WOOD).noOcclusion().lightLevel(state -> spec.light());
            return spec.kind().equals("table") ? new TableBlock(look) : new FurnitureBlock(look, spec);
        }));
    }

    private ModBlocks() {}

    private static void vein(String id, String item, MapColor color) {
        BLOCKS.register(id, () -> new VeinBlock(BlockBehaviour.Properties.of().mapColor(color).strength(-1, 3600000).sound(SoundType.STONE).lightLevel(state -> state.getValue(VeinBlock.READY) ? 6 : 0),
                () -> itemOf(item)));
    }

    private static Item itemOf(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(Vaeloria.MOD_ID, id));
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ENTITIES.register(bus);
    }
}
