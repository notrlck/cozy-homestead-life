package dev.cozyhomestead.home;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Window Curtains that open and close together along a wide window. */
public class CurtainsBlock extends ColoredFurnitureBlock {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	private static final int MAX_REACH = 8;

	public CurtainsBlock(Properties properties) {
		super(properties, Block.box(0.0, 1.0, 13.0, 16.0, 15.0, 16.0));
		this.registerDefaultState(this.defaultBlockState().setValue(OPEN, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(OPEN);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide()) {
			boolean open = !state.getValue(OPEN);
			level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
			Direction side = state.getValue(FACING).getClockWise();
			drawRow(level, pos, side, state.getValue(FACING), open);
			drawRow(level, pos, side.getOpposite(), state.getValue(FACING), open);
			level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.6f, open ? 1.3f : 1.0f);
		}
		return InteractionResult.SUCCESS;
	}

	private void drawRow(Level level, BlockPos start, Direction side, Direction facing, boolean open) {
		for (int i = 1; i <= MAX_REACH; i++) {
			BlockPos pos = start.relative(side, i);
			BlockState state = level.getBlockState(pos);
			if (!state.is(this) || state.getValue(FACING) != facing) {
				return;
			}
			level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
		}
	}
}
