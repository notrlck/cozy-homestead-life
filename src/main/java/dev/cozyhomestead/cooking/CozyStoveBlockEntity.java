package dev.cozyhomestead.cooking;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The oven inside the Cozy Stove. It works like a skillet, with its own fire and its own baking recipes. */
public class CozyStoveBlockEntity extends SkilletBlockEntity {
	public CozyStoveBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.COZY_STOVE, pos, state);
	}

	@Override
	protected boolean isOven() {
		return true;
	}

	@Override
	public boolean isHeated(Level level) {
		return getBlockState().getValue(CozyStoveBlock.LIT);
	}

	@Override
	protected boolean hasCozyHeatSource(Level level) {
		return true;
	}

	/** Whether any baking recipe uses the item, so other items keep their normal use on the stove. */
	public static boolean isBakingIngredient(ServerLevel level, ItemStack stack) {
		return level.recipeAccess().getRecipes().stream().anyMatch(holder ->
				holder.value() instanceof SkilletRecipe recipe
						&& recipe.oven()
						&& recipe.ingredients().stream().anyMatch(ingredient -> ingredient.test(stack)));
	}
}
