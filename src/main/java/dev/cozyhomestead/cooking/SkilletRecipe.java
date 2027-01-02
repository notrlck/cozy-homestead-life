package dev.cozyhomestead.cooking;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.HomesteadRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Shapeless 1-to-3 ingredient cooking recipe loaded from {@code data/cozyhomestead/recipe/*.json}.
 * Recipes with {@code oven} are baked in the Cozy Stove, all others are made in the skillet.
 */
public record SkilletRecipe(
		List<Ingredient> ingredients,
		ItemStackTemplate result,
		int cookTime,
		boolean artisanalEligible,
		boolean oven
) implements Recipe<SkilletRecipeInput> {

	public static final MapCodec<SkilletRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.CODEC.listOf(1, 3).fieldOf("ingredients").forGetter(SkilletRecipe::ingredients),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(SkilletRecipe::result),
			Codec.INT.optionalFieldOf("cook_time", 120).forGetter(SkilletRecipe::cookTime),
			Codec.BOOL.optionalFieldOf("artisanal_eligible", true).forGetter(SkilletRecipe::artisanalEligible),
			Codec.BOOL.optionalFieldOf("oven", false).forGetter(SkilletRecipe::oven)
	).apply(instance, SkilletRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, SkilletRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), SkilletRecipe::ingredients,
			ItemStackTemplate.STREAM_CODEC, SkilletRecipe::result,
			ByteBufCodecs.VAR_INT, SkilletRecipe::cookTime,
			ByteBufCodecs.BOOL, SkilletRecipe::artisanalEligible,
			ByteBufCodecs.BOOL, SkilletRecipe::oven,
			SkilletRecipe::new
	);

	public static final RecipeSerializer<SkilletRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

	@Override
	public boolean matches(SkilletRecipeInput input, Level level) {
		if (input.oven() != oven) {
			return false;
		}
		List<ItemStack> present = new ArrayList<>();
		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (!stack.isEmpty()) {
				present.add(stack);
			}
		}
		if (present.size() != ingredients.size()) {
			return false;
		}
		boolean[] used = new boolean[present.size()];
		for (Ingredient required : ingredients) {
			boolean matched = false;
			for (int i = 0; i < present.size(); i++) {
				if (!used[i] && required.test(present.get(i))) {
					used[i] = true;
					matched = true;
					break;
				}
			}
			if (!matched) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack assemble(SkilletRecipeInput input) {
		return result.create();
	}

	@Override
	public boolean showNotification() {
		return true;
	}

	@Override
	public String group() {
		return "cozyhomestead_skillet";
	}

	@Override
	public RecipeSerializer<? extends Recipe<SkilletRecipeInput>> getSerializer() {
		return HomesteadRecipes.SKILLET_SERIALIZER;
	}

	@Override
	public RecipeType<? extends Recipe<SkilletRecipeInput>> getType() {
		return HomesteadRecipes.SKILLET_TYPE;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.create(ingredients);
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.CAMPFIRE;
	}
}
