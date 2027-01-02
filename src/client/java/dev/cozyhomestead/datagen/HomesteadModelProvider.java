package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.level.block.CropBlock;

/**
 * Generates blockstates & models for flowers, crops, and standard flat items.
 * Sculpted 3D interactive stations and component-dispatched items (food quality tiers,
 * occupied carry pouch) live under {@code src/main/resources/assets/cozyhomestead/}.
 */
public class HomesteadModelProvider extends FabricModelProvider {
	public HomesteadModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockModels) {
		// Cozy flowers
		blockModels.createCrossBlockWithDefaultItem(HomesteadBlocks.LAVENDER, BlockModelGenerators.PlantType.NOT_TINTED);
		blockModels.createCrossBlockWithDefaultItem(HomesteadBlocks.COZY_SUNFLOWER, BlockModelGenerators.PlantType.NOT_TINTED);

		// Crops (stages 0..7)
		blockModels.createCropBlock(HomesteadBlocks.TOMATO_CROP, CropBlock.AGE, 0, 1, 2, 3, 4, 5, 6, 7);
		blockModels.createCropBlock(HomesteadBlocks.STRAWBERRY_CROP, CropBlock.AGE, 0, 1, 2, 3, 4, 5, 6, 7);
		blockModels.createCropBlock(HomesteadBlocks.HERB_CROP, CropBlock.AGE, 0, 1, 2, 3, 4, 5, 6, 7);
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModels) {
		// Cat Care
		itemModels.generateFlatItem(HomesteadItems.DRY_KIBBLE, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.WET_CAT_FOOD, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CAT_BRUSH, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.FEATHER_WAND, ModelTemplates.FLAT_HANDHELD_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CAT_HARNESS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CAT_COLLAR, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.FETCH_BALL, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.PET_JOURNAL, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.LITTER_SCOOP, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CLEAN_LITTER, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CAT_COLD_DROPS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CAT_TUMMY_TONIC, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CAT_VITAMIN_PASTE, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.PET_FIRST_AID_KIT, ModelTemplates.FLAT_ITEM);

		// Hamsters (carry_pouch uses custom component-dispatched model in resources)
		itemModels.generateFlatItem(HomesteadItems.HAMSTER_SEED_MIX, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.VEGGIE_TREATS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.HAMSTER_BEDDING, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.HAMSTER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);

		// Farming produce (crop seed items are generated automatically by createCropBlock)
		itemModels.generateFlatItem(HomesteadItems.TOMATO, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.STRAWBERRY, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CULINARY_HERBS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.DRIED_LAVENDER, ModelTemplates.FLAT_ITEM);

		// Shopkeeping & Guide (cooked meals use custom FoodQuality tier models in resources)
		itemModels.generateFlatItem(HomesteadItems.HOMESTEAD_COIN, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.SHOP_LEDGER, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.HOMESTEAD_GUIDE, ModelTemplates.FLAT_ITEM);
	}
}
