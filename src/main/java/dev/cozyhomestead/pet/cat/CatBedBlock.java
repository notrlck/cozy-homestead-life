package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.home.HomeColor;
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

/** Cat Bed with a cushion that can be dyed. */
public class CatBedBlock extends CatFurnitureBlock {
	public CatBedBlock(Properties properties) {
		super(properties, Kind.BED);
		this.registerDefaultState(this.defaultBlockState().setValue(HomeColor.PROPERTY, HomeColor.CLASSIC));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HomeColor.PROPERTY);
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		InteractionResult dyed = HomeColor.dye(stack, state, level, pos, player);
		return dyed.consumesAction() ? dyed : super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}
}
