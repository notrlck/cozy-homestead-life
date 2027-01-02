package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.home.HomeColor;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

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
		dropColored(HomesteadBlocks.CAT_BED);
		dropSelf(HomesteadBlocks.HAMSTER_CAGE);
		dropSelf(HomesteadBlocks.HAMSTER_WHEEL);
		dropSelf(HomesteadBlocks.HAMSTER_TUNNEL);
		dropSelf(HomesteadBlocks.COOKING_SKILLET);
		dropSelf(HomesteadBlocks.COZY_STOVE);
		dropSelf(HomesteadBlocks.MARKET_STALL);
		dropSelf(HomesteadBlocks.TIP_REGISTER);
		dropSelf(HomesteadBlocks.SHOP_SIGN);
		dropSelf(HomesteadBlocks.CAT_WATER_FOUNTAIN);
		dropSelf(HomesteadBlocks.YARN_BALL);
		dropSelf(HomesteadBlocks.CATNIP_MOUSE);
		dropSelf(HomesteadBlocks.STORE_COUNTER);
		dropSelf(HomesteadBlocks.ADOPTION_COUNTER);
		dropSelf(HomesteadBlocks.VET_COUNTER);
		dropSelf(HomesteadBlocks.COZY_CHAIR);
		dropSelf(HomesteadBlocks.DINING_TABLE);
		dropColored(HomesteadBlocks.COZY_SOFA);
		dropColored(HomesteadBlocks.COZY_RUG);
		dropSelf(HomesteadBlocks.COZY_LAMP);
		dropSelf(HomesteadBlocks.KITCHEN_SINK);
		dropSelf(HomesteadBlocks.BATHTUB);
		dropSelf(HomesteadBlocks.TOILET);
		dropSelf(HomesteadBlocks.COZY_BOOKSHELF);
		dropSelf(HomesteadBlocks.POTTED_PLANT);
		dropColored(HomesteadBlocks.WINDOW_CURTAINS);
		dropSelf(HomesteadBlocks.WALL_CLOCK);
		dropSelf(HomesteadBlocks.DOORMAT);
		dropSelf(HomesteadBlocks.PHOTO_FRAME);
		dropSelf(HomesteadBlocks.SEASONAL_WREATH);
		dropSelf(HomesteadBlocks.NOTICE_BOARD);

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

	/** Keeps a dyed color on the item. Undyed blocks drop the plain item, so they stack with new ones. */
	private void dropColored(Block block) {
		add(block, LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool()
				.setRolls(ConstantValue.exactly(1.0f))
				.add(LootItem.lootTableItem(block).apply(CopyBlockState.copyState(block).copy(HomeColor.PROPERTY)
						.when(InvertedLootItemCondition.invert(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
								.setProperties(StatePropertiesPredicate.Builder.properties()
										.hasProperty(HomeColor.PROPERTY, HomeColor.CLASSIC)))))))));
	}

	private static LootItemBlockStatePropertyCondition.Builder matureCropCondition(CropBlock crop) {
		return LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
				.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, crop.getMaxAge()));
	}
}
