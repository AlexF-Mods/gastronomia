package io.github.alexf6.gastronomia.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Hojas del palo de mango. Las unidas a un tronco y con aire debajo dan un mango, que primero está biche y luego
 * madura. Se recoge con clic derecho en cualquiera de los dos puntos.
 */
public class MangoLeavesBlock extends LeavesBlock {

    /** 0 sin fruto, 1 biche, 2 maduro. */
    public static final IntegerProperty FRUIT = IntegerProperty.create("fruit", 0, 2);

    private static final int RIPE = 2;
    private static final int MIN_LIGHT = 9;
    /** Un tick aleatorio de cada tantos: unos 14 minutos en salir y otros 9 en madurar. */
    private static final int[] GROWTH_ODDS = {12, 8};

    public MangoLeavesBlock(BlockBehaviour.Properties properties) {
        super(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FRUIT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FRUIT);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return super.isRandomlyTicking(state) || (state.getValue(FRUIT) < RIPE && state.getValue(DISTANCE) < DECAY_DISTANCE);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        int fruit = state.getValue(FRUIT);
        if (fruit < RIPE && state.getValue(DISTANCE) < DECAY_DISTANCE && random.nextInt(GROWTH_ODDS[fruit]) == 0
                && level.isEmptyBlock(pos.below()) && level.getMaxLocalRawBrightness(pos.below()) >= MIN_LIGHT) {
            level.setBlock(pos, state.setValue(FRUIT, fruit + 1), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(FRUIT) == 0) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (level instanceof ServerLevel serverLevel) {
            Harvest.pick(serverLevel, pos, state, player);
            serverLevel.setBlock(pos, state.setValue(FRUIT, 0), Block.UPDATE_CLIENTS);
        }
        return InteractionResult.SUCCESS;
    }
}
