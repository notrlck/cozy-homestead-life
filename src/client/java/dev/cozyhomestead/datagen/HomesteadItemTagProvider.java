package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlockItemIds;
import dev.cozyhomestead.HomesteadItemIds;
import dev.cozyhomestead.HomesteadTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.ItemTags;

import java.util.concurrent.CompletableFuture;

/**
 * 26.2 Item Tag datagen keeping {@code BlockItemIds} and {@code ItemIds} separated.
 */
public class HomesteadItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public HomesteadItemTagProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registriesFuture,
			BlockTagsProvider blockTags
	) {
		super(output, registriesFuture, blockTags);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		builder(HomesteadTags.Items.CAT_FOOD)
				.add(
						HomesteadItemIds.DRY_KIBBLE,
						HomesteadItemIds.WET_CAT_FOOD,
						HomesteadItemIds.ARTISAN_PET_TREATS,
						HomesteadItemIds.HERB_BASTED_FISH,
						ItemIds.COOKED_COD,
						ItemIds.COOKED_SALMON
				);

		builder(HomesteadTags.Items.HAMSTER_FOOD)
				.add(HomesteadItemIds.HAMSTER_SEED_MIX, HomesteadItemIds.VEGGIE_TREATS, HomesteadItemIds.ARTISAN_PET_TREATS)
				.add(BlockItemIds.CARROT_CROP)
				.add(ItemIds.APPLE);

		builder(HomesteadTags.Items.SHOP_FLOWERS)
				.add(HomesteadBlockItemIds.LAVENDER, HomesteadBlockItemIds.COZY_SUNFLOWER)
				.add(HomesteadItemIds.DRIED_LAVENDER);

		builder(HomesteadTags.Items.SHOP_PRODUCE)
				.add(HomesteadItemIds.TOMATO, HomesteadItemIds.STRAWBERRY, HomesteadItemIds.CULINARY_HERBS);

		builder(HomesteadTags.Items.SHOP_MEALS)
				.add(
						HomesteadItemIds.TOMATO_BASIL_SOUP,
						HomesteadItemIds.HOMESTEAD_STEW,
						HomesteadItemIds.LAVENDER_HERBAL_TEA,
						HomesteadItemIds.HERB_BASTED_FISH,
						HomesteadItemIds.WOODLAND_HUNTERS_STEW,
						HomesteadItemIds.LAVENDER_GLAZED_POULTRY,
						HomesteadItemIds.CAMPFIRE_HERB_ROAST,
						HomesteadItemIds.FLUFFY_PANCAKES,
						HomesteadItemIds.GARDEN_OMELETTE,
						HomesteadItemIds.BERRY_OATMEAL
				);

		builder(HomesteadTags.Items.SHOP_PASTRIES)
				.add(
						HomesteadItemIds.STRAWBERRY_PASTRY,
						HomesteadItemIds.HERB_BREAD,
						HomesteadItemIds.LAVENDER_COOKIES,
						HomesteadItemIds.STRAWBERRY_PIE
				);

		builder(HomesteadTags.Items.SHOP_PET_GOODS)
				.add(
						HomesteadItemIds.DRY_KIBBLE,
						HomesteadItemIds.WET_CAT_FOOD,
						HomesteadItemIds.HAMSTER_SEED_MIX,
						HomesteadItemIds.VEGGIE_TREATS,
						HomesteadItemIds.ARTISAN_PET_TREATS
				);

		builder(HomesteadTags.Items.SHOP_FISH)
				.add(
						ItemIds.COD,
						ItemIds.SALMON,
						ItemIds.TROPICAL_FISH,
						ItemIds.COOKED_COD,
						ItemIds.COOKED_SALMON,
						HomesteadItemIds.HERB_BASTED_FISH
				);

		builder(HomesteadTags.Items.SHOP_HUNTING_GOODS)
				.add(
						ItemIds.LEATHER,
						ItemIds.RABBIT_HIDE,
						ItemIds.RABBIT_FOOT,
						ItemIds.FEATHER,
						ItemIds.BONE,
						ItemIds.BEEF,
						ItemIds.COOKED_BEEF,
						ItemIds.MUTTON,
						ItemIds.COOKED_MUTTON,
						ItemIds.RABBIT,
						ItemIds.COOKED_RABBIT,
						ItemIds.CHICKEN,
						ItemIds.COOKED_CHICKEN,
						ItemIds.PORKCHOP,
						ItemIds.COOKED_PORKCHOP
				);

		builder(HomesteadTags.Items.RAINY_DAY_FAVORITES)
				.add(
						HomesteadItemIds.LAVENDER_HERBAL_TEA,
						HomesteadItemIds.TOMATO_BASIL_SOUP,
						HomesteadItemIds.HOMESTEAD_STEW,
						HomesteadItemIds.WOODLAND_HUNTERS_STEW,
						HomesteadItemIds.BERRY_OATMEAL
				);

		builder(ItemTags.BEE_FOOD)
				.add(HomesteadBlockItemIds.LAVENDER, HomesteadBlockItemIds.COZY_SUNFLOWER);

		builder(ItemTags.VILLAGER_PLANTABLE_SEEDS)
				.add(HomesteadItemIds.TOMATO_SEEDS, HomesteadItemIds.STRAWBERRY_SEEDS, HomesteadItemIds.HERB_SEEDS);
	}
}
