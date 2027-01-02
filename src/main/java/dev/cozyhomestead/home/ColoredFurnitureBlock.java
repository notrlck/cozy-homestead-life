package dev.cozyhomestead.home;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Furniture with a fabric that can be dyed. */
public class ColoredFurnitureBlock extends FurnitureBlock {
	public ColoredFurnitureBlock(Properties properties, VoxelShape shape) {
		super(properties, shape);
		registerClassic();
	}

	public ColoredFurnitureBlock(Properties properties, VoxelShape shape, double seatHeight) {
		super(properties, shape, seatHeight);
		registerClassic();
	}

	private void registerClassic() {
		this.registerDefaultState(this.defaultBlockState().setValue(HomeColor.PROPERTY, HomeColor.CLASSIC));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(HomeColor.PROPERTY);
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return HomeColor.dye(stack, state, level, pos, player);
	}
}
