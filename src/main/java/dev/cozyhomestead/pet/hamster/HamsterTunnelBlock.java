package dev.cozyhomestead.pet.hamster;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** Clear tube that joins up with other tunnels and Hamster Cages on all six sides, see {@link HamsterTunnels}. */
public class HamsterTunnelBlock extends PipeBlock {
	public static final MapCodec<HamsterTunnelBlock> CODEC = simpleCodec(HamsterTunnelBlock::new);
	/** The roof of a cage is lower than a full block, so a tunnel on top of one needs a longer arm. */
	public static final BooleanProperty ON_CAGE = BooleanProperty.create("on_cage");
	private static final float TUBE_WIDTH = 6.0f;

	public HamsterTunnelBlock(Properties properties) {
		super(TUBE_WIDTH, properties);
		BlockState state = this.stateDefinition.any();
		for (Direction direction : Direction.values()) {
			state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), false);
		}
		this.registerDefaultState(state.setValue(ON_CAGE, false));
	}

	@Override
	protected MapCodec<HamsterTunnelBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, ON_CAGE);
	}

	private static boolean connectsTo(BlockState neighbor) {
		return neighbor.getBlock() instanceof HamsterTunnelBlock || neighbor.getBlock() instanceof HamsterCageBlock;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockGetter level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = defaultBlockState();
		for (Direction direction : Direction.values()) {
			state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), connectsTo(level.getBlockState(pos.relative(direction))));
		}
		return state.setValue(ON_CAGE, level.getBlockState(pos.below()).getBlock() instanceof HamsterCageBlock);
	}

	@Override
	protected BlockState updateShape(
			BlockState state,
			LevelReader level,
			ScheduledTickAccess ticks,
			BlockPos pos,
			Direction direction,
			BlockPos neighborPos,
			BlockState neighborState,
			RandomSource random
	) {
		BlockState joined = state.setValue(PROPERTY_BY_DIRECTION.get(direction), connectsTo(neighborState));
		return direction == Direction.DOWN ? joined.setValue(ON_CAGE, neighborState.getBlock() instanceof HamsterCageBlock) : joined;
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}
}
