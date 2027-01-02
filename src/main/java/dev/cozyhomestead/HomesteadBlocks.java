package dev.cozyhomestead;

import dev.cozyhomestead.cooking.CozyStoveBlock;
import dev.cozyhomestead.cooking.SkilletBlock;
import dev.cozyhomestead.farming.HomesteadCropBlock;
import dev.cozyhomestead.farming.HomesteadFlowerBlock;
import dev.cozyhomestead.home.BathroomFixtureBlock;
import dev.cozyhomestead.home.ColoredFurnitureBlock;
import dev.cozyhomestead.home.CozyLampBlock;
import dev.cozyhomestead.home.CurtainsBlock;
import dev.cozyhomestead.home.FurnitureBlock;
import dev.cozyhomestead.home.PhotoFrameBlock;
import dev.cozyhomestead.home.WallClockBlock;
import dev.cozyhomestead.pet.cat.CatBedBlock;
import dev.cozyhomestead.pet.cat.CatBowlBlock;
import dev.cozyhomestead.pet.cat.CatFurnitureBlock;
import dev.cozyhomestead.pet.cat.LitterBoxBlock;
import dev.cozyhomestead.pet.hamster.HamsterCageBlock;
import dev.cozyhomestead.pet.hamster.HamsterTunnelBlock;
import dev.cozyhomestead.pet.hamster.HamsterWheelBlock;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.SeasonalWreathBlock;
import dev.cozyhomestead.shop.MarketStallBlock;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.NpcShopCounterBlock;
import dev.cozyhomestead.shop.RegisterBlock;
import dev.cozyhomestead.shop.ShopSignBlock;
import dev.cozyhomestead.village.NoticeBoardBlock;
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
			props -> new CatFurnitureBlock(props, CatFurnitureBlock.Kind.SCRATCHING_POST),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final CatBedBlock CAT_BED = registerWithItem(
			HomesteadBlockItemIds.CAT_BED,
			CatBedBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5f).sound(SoundType.WOOL).noOcclusion()
	);
	public static final CatFurnitureBlock YARN_BALL = registerWithItem(
			HomesteadBlockItemIds.YARN_BALL,
			props -> new CatFurnitureBlock(props, CatFurnitureBlock.Kind.TOY),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).instabreak().sound(SoundType.WOOL).noOcclusion().noCollision()
	);
	public static final CatFurnitureBlock CATNIP_MOUSE = registerWithItem(
			HomesteadBlockItemIds.CATNIP_MOUSE,
			props -> new CatFurnitureBlock(props, CatFurnitureBlock.Kind.TOY),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instabreak().sound(SoundType.WOOL).noOcclusion().noCollision()
	);
	public static final FurnitureBlock CAT_WATER_FOUNTAIN = registerWithItem(
			HomesteadBlockItemIds.CAT_WATER_FOUNTAIN,
			props -> new FurnitureBlock(props, Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0)),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.8f).sound(SoundType.STONE).noOcclusion()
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
	public static final HamsterTunnelBlock HAMSTER_TUNNEL = registerWithItem(
			HomesteadBlockItemIds.HAMSTER_TUNNEL,
			HamsterTunnelBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.4f).sound(SoundType.GLASS).noOcclusion()
	);

	// Crops (block-only IDs; seeds live in HomesteadItems)
	public static final HomesteadCropBlock TOMATO_CROP = registerBlockOnly(
			HomesteadBlockIds.TOMATO_CROP,
			props -> new HomesteadCropBlock(props, () -> HomesteadItems.TOMATO_SEEDS, Season.SUMMER),
			cropProperties()
	);
	public static final HomesteadCropBlock STRAWBERRY_CROP = registerBlockOnly(
			HomesteadBlockIds.STRAWBERRY_CROP,
			props -> new HomesteadCropBlock(props, () -> HomesteadItems.STRAWBERRY_SEEDS, Season.SPRING),
			cropProperties()
	);
	public static final HomesteadCropBlock HERB_CROP = registerBlockOnly(
			HomesteadBlockIds.HERB_CROP,
			props -> new HomesteadCropBlock(props, () -> HomesteadItems.HERB_SEEDS, Season.AUTUMN),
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
	public static final CozyStoveBlock COZY_STOVE = registerWithItem(
			HomesteadBlockItemIds.COZY_STOVE,
			CozyStoveBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(2.2f).sound(SoundType.STONE).noOcclusion()
					.lightLevel(state -> state.getValue(CozyStoveBlock.LIT) ? 13 : 0)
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

	// Villager-run shop counters (villager job sites)
	public static final NpcShopCounterBlock STORE_COUNTER = registerWithItem(
			HomesteadBlockItemIds.STORE_COUNTER,
			props -> new NpcShopCounterBlock(props, NpcShop.STORE),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.8f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final NpcShopCounterBlock ADOPTION_COUNTER = registerWithItem(
			HomesteadBlockItemIds.ADOPTION_COUNTER,
			props -> new NpcShopCounterBlock(props, NpcShop.ADOPTION),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(1.8f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final NpcShopCounterBlock VET_COUNTER = registerWithItem(
			HomesteadBlockItemIds.VET_COUNTER,
			props -> new NpcShopCounterBlock(props, NpcShop.VET),
			BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.8f).sound(SoundType.WOOD).noOcclusion()
	);

	// Home furniture
	public static final FurnitureBlock COZY_CHAIR = registerWithItem(
			HomesteadBlockItemIds.COZY_CHAIR,
			props -> new FurnitureBlock(props, Block.box(2.0, 0.0, 2.0, 14.0, 9.0, 14.0), 9.0 / 16.0),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final FurnitureBlock DINING_TABLE = registerWithItem(
			HomesteadBlockItemIds.DINING_TABLE,
			props -> new FurnitureBlock(props, Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final ColoredFurnitureBlock COZY_SOFA = registerWithItem(
			HomesteadBlockItemIds.COZY_SOFA,
			props -> new ColoredFurnitureBlock(props, Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), 8.0 / 16.0),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0f).sound(SoundType.WOOL).noOcclusion()
	);
	public static final ColoredFurnitureBlock COZY_RUG = registerWithItem(
			HomesteadBlockItemIds.COZY_RUG,
			props -> new ColoredFurnitureBlock(props, Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0)),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.2f).sound(SoundType.WOOL).noOcclusion()
	);
	public static final CozyLampBlock COZY_LAMP = registerWithItem(
			HomesteadBlockItemIds.COZY_LAMP,
			props -> new CozyLampBlock(props),
			BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6f).sound(SoundType.WOOD).noOcclusion()
					.lightLevel(state -> state.getValue(CozyLampBlock.LIT) ? 14 : 0)
	);
	public static final BathroomFixtureBlock KITCHEN_SINK = registerWithItem(
			HomesteadBlockItemIds.KITCHEN_SINK,
			props -> new BathroomFixtureBlock(props, Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0), BathroomFixtureBlock.Kind.SINK),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.4f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final BathroomFixtureBlock BATHTUB = registerWithItem(
			HomesteadBlockItemIds.BATHTUB,
			props -> new BathroomFixtureBlock(props, Block.box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0), BathroomFixtureBlock.Kind.BATHTUB),
			BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.4f).sound(SoundType.STONE).noOcclusion()
	);
	public static final BathroomFixtureBlock TOILET = registerWithItem(
			HomesteadBlockItemIds.TOILET,
			props -> new BathroomFixtureBlock(props, Block.box(3.0, 0.0, 2.0, 13.0, 10.0, 16.0), BathroomFixtureBlock.Kind.TOILET),
			BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.4f).sound(SoundType.STONE).noOcclusion()
	);

	// Home decor
	public static final FurnitureBlock COZY_BOOKSHELF = registerWithItem(
			HomesteadBlockItemIds.COZY_BOOKSHELF,
			props -> new FurnitureBlock(props, Block.box(0.0, 0.0, 5.0, 16.0, 16.0, 16.0)),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.WOOD).noOcclusion()
	);
	public static final FurnitureBlock POTTED_PLANT = registerWithItem(
			HomesteadBlockItemIds.POTTED_PLANT,
			props -> new FurnitureBlock(props, Block.box(4.5, 0.0, 4.5, 11.5, 14.0, 11.5)),
			BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).sound(SoundType.DECORATED_POT).noOcclusion()
	);
	public static final CurtainsBlock WINDOW_CURTAINS = registerWithItem(
			HomesteadBlockItemIds.WINDOW_CURTAINS,
			CurtainsBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.2f).sound(SoundType.WOOL).noOcclusion().noCollision()
	);
	public static final WallClockBlock WALL_CLOCK = registerWithItem(
			HomesteadBlockItemIds.WALL_CLOCK,
			WallClockBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.4f).sound(SoundType.WOOD).noOcclusion().noCollision()
	);
	public static final FurnitureBlock DOORMAT = registerWithItem(
			HomesteadBlockItemIds.DOORMAT,
			props -> new FurnitureBlock(props, Block.box(1.0, 0.0, 3.0, 15.0, 1.0, 13.0)),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.2f).sound(SoundType.WOOL).noOcclusion()
	);

	public static final PhotoFrameBlock PHOTO_FRAME = registerWithItem(
			HomesteadBlockItemIds.PHOTO_FRAME,
			PhotoFrameBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.4f).sound(SoundType.WOOD).noOcclusion().noCollision()
	);
	public static final SeasonalWreathBlock SEASONAL_WREATH = registerWithItem(
			HomesteadBlockItemIds.SEASONAL_WREATH,
			SeasonalWreathBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).sound(SoundType.GRASS).noOcclusion().noCollision()
	);
	public static final NoticeBoardBlock NOTICE_BOARD = registerWithItem(
			HomesteadBlockItemIds.NOTICE_BOARD,
			NoticeBoardBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.WOOD).noOcclusion()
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
