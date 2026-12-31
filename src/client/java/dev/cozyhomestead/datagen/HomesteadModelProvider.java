package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.level.block.CropBlock;

public class HomesteadModelProvider extends FabricModelProvider {
	public HomesteadModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockModels) {
		// Interactive stations & furniture (placeholder trivial cubes; ready to swap with custom JSON models)
		blockModels.createTrivialCube(HomesteadBlocks.CAT_BOWL);
		blockModels.createTrivialCube(HomesteadBlocks.LITTER_BOX);
		blockModels.createTrivialCube(HomesteadBlocks.CAT_SCRATCHING_POST);
		blockModels.createTrivialCube(HomesteadBlocks.CAT_BED);
		blockModels.createTrivialCube(HomesteadBlocks.HAMSTER_CAGE);
		blockModels.createTrivialCube(HomesteadBlocks.HAMSTER_WHEEL);
		blockModels.createTrivialCube(HomesteadBlocks.COOKING_SKILLET);
		blockModels.createTrivialCube(HomesteadBlocks.MARKET_STALL);
		blockModels.createTrivialCube(HomesteadBlocks.TIP_REGISTER);
		blockModels.createTrivialCube(HomesteadBlocks.SHOP_SIGN);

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
		itemModels.generateFlatItem(HomesteadItems.CAT_HARNESS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.PET_JOURNAL, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.LITTER_SCOOP, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CLEAN_LITTER, ModelTemplates.FLAT_ITEM);

		// Hamsters
		itemModels.generateFlatItem(HomesteadItems.HAMSTER_SEED_MIX, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.VEGGIE_TREATS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CARRY_POUCH, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.HAMSTER_BEDDING, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.HAMSTER_SPAWN_EGG, ModelTemplates.FLAT_ITEM);

		// Farming produce (crop seed items are generated automatically by createCropBlock)
		itemModels.generateFlatItem(HomesteadItems.TOMATO, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.STRAWBERRY, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.CULINARY_HERBS, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.DRIED_LAVENDER, ModelTemplates.FLAT_ITEM);

		// Cooked meals
		itemModels.generateFlatItem(HomesteadItems.TOMATO_BASIL_SOUP, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.HOMESTEAD_STEW, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.STRAWBERRY_PASTRY, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.LAVENDER_HERBAL_TEA, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.ARTISAN_PET_TREATS, ModelTemplates.FLAT_ITEM);

		// Shopkeeping
		itemModels.generateFlatItem(HomesteadItems.HOMESTEAD_COIN, ModelTemplates.FLAT_ITEM);
		itemModels.generateFlatItem(HomesteadItems.SHOP_LEDGER, ModelTemplates.FLAT_ITEM);
	}
}
