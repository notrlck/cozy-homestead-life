package dev.cozyhomestead;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/**
 * 26.2-aligned standalone Item ResourceKeys (seeds, foods, pet care tools, currency, etc.).
 */
public final class HomesteadItemIds {
	// Cat care items
	public static final ResourceKey<Item> DRY_KIBBLE = create("dry_kibble");
	public static final ResourceKey<Item> WET_CAT_FOOD = create("wet_cat_food");
	public static final ResourceKey<Item> CAT_BRUSH = create("cat_brush");
	public static final ResourceKey<Item> FEATHER_WAND = create("feather_wand");
	public static final ResourceKey<Item> CAT_HARNESS = create("cat_harness");
	public static final ResourceKey<Item> FETCH_BALL = create("fetch_ball");
	public static final ResourceKey<Item> CAT_COLLAR = create("cat_collar");
	public static final ResourceKey<Item> PET_JOURNAL = create("pet_journal");
	public static final ResourceKey<Item> LITTER_SCOOP = create("litter_scoop");
	public static final ResourceKey<Item> CLEAN_LITTER = create("clean_litter");
	public static final ResourceKey<Item> CAT_COLD_DROPS = create("cat_cold_drops");
	public static final ResourceKey<Item> CAT_TUMMY_TONIC = create("cat_tummy_tonic");
	public static final ResourceKey<Item> CAT_VITAMIN_PASTE = create("cat_vitamin_paste");
	public static final ResourceKey<Item> PET_FIRST_AID_KIT = create("pet_first_aid_kit");

	// Hamster items
	public static final ResourceKey<Item> HAMSTER_SEED_MIX = create("hamster_seed_mix");
	public static final ResourceKey<Item> VEGGIE_TREATS = create("veggie_treats");
	public static final ResourceKey<Item> CARRY_POUCH = create("carry_pouch");
	public static final ResourceKey<Item> HAMSTER_BEDDING = create("hamster_bedding");
	public static final ResourceKey<Item> HAMSTER_SPAWN_EGG = create("hamster_spawn_egg");

	// Farming seeds & produce
	public static final ResourceKey<Item> TOMATO_SEEDS = create("tomato_seeds");
	public static final ResourceKey<Item> TOMATO = create("tomato");
	public static final ResourceKey<Item> STRAWBERRY_SEEDS = create("strawberry_seeds");
	public static final ResourceKey<Item> STRAWBERRY = create("strawberry");
	public static final ResourceKey<Item> HERB_SEEDS = create("herb_seeds");
	public static final ResourceKey<Item> CULINARY_HERBS = create("culinary_herbs");
	public static final ResourceKey<Item> DRIED_LAVENDER = create("dried_lavender");

	// Cooked meals & drinks
	public static final ResourceKey<Item> TOMATO_BASIL_SOUP = create("tomato_basil_soup");
	public static final ResourceKey<Item> HOMESTEAD_STEW = create("homestead_stew");
	public static final ResourceKey<Item> STRAWBERRY_PASTRY = create("strawberry_pastry");
	public static final ResourceKey<Item> LAVENDER_HERBAL_TEA = create("lavender_herbal_tea");
	public static final ResourceKey<Item> ARTISAN_PET_TREATS = create("artisan_pet_treats");
	public static final ResourceKey<Item> HERB_BASTED_FISH = create("herb_basted_fish");
	public static final ResourceKey<Item> WOODLAND_HUNTERS_STEW = create("woodland_hunters_stew");
	public static final ResourceKey<Item> LAVENDER_GLAZED_POULTRY = create("lavender_glazed_poultry");
	public static final ResourceKey<Item> CAMPFIRE_HERB_ROAST = create("campfire_herb_roast");

	public static final ResourceKey<Item> FLUFFY_PANCAKES = create("fluffy_pancakes");
	public static final ResourceKey<Item> GARDEN_OMELETTE = create("garden_omelette");
	public static final ResourceKey<Item> BERRY_OATMEAL = create("berry_oatmeal");
	public static final ResourceKey<Item> HERB_BREAD = create("herb_bread");
	public static final ResourceKey<Item> LAVENDER_COOKIES = create("lavender_cookies");
	public static final ResourceKey<Item> STRAWBERRY_PIE = create("strawberry_pie");

	// Shopkeeping & Guide
	public static final ResourceKey<Item> HOMESTEAD_COIN = create("homestead_coin");
	public static final ResourceKey<Item> SHOP_LEDGER = create("shop_ledger");
	public static final ResourceKey<Item> HOMESTEAD_GUIDE = create("homestead_guide");

	private HomesteadItemIds() {
	}

	private static ResourceKey<Item> create(String path) {
		return ResourceKey.create(Registries.ITEM, HomesteadConstants.id(path));
	}
}
