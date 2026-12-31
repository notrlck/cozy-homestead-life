package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;

import java.util.concurrent.CompletableFuture;

public class HomesteadLootTableProvider extends FabricBlockLootSubProvider {
	public HomesteadLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	public void generate() {
		// Stations & Furniture
		dropSelf(HomesteadBlocks.CAT_BOWL);
		dropSelf(HomesteadBlocks.LITTER_BOX);
		dropSelf(HomesteadBlocks.CAT_SCRATCHING_POST);
		dropSelf(HomesteadBlocks.CAT_BED);
		dropSelf(HomesteadBlocks.HAMSTER_CAGE);
		dropSelf(HomesteadBlocks.HAMSTER_WHEEL);
		dropSelf(HomesteadBlocks.COOKING_SKILLET);
		dropSelf(HomesteadBlocks.MARKET_STALL);
		dropSelf(HomesteadBlocks.TIP_REGISTER);
		dropSelf(HomesteadBlocks.SHOP_SIGN);

		// Flowers
		dropSelf(HomesteadBlocks.LAVENDER);
		dropSelf(HomesteadBlocks.COZY_SUNFLOWER);

		// Crops
		add(HomesteadBlocks.TOMATO_CROP, createCropDrops(
				HomesteadBlocks.TOMATO_CROP,
				HomesteadItems.TOMATO,
				HomesteadItems.TOMATO_SEEDS,
				matureCropCondition(HomesteadBlocks.TOMATO_CROP)
		));
		add(HomesteadBlocks.STRAWBERRY_CROP, createCropDrops(
				HomesteadBlocks.STRAWBERRY_CROP,
				HomesteadItems.STRAWBERRY,
				HomesteadItems.STRAWBERRY_SEEDS,
				matureCropCondition(HomesteadBlocks.STRAWBERRY_CROP)
		));
		add(HomesteadBlocks.HERB_CROP, createCropDrops(
				HomesteadBlocks.HERB_CROP,
				HomesteadItems.CULINARY_HERBS,
				HomesteadItems.HERB_SEEDS,
				matureCropCondition(HomesteadBlocks.HERB_CROP)
		));
	}

	private static LootItemBlockStatePropertyCondition.Builder matureCropCondition(CropBlock crop) {
		return LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
				.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, crop.getMaxAge()));
	}
}
