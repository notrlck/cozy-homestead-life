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
				.add(HomesteadItemIds.DRY_KIBBLE, HomesteadItemIds.WET_CAT_FOOD, HomesteadItemIds.ARTISAN_PET_TREATS);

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
				.add(HomesteadItemIds.TOMATO_BASIL_SOUP, HomesteadItemIds.HOMESTEAD_STEW, HomesteadItemIds.LAVENDER_HERBAL_TEA);

		builder(HomesteadTags.Items.SHOP_PASTRIES)
				.add(HomesteadItemIds.STRAWBERRY_PASTRY);

		builder(HomesteadTags.Items.SHOP_PET_GOODS)
				.add(
						HomesteadItemIds.DRY_KIBBLE,
						HomesteadItemIds.WET_CAT_FOOD,
						HomesteadItemIds.HAMSTER_SEED_MIX,
						HomesteadItemIds.VEGGIE_TREATS,
						HomesteadItemIds.ARTISAN_PET_TREATS
				);

		builder(ItemTags.BEE_FOOD)
				.add(HomesteadBlockItemIds.LAVENDER, HomesteadBlockItemIds.COZY_SUNFLOWER);

		builder(ItemTags.VILLAGER_PLANTABLE_SEEDS)
				.add(HomesteadItemIds.TOMATO_SEEDS, HomesteadItemIds.STRAWBERRY_SEEDS, HomesteadItemIds.HERB_SEEDS);
	}
}
