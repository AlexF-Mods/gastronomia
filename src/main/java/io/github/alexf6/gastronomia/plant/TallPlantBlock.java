package io.github.alexf6.gastronomia.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Mata que nace en un bloque y crece hasta ocupar dos. Se da en césped, tierra o tierra arada; con agua crece el doble
 * de rápido. Si es perenne, el fruto se recoge con clic derecho y vuelve a salir; si no, hay que arrancarla.
 */
public class TallPlantBlock extends DoublePlantBlock implements BonemealableBlock {

    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    private static final int MIN_LIGHT = 9;
    private static final VoxelShape[] LOWER_SHAPES = {
            Block.column(8.0, 0.0, 7.0), Block.column(12.0, 0.0, 14.0), Block.column(12.0, 0.0, 16.0), Block.column(12.0, 0.0, 16.0)};
    private static final VoxelShape UPPER_SHAPE = Block.column(14.0, 0.0, 14.0);

    private final Supplier<ItemLike> seed;
    private final boolean perennial;

    public TallPlantBlock(BlockBehaviour.Properties properties, Supplier<ItemLike> seed, boolean perennial) {
        super(properties);
        this.seed = seed;
        this.perennial = perennial;
        this.registerDefaultState(this.defaultBlockState().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE);
    }

    // --- Un bloque o dos, según la etapa

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        // Recién sembrada ocupa un solo bloque: la mitad de arriba sale al crecer.
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (PlantGrowth.isTall(state.getValue(AGE))) {
            return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
        }
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return isUpper(state) ? UPPER_SHAPE : LOWER_SHAPES[state.getValue(AGE)];
    }

    private static boolean isUpper(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER;
    }

    private static BlockPos lowerPos(BlockState state, BlockPos pos) {
        return isUpper(state) ? pos.below() : pos;
    }

    private void setAge(ServerLevel level, BlockPos lower, int age) {
        BlockState state = this.defaultBlockState().setValue(AGE, age);
        level.setBlock(lower, state, Block.UPDATE_CLIENTS);
        if (PlantGrowth.isTall(age)) {
            level.setBlock(lower.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        }
    }

    // --- Crecimiento

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !isUpper(state) && state.getValue(AGE) < PlantGrowth.RIPE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState soil = level.getBlockState(pos.below());
        boolean wet = soil.is(BlockTags.GROWS_CROPS) && soil.getValueOrElse(FarmlandBlock.MOISTURE, 0) > 0;
        if (random.nextInt(PlantGrowth.odds(wet)) == 0 && level.getRawBrightness(pos, 0) >= MIN_LIGHT && canGrow(level, pos, state)) {
            setAge(level, pos, state.getValue(AGE) + 1);
        }
    }

    private boolean canGrow(LevelReader level, BlockPos lower, BlockState state) {
        BlockState above = level.getBlockState(lower.above());
        boolean room = level.isInsideBuildHeight(lower.above()) && (above.isAir() || above.is(this));
        return PlantGrowth.canGrow(state.getValue(AGE), room);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return canGrow(level, lowerPos(state, pos), state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        setAge(level, lowerPos(state, pos), state.getValue(AGE) + 1);
    }

    // --- Cosecha

    private boolean isPickable(BlockState state) {
        return perennial && state.getValue(AGE) == PlantGrowth.RIPE;
    }

    /** Con polvo de hueso en la mano y sin fruto, el clic es para abonar. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return !isPickable(state) && stack.is(Items.BONE_MEAL)
                ? InteractionResult.PASS
                : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!isPickable(state)) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (level instanceof ServerLevel serverLevel) {
            Harvest.pick(serverLevel, pos, state, player);
            setAge(serverLevel, lowerPos(state, pos), PlantGrowth.PICKED);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(seed.get());
    }
}
