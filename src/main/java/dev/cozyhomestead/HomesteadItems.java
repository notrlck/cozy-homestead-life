package dev.cozyhomestead;

import dev.cozyhomestead.cooking.CozyMealItem;
import dev.cozyhomestead.cooking.FoodQuality;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatBrushItem;
import dev.cozyhomestead.pet.cat.CatCollarItem;
import dev.cozyhomestead.pet.cat.CatHarnessItem;
import dev.cozyhomestead.pet.cat.CatMedicineItem;
import dev.cozyhomestead.pet.cat.FeatherWandItem;
import dev.cozyhomestead.pet.cat.PetJournalItem;
import dev.cozyhomestead.pet.dog.FetchBallItem;
import dev.cozyhomestead.pet.hamster.CarryPouchItem;
import dev.cozyhomestead.pet.hamster.HamsterTreatItem;
import dev.cozyhomestead.shop.HomesteadCoinItem;
import dev.cozyhomestead.shop.ShopLedgerItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.function.Function;

public final class HomesteadItems {
	// Cat Care
	public static final Item DRY_KIBBLE = register(HomesteadItemIds.DRY_KIBBLE, Item::new, new Item.Properties());
	public static final Item WET_CAT_FOOD = register(HomesteadItemIds.WET_CAT_FOOD, Item::new, new Item.Properties());
	public static final CatBrushItem CAT_BRUSH = register(HomesteadItemIds.CAT_BRUSH, CatBrushItem::new, new Item.Properties().stacksTo(1));
	public static final FeatherWandItem FEATHER_WAND = register(HomesteadItemIds.FEATHER_WAND, FeatherWandItem::new, new Item.Properties().stacksTo(1));
	public static final CatHarnessItem CAT_HARNESS = register(HomesteadItemIds.CAT_HARNESS, CatHarnessItem::new, new Item.Properties().stacksTo(1));
	public static final FetchBallItem FETCH_BALL = register(HomesteadItemIds.FETCH_BALL, FetchBallItem::new, new Item.Properties().stacksTo(16));
	public static final CatCollarItem CAT_COLLAR = register(HomesteadItemIds.CAT_COLLAR, CatCollarItem::new, new Item.Properties().stacksTo(16));
	public static final PetJournalItem PET_JOURNAL = register(HomesteadItemIds.PET_JOURNAL, PetJournalItem::new, new Item.Properties().stacksTo(1));
	public static final Item LITTER_SCOOP = register(HomesteadItemIds.LITTER_SCOOP, Item::new, new Item.Properties().stacksTo(1));
	public static final Item CLEAN_LITTER = register(HomesteadItemIds.CLEAN_LITTER, Item::new, new Item.Properties());
	public static final CatMedicineItem CAT_COLD_DROPS = register(
			HomesteadItemIds.CAT_COLD_DROPS,
			props -> new CatMedicineItem(props, CatAilment.COLD),
			new Item.Properties()
	);
	public static final CatMedicineItem CAT_TUMMY_TONIC = register(
			HomesteadItemIds.CAT_TUMMY_TONIC,
			props -> new CatMedicineItem(props, CatAilment.TUMMY_ACHE),
			new Item.Properties()
	);
	public static final CatMedicineItem CAT_VITAMIN_PASTE = register(
			HomesteadItemIds.CAT_VITAMIN_PASTE,
			props -> new CatMedicineItem(props, CatAilment.LOW_ENERGY),
			new Item.Properties()
	);
	public static final CatMedicineItem PET_FIRST_AID_KIT = register(
			HomesteadItemIds.PET_FIRST_AID_KIT,
			props -> new CatMedicineItem(props, null),
			new Item.Properties()
	);

	// Hamsters
	public static final HamsterTreatItem HAMSTER_SEED_MIX = register(
			HomesteadItemIds.HAMSTER_SEED_MIX,
			props -> new HamsterTreatItem(props, "tooltip.cozyhomestead.hamster_seed_mix"),
			new Item.Properties()
	);
	public static final HamsterTreatItem VEGGIE_TREATS = register(
			HomesteadItemIds.VEGGIE_TREATS,
			props -> new HamsterTreatItem(props, "tooltip.cozyhomestead.veggie_treats"),
			new Item.Properties()
	);
	public static final CarryPouchItem CARRY_POUCH = register(HomesteadItemIds.CARRY_POUCH, CarryPouchItem::new, new Item.Properties().stacksTo(1));
	public static final Item HAMSTER_BEDDING = register(HomesteadItemIds.HAMSTER_BEDDING, Item::new, new Item.Properties());
	public static final SpawnEggItem HAMSTER_SPAWN_EGG = register(
			HomesteadItemIds.HAMSTER_SPAWN_EGG,
			SpawnEggItem::new,
			new Item.Properties().spawnEgg(HomesteadEntities.HAMSTER)
	);

	// Farming Seeds & Produce
	public static final Item TOMATO_SEEDS = register(
			HomesteadItemIds.TOMATO_SEEDS,
			props -> new BlockItem(HomesteadBlocks.TOMATO_CROP, props),
			new Item.Properties()
	);
	public static final Item TOMATO = register(
			HomesteadItemIds.TOMATO,
			Item::new,
			new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).build())
	);
	public static final Item STRAWBERRY_SEEDS = register(
			HomesteadItemIds.STRAWBERRY_SEEDS,
			props -> new BlockItem(HomesteadBlocks.STRAWBERRY_CROP, props),
			new Item.Properties()
	);
	public static final Item STRAWBERRY = register(
			HomesteadItemIds.STRAWBERRY,
			Item::new,
			new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build())
	);
	public static final Item HERB_SEEDS = register(
			HomesteadItemIds.HERB_SEEDS,
			props -> new BlockItem(HomesteadBlocks.HERB_CROP, props),
			new Item.Properties()
	);
	public static final Item CULINARY_HERBS = register(HomesteadItemIds.CULINARY_HERBS, Item::new, new Item.Properties());
	public static final Item DRIED_LAVENDER = register(HomesteadItemIds.DRIED_LAVENDER, Item::new, new Item.Properties());

	// Cooked Meals & Drinks (with FoodQuality DataComponent)
	public static final CozyMealItem TOMATO_BASIL_SOUP = register(
			HomesteadItemIds.TOMATO_BASIL_SOUP,
			props -> new CozyMealItem(props, MobEffects.REGENERATION, 8),
			mealProperties(7, 0.7f)
	);
	public static final CozyMealItem HOMESTEAD_STEW = register(
			HomesteadItemIds.HOMESTEAD_STEW,
			props -> new CozyMealItem(props, MobEffects.SATURATION, 10),
			mealProperties(9, 0.8f)
	);
	public static final CozyMealItem STRAWBERRY_PASTRY = register(
			HomesteadItemIds.STRAWBERRY_PASTRY,
			props -> new CozyMealItem(props, MobEffects.SPEED, 7),
			mealProperties(6, 0.6f)
	);
	public static final CozyMealItem LAVENDER_HERBAL_TEA = register(
			HomesteadItemIds.LAVENDER_HERBAL_TEA,
			props -> new CozyMealItem(props, MobEffects.LUCK, 9),
			mealProperties(4, 0.5f)
	);
	public static final CozyMealItem ARTISAN_PET_TREATS = register(
			HomesteadItemIds.ARTISAN_PET_TREATS,
			props -> new CozyMealItem(props, MobEffects.LUCK, 6),
			mealProperties(2, 0.3f)
	);
	public static final CozyMealItem HERB_BASTED_FISH = register(
			HomesteadItemIds.HERB_BASTED_FISH,
			props -> new CozyMealItem(props, MobEffects.LUCK, 10),
			mealProperties(9, 0.85f)
	);
	public static final CozyMealItem WOODLAND_HUNTERS_STEW = register(
			HomesteadItemIds.WOODLAND_HUNTERS_STEW,
			props -> new CozyMealItem(props, MobEffects.SPEED, 12),
			mealProperties(11, 0.9f)
	);
	public static final CozyMealItem LAVENDER_GLAZED_POULTRY = register(
			HomesteadItemIds.LAVENDER_GLAZED_POULTRY,
			props -> new CozyMealItem(props, MobEffects.REGENERATION, 11),
			mealProperties(10, 0.85f)
	);
	public static final CozyMealItem CAMPFIRE_HERB_ROAST = register(
			HomesteadItemIds.CAMPFIRE_HERB_ROAST,
			props -> new CozyMealItem(props, MobEffects.RESISTANCE, 12),
			mealProperties(11, 0.9f)
	);

	public static final CozyMealItem FLUFFY_PANCAKES = register(
			HomesteadItemIds.FLUFFY_PANCAKES,
			props -> new CozyMealItem(props, MobEffects.SPEED, 9),
			mealProperties(7, 0.7f)
	);
	public static final CozyMealItem GARDEN_OMELETTE = register(
			HomesteadItemIds.GARDEN_OMELETTE,
			props -> new CozyMealItem(props, MobEffects.REGENERATION, 9),
			mealProperties(8, 0.75f)
	);
	public static final CozyMealItem BERRY_OATMEAL = register(
			HomesteadItemIds.BERRY_OATMEAL,
			props -> new CozyMealItem(props, MobEffects.SATURATION, 7),
			mealProperties(6, 0.6f)
	);
	public static final CozyMealItem HERB_BREAD = register(
			HomesteadItemIds.HERB_BREAD,
			props -> new CozyMealItem(props, MobEffects.RESISTANCE, 5),
			mealProperties(6, 0.7f)
	);
	public static final CozyMealItem LAVENDER_COOKIES = register(
			HomesteadItemIds.LAVENDER_COOKIES,
			props -> new CozyMealItem(props, MobEffects.LUCK, 4),
			mealProperties(3, 0.4f)
	);
	public static final CozyMealItem STRAWBERRY_PIE = register(
			HomesteadItemIds.STRAWBERRY_PIE,
			props -> new CozyMealItem(props, MobEffects.SPEED, 11),
			mealProperties(8, 0.7f)
	);

	// Shopkeeping & Guide
	public static final Item HOMESTEAD_COIN = register(HomesteadItemIds.HOMESTEAD_COIN, HomesteadCoinItem::new, new Item.Properties());
	public static final ShopLedgerItem SHOP_LEDGER = register(HomesteadItemIds.SHOP_LEDGER, ShopLedgerItem::new, new Item.Properties().stacksTo(1));
	public static final HomesteadGuideItem HOMESTEAD_GUIDE = register(HomesteadItemIds.HOMESTEAD_GUIDE, HomesteadGuideItem::new, new Item.Properties().stacksTo(1));

	private HomesteadItems() {
	}

	private static Item.Properties mealProperties(int nutrition, float saturation) {
		return new Item.Properties()
				.food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build())
				.component(HomesteadComponents.FOOD_QUALITY, FoodQuality.NORMAL);
	}

	private static <T extends Item> T register(ResourceKey<Item> id, Function<Item.Properties, T> factory, Item.Properties properties) {
		T item = factory.apply(properties.setId(id));
		return Registry.register(BuiltInRegistries.ITEM, id, item);
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead items");
	}
}
