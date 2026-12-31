package dev.cozyhomestead;

import dev.cozyhomestead.cooking.SkilletBlock;
import dev.cozyhomestead.farming.HomesteadCropBlock;
import dev.cozyhomestead.farming.HomesteadFlowerBlock;
import dev.cozyhomestead.pet.cat.CatBowlBlock;
import dev.cozyhomestead.pet.cat.CatFurnitureBlock;
import dev.cozyhomestead.pet.cat.LitterBoxBlock;
import dev.cozyhomestead.pet.hamster.HamsterCageBlock;
import dev.cozyhomestead.pet.hamster.HamsterWheelBlock;
import dev.cozyhomestead.shop.MarketStallBlock;
import dev.cozyhomestead.shop.RegisterBlock;
import dev.cozyhomestead.shop.ShopSignBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public final class HomesteadBlocks {
	// Cat Care
	public static final CatBowlBlock CAT_BOWL = registerWithItem(
			HomesteadBlockItemIds.CAT_BOWL,
			CatBowlBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.6f).sound(SoundType.STONE).noOcclusion()
	);
	public static final LitterBoxBlock LITTER_BOX = registerWithItem(
			HomesteadBlockItemIds.LITTER_BOX,
			LitterBoxBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.7f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final CatFurnitureBlock CAT_SCRATCHING_POST = registerWithItem(
			HomesteadBlockItemIds.CAT_SCRATCHING_POST,
			props -> new CatFurnitureBlock(props, true),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final CatFurnitureBlock CAT_BED = registerWithItem(
			HomesteadBlockItemIds.CAT_BED,
			props -> new CatFurnitureBlock(props, false),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5f).sound(SoundType.WOOL).noOcclusion()
	);

	// Hamsters
	public static final HamsterCageBlock HAMSTER_CAGE = registerWithItem(
			HomesteadBlockItemIds.HAMSTER_CAGE,
			HamsterCageBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.GLASS).noOcclusion()
	);
	public static final HamsterWheelBlock HAMSTER_WHEEL = registerWithItem(
			HomesteadBlockItemIds.HAMSTER_WHEEL,
			HamsterWheelBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8f).sound(SoundType.WOOD).noOcclusion()
	);

	// Crops (block-only IDs; seeds live in HomesteadItems)
	public static final HomesteadCropBlock TOMATO_CROP = registerBlockOnly(
			HomesteadBlockIds.TOMATO_CROP,
			props -> new HomesteadCropBlock(props, () -> HomesteadItems.TOMATO_SEEDS),
			cropProperties()
	);
	public static final HomesteadCropBlock STRAWBERRY_CROP = registerBlockOnly(
			HomesteadBlockIds.STRAWBERRY_CROP,
			props -> new HomesteadCropBlock(props, () -> HomesteadItems.STRAWBERRY_SEEDS),
			cropProperties()
	);
	public static final HomesteadCropBlock HERB_CROP = registerBlockOnly(
			HomesteadBlockIds.HERB_CROP,
			props -> new HomesteadCropBlock(props, () -> HomesteadItems.HERB_SEEDS),
			cropProperties()
	);

	// Cozy Flowers
	public static final HomesteadFlowerBlock LAVENDER = registerWithItem(
			HomesteadBlockItemIds.LAVENDER,
			props -> new HomesteadFlowerBlock(MobEffects.REGENERATION, 6.0f, props),
			flowerProperties()
	);
	public static final HomesteadFlowerBlock COZY_SUNFLOWER = registerWithItem(
			HomesteadBlockItemIds.COZY_SUNFLOWER,
			props -> new HomesteadFlowerBlock(MobEffects.LUCK, 8.0f, props),
			flowerProperties()
	);

	// Cooking Station
	public static final SkilletBlock COOKING_SKILLET = registerWithItem(
			HomesteadBlockItemIds.COOKING_SKILLET,
			SkilletBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0f).sound(SoundType.METAL).noOcclusion()
	);

	// Shopkeeping
	public static final MarketStallBlock MARKET_STALL = registerWithItem(
			HomesteadBlockItemIds.MARKET_STALL,
			MarketStallBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.8f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final RegisterBlock TIP_REGISTER = registerWithItem(
			HomesteadBlockItemIds.TIP_REGISTER,
			RegisterBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).sound(SoundType.METAL).noOcclusion()
	);
	public static final ShopSignBlock SHOP_SIGN = registerWithItem(
			HomesteadBlockItemIds.SHOP_SIGN,
			ShopSignBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()
	);

	private HomesteadBlocks() {
	}

	private static BlockBehaviour.Properties cropProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT)
				.noCollision()
				.randomTicks()
				.instabreak()
				.sound(SoundType.CROP)
				.pushReaction(PushReaction.DESTROY);
	}

	private static BlockBehaviour.Properties flowerProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.PLANT)
				.noCollision()
				.instabreak()
				.sound(SoundType.GRASS)
				.pushReaction(PushReaction.DESTROY);
	}

	private static <T extends Block> T registerBlockOnly(
			ResourceKey<Block> id,
			Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties
	) {
		T block = factory.apply(properties.setId(id));
		return Registry.register(BuiltInRegistries.BLOCK, id, block);
	}

	private static <T extends Block> T registerWithItem(
			BlockItemId id,
			Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties
	) {
		T block = registerBlockOnly(id.block(), factory, properties);
		BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(id.item()).useBlockDescriptionPrefix());
		Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);
		return block;
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead blocks");
	}
}
