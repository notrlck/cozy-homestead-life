package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlockIds;
import dev.cozyhomestead.HomesteadBlockItemIds;
import dev.cozyhomestead.HomesteadTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.BlockItemIds;
import net.minecraft.tags.BlockTags;

import java.util.concurrent.CompletableFuture;

/**
 * 26.2 Block Tag datagen using {@code builder(TagKey)} + {@code BlockItemId} / {@code ResourceKey<Block>}
 * instead of removed {@code valueLookupBuilder} helpers.
 */
public class HomesteadBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
	public HomesteadBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		builder(HomesteadTags.Blocks.HEAT_SOURCES)
				.add(HomesteadBlockItemIds.COZY_STOVE)
				.add(BlockItemIds.CAMPFIRE, BlockItemIds.SOUL_CAMPFIRE, BlockItemIds.FURNACE, BlockItemIds.SMOKER, BlockItemIds.MAGMA_BLOCK);

		builder(HomesteadTags.Blocks.CAT_FURNITURE)
				.add(HomesteadBlockItemIds.CAT_SCRATCHING_POST, HomesteadBlockItemIds.CAT_BED)
				.add(HomesteadBlockItemIds.YARN_BALL, HomesteadBlockItemIds.CATNIP_MOUSE);

		builder(HomesteadTags.Blocks.SHOP_BLOCKS)
				.add(HomesteadBlockItemIds.MARKET_STALL, HomesteadBlockItemIds.TIP_REGISTER, HomesteadBlockItemIds.SHOP_SIGN);

		builder(HomesteadTags.Blocks.COZY_HOME_DECOR)
				.add(
						HomesteadBlockItemIds.COZY_CHAIR,
						HomesteadBlockItemIds.DINING_TABLE,
						HomesteadBlockItemIds.COZY_SOFA,
						HomesteadBlockItemIds.COZY_RUG,
						HomesteadBlockItemIds.COZY_LAMP,
						HomesteadBlockItemIds.KITCHEN_SINK,
						HomesteadBlockItemIds.BATHTUB,
						HomesteadBlockItemIds.TOILET,
						HomesteadBlockItemIds.COZY_STOVE,
						HomesteadBlockItemIds.CAT_BED,
						HomesteadBlockItemIds.COZY_BOOKSHELF,
						HomesteadBlockItemIds.POTTED_PLANT,
						HomesteadBlockItemIds.WINDOW_CURTAINS,
						HomesteadBlockItemIds.WALL_CLOCK,
						HomesteadBlockItemIds.DOORMAT,
						HomesteadBlockItemIds.PHOTO_FRAME,
						HomesteadBlockItemIds.SEASONAL_WREATH
				);

		builder(BlockTags.CROPS)
				.add(HomesteadBlockIds.TOMATO_CROP, HomesteadBlockIds.STRAWBERRY_CROP, HomesteadBlockIds.HERB_CROP);

		builder(BlockTags.SMALL_FLOWERS)
				.add(HomesteadBlockItemIds.LAVENDER, HomesteadBlockItemIds.COZY_SUNFLOWER);

		builder(BlockTags.MINEABLE_WITH_AXE)
				.add(
						HomesteadBlockItemIds.LITTER_BOX,
						HomesteadBlockItemIds.CAT_SCRATCHING_POST,
						HomesteadBlockItemIds.HAMSTER_CAGE,
						HomesteadBlockItemIds.HAMSTER_WHEEL,
						HomesteadBlockItemIds.HAMSTER_TUNNEL,
						HomesteadBlockItemIds.MARKET_STALL,
						HomesteadBlockItemIds.SHOP_SIGN,
						HomesteadBlockItemIds.STORE_COUNTER,
						HomesteadBlockItemIds.ADOPTION_COUNTER,
						HomesteadBlockItemIds.VET_COUNTER,
						HomesteadBlockItemIds.COZY_CHAIR,
						HomesteadBlockItemIds.DINING_TABLE,
						HomesteadBlockItemIds.COZY_SOFA,
						HomesteadBlockItemIds.COZY_LAMP,
						HomesteadBlockItemIds.KITCHEN_SINK,
						HomesteadBlockItemIds.COZY_BOOKSHELF,
						HomesteadBlockItemIds.WALL_CLOCK,
						HomesteadBlockItemIds.PHOTO_FRAME,
						HomesteadBlockItemIds.NOTICE_BOARD
				);

		builder(BlockTags.MINEABLE_WITH_PICKAXE)
				.add(HomesteadBlockItemIds.CAT_BOWL, HomesteadBlockItemIds.COOKING_SKILLET, HomesteadBlockItemIds.COZY_STOVE, HomesteadBlockItemIds.TIP_REGISTER)
				.add(HomesteadBlockItemIds.CAT_WATER_FOUNTAIN, HomesteadBlockItemIds.BATHTUB, HomesteadBlockItemIds.TOILET);
	}
}
