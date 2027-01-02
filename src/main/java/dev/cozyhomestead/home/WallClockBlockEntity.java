package dev.cozyhomestead.home;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds no data; it only lets the client draw the moving hands. */
public class WallClockBlockEntity extends BlockEntity {
	public WallClockBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.WALL_CLOCK, pos, state);
	}
}
