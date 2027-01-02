package dev.cozyhomestead.season;

import dev.cozyhomestead.home.FurnitureBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Door and wall wreath that changes its flowers and leaves with the season. */
public class SeasonalWreathBlock extends FurnitureBlock {
	public static final EnumProperty<Season> SEASON = EnumProperty.create("season", Season.class);
	private static final int CHECK_INTERVAL = 200;

	public SeasonalWreathBlock(Properties properties) {
		super(properties, Block.box(1.0, 1.0, 14.0, 15.0, 15.0, 16.0));
		this.registerDefaultState(this.defaultBlockState().setValue(SEASON, Season.SPRING));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SEASON);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!oldState.is(this)) {
			level.scheduleTick(pos, this, 1);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Season season = Seasons.current(level.getServer());
		if (season != null && state.getValue(SEASON) != season) {
			level.setBlock(pos, state.setValue(SEASON, season), Block.UPDATE_ALL);
		}
		level.scheduleTick(pos, this, CHECK_INTERVAL);
	}
}
