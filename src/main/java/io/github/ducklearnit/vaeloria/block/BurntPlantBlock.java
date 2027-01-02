package io.github.ducklearnit.vaeloria.block;

import io.github.ducklearnit.vaeloria.magic.Scenery;
import io.github.ducklearnit.vaeloria.mob.RpgMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cỏ hoa bắt lửa phép: cháy, lan sang bụi bên cạnh vài bước, còn lại gốc đen, rồi mọc lại đúng cây cũ. Khối tự nhớ mình từng là cây gì. */
public final class BurntPlantBlock extends Block {
    /** Cỏ hoa bén lửa phép. Thứ tự nằm trong khối đã lưu nên chỉ thêm vào cuối. */
    private static final String[] IDS = {"short_grass", "fern", "dead_bush", "tall_grass", "large_fern", "dandelion", "poppy", "cornflower", "azure_bluet", "oxeye_daisy", "white_tulip", "lily_of_the_valley", "sunflower",
            "natures_spirit:melic_grass", "natures_spirit:tall_melic_grass", "natures_spirit:oat_grass", "natures_spirit:tall_oat_grass", "natures_spirit:sedge_grass", "natures_spirit:tall_sedge_grass",
            "natures_spirit:scorched_grass", "natures_spirit:lush_fern", "natures_spirit:flaxen_fern", "natures_spirit:bluebell", "natures_spirit:anemone", "natures_spirit:yellow_wildflower",
            "natures_spirit:purple_wildflower", "natures_spirit:foxglove", "natures_spirit:lavender", "natures_spirit:white_heather", "natures_spirit:purple_heather", "natures_spirit:dwarf_blossoms", "natures_spirit:tiger_lily"};
    public static final IntegerProperty PLANT = IntegerProperty.create("plant", 0, IDS.length - 1);

    /** Chỉ tìm khối khi cần tới, lúc đó mọi mod đã đăng ký xong. */
    private static final class Plants {
        static final Block[] ALL = java.util.Arrays.stream(IDS).map(id -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(id))).toArray(Block[]::new);
    }
    /** 0 vừa bén, 1 đang cháy, 2 đã thành gốc đen. */
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);
    /** Lửa còn lan thêm được mấy bước. */
    public static final IntegerProperty REACH = IntegerProperty.create("reach", 0, 4);

    public BurntPlantBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PLANT, 0).setValue(STAGE, 0).setValue(REACH, 0));
    }

    public static int plant(BlockState state) {
        for (int i = 0; i < Plants.ALL.length; i++) {
            if (state.is(Plants.ALL[i]) && !state.isAir()) {
                return i;
            }
        }
        return -1;
    }

    public static boolean burning(BlockState state) {
        return state.getBlock() instanceof BurntPlantBlock && state.getValue(STAGE) < 2;
    }

    public void light(ServerLevel level, BlockPos pos, int plant, int reach) {
        if (Plants.ALL[plant] instanceof DoublePlantBlock && level.getBlockState(pos.above()).is(Plants.ALL[plant])) {
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2 | 16);
        }
        level.setBlock(pos, defaultBlockState().setValue(PLANT, plant).setValue(REACH, reach), 2 | 16);
        level.scheduleTick(pos, this, 9 + level.random.nextInt(9));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PLANT, STAGE, REACH);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        switch (state.getValue(STAGE)) {
            case 0 -> {
                level.setBlock(pos, state.setValue(STAGE, 1), 2 | 16);
                level.scheduleTick(pos, this, 34 + random.nextInt(24));
                Scenery.spread(level, pos, state.getValue(REACH) - 1);
            }
            case 1 -> char_(state, level, pos, random);
            default -> {
                Block plant = Plants.ALL[state.getValue(PLANT)];
                if (plant instanceof DoublePlantBlock && level.getBlockState(pos.above()).isAir()) {
                    DoublePlantBlock.placeAt(level, plant.defaultBlockState(), pos, 2 | 16);
                } else {
                    level.setBlock(pos, (plant instanceof DoublePlantBlock ? plant == Blocks.LARGE_FERN ? Blocks.FERN : Blocks.SHORT_GRASS : plant).defaultBlockState(), 2 | 16);
                }
            }
        }
    }

    private void char_(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(STAGE, 2), 2 | 16);
        level.scheduleTick(pos, this, 900 + random.nextInt(900));
    }

    /** Nước hoặc băng dập tắt ngay. */
    public void douse(BlockState state, ServerLevel level, BlockPos pos) {
        char_(state, level, pos, level.random);
        level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.01);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 20);
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof RpgMob mob && burning(state) && mob.tickCount % 10 == 0) {
            Scenery.scorch(server, mob);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (burning(state)) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 0.7, pos.getZ() + random.nextDouble(), 0, 0.04, 0);
            if (random.nextInt(14) == 0) {
                level.playLocalSound(pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5f, 0.9f + random.nextFloat() * 0.3f, false);
            }
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
