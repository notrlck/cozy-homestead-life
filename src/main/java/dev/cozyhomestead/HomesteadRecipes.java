package dev.cozyhomestead;

import dev.cozyhomestead.cooking.SkilletRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class HomesteadRecipes {
	public static final RecipeType<SkilletRecipe> SKILLET_TYPE = Registry.register(
			BuiltInRegistries.RECIPE_TYPE,
			HomesteadConstants.id("skillet_cooking"),
			new RecipeType<>() {
				@Override
				public String toString() {
					return HomesteadConstants.id("skillet_cooking").toString();
				}
			}
	);

	public static final RecipeSerializer<SkilletRecipe> SKILLET_SERIALIZER = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER,
			HomesteadConstants.id("skillet_cooking"),
			SkilletRecipe.SERIALIZER
	);

	private HomesteadRecipes() {
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead recipes");
	}
}
