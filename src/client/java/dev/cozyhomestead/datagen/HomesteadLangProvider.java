package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class HomesteadLangProvider extends FabricLanguageProvider {
	public HomesteadLangProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, "en_us", registriesFuture);
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder t) {
		t.add("itemGroup.cozyhomestead.main", "Cozy Homestead Life");

		// Blocks
		t.add(HomesteadBlocks.CAT_BOWL, "Cat Bowl");
		t.add(HomesteadBlocks.LITTER_BOX, "Cat Litter Box");
		t.add(HomesteadBlocks.CAT_SCRATCHING_POST, "Cat Scratching Post");
		t.add(HomesteadBlocks.CAT_BED, "Cozy Cat Bed");
		t.add(HomesteadBlocks.HAMSTER_CAGE, "Hamster Cage");
		t.add(HomesteadBlocks.HAMSTER_WHEEL, "Hamster Wheel");
		t.add(HomesteadBlocks.TOMATO_CROP, "Tomato Crop");
		t.add(HomesteadBlocks.STRAWBERRY_CROP, "Strawberry Crop");
		t.add(HomesteadBlocks.HERB_CROP, "Culinary Herb Crop");
		t.add(HomesteadBlocks.LAVENDER, "Lavender");
		t.add(HomesteadBlocks.COZY_SUNFLOWER, "Cozy Sunflower");
		t.add(HomesteadBlocks.COOKING_SKILLET, "Cast-Iron Skillet");
		t.add(HomesteadBlocks.MARKET_STALL, "Market Stall");
		t.add(HomesteadBlocks.TIP_REGISTER, "Tip Jar & Register");
		t.add(HomesteadBlocks.SHOP_SIGN, "Shop Open/Closed Sign");

		// Items
		t.add(HomesteadItems.DRY_KIBBLE, "Dry Cat Kibble");
		t.add(HomesteadItems.WET_CAT_FOOD, "Wet Cat Food");
		t.add(HomesteadItems.CAT_BRUSH, "Cat Grooming Brush");
		t.add(HomesteadItems.CAT_HARNESS, "Cozy Cat Harness");
		t.add(HomesteadItems.PET_JOURNAL, "Pet Care Journal");
		t.add(HomesteadItems.LITTER_SCOOP, "Litter Scoop");
		t.add(HomesteadItems.CLEAN_LITTER, "Clean Cat Litter");
		t.add(HomesteadItems.HAMSTER_SEED_MIX, "Hamster Seed Mix");
		t.add(HomesteadItems.VEGGIE_TREATS, "Hamster Veggie Treats");
		t.add(HomesteadItems.CARRY_POUCH, "Hamster Carry Pouch");
		t.add(HomesteadItems.HAMSTER_BEDDING, "Soft Hamster Bedding");
		t.add(HomesteadItems.HAMSTER_SPAWN_EGG, "Hamster Spawn Egg");
		t.add(HomesteadItems.TOMATO_SEEDS, "Tomato Seeds");
		t.add(HomesteadItems.TOMATO, "Homestead Tomato");
		t.add(HomesteadItems.STRAWBERRY_SEEDS, "Strawberry Seeds");
		t.add(HomesteadItems.STRAWBERRY, "Sweet Strawberry");
		t.add(HomesteadItems.HERB_SEEDS, "Culinary Herb Seeds");
		t.add(HomesteadItems.CULINARY_HERBS, "Culinary Herbs");
		t.add(HomesteadItems.DRIED_LAVENDER, "Dried Lavender");
		t.add(HomesteadItems.TOMATO_BASIL_SOUP, "Tomato Basil Soup");
		t.add(HomesteadItems.HOMESTEAD_STEW, "Homestead Stew");
		t.add(HomesteadItems.STRAWBERRY_PASTRY, "Strawberry Pastry");
		t.add(HomesteadItems.LAVENDER_HERBAL_TEA, "Lavender Herbal Tea");
		t.add(HomesteadItems.ARTISAN_PET_TREATS, "Artisan Pet Treats");
		t.add(HomesteadItems.HERB_BASTED_FISH, "Herb-Basted Fish");
		t.add(HomesteadItems.WOODLAND_HUNTERS_STEW, "Woodland Hunter's Stew");
		t.add(HomesteadItems.LAVENDER_GLAZED_POULTRY, "Lavender-Glazed Poultry");
		t.add(HomesteadItems.CAMPFIRE_HERB_ROAST, "Campfire Herb Roast");
		t.add(HomesteadItems.HOMESTEAD_COIN, "Homestead Coin");
		t.add(HomesteadItems.SHOP_LEDGER, "Shopkeeper's Ledger");
		t.add(HomesteadItems.HOMESTEAD_GUIDE, "Homestead Field Guide");

		// Entity
		t.add(HomesteadEntities.HAMSTER, "Hamster");

		// Food types, quality tiers, moods
		t.add("food_type.cozyhomestead.empty", "Empty");
		t.add("food_type.cozyhomestead.dry_kibble", "Dry Kibble");
		t.add("food_type.cozyhomestead.wet_food", "Wet Food");
		t.add("food_type.cozyhomestead.milk", "Milk");

		t.add("quality.cozyhomestead.normal", "Normal");
		t.add("quality.cozyhomestead.cozy", "Cozy");
		t.add("quality.cozyhomestead.artisanal", "Artisanal");

		t.add("mood.cozyhomestead.ecstatic", "Ecstatic");
		t.add("mood.cozyhomestead.content", "Content");
		t.add("mood.cozyhomestead.restless", "Restless");
		t.add("mood.cozyhomestead.neglected", "Needs Care");

		// Tooltips
		t.add("tooltip.cozyhomestead.quality", "Quality: %s");
		t.add("tooltip.cozyhomestead.sell_value", "Suggested Stall Price: %s Coins");
		t.add("tooltip.cozyhomestead.carry_pouch.empty", "Empty - Right-click a Hamster to gently scoop it up.");
		t.add("tooltip.cozyhomestead.carry_pouch.occupant", "Carrying: %s");
		t.add("tooltip.cozyhomestead.carry_pouch.stats", "Hunger %s%% | Happiness %s%% | Bond %s%%");
		t.add("tooltip.cozyhomestead.hamster_seed_mix", "Wholesome seed mix for taming and feeding hamsters.");
		t.add("tooltip.cozyhomestead.veggie_treats", "Crunchy treats that boost hamster happiness and enclosure bond.");
		t.add("tooltip.cozyhomestead.shop_ledger", "View daily sales. Sneak + use with Emerald/Coins in offhand to exchange.");
		t.add("tooltip.cozyhomestead.homestead_guide", "Right-click to open the Cozy Homestead Life Field Guide.");

		// Guide Screen
		t.add("screen.cozyhomestead.guide.title", "Cozy Homestead Field Guide");
		t.add("screen.cozyhomestead.guide.tab.cat_care", "Cat Care");
		t.add("screen.cozyhomestead.guide.tab.hamsters", "Hamsters");
		t.add("screen.cozyhomestead.guide.tab.kitchen", "Kitchen");
		t.add("screen.cozyhomestead.guide.tab.shopkeeping", "Shop");
		t.add("screen.cozyhomestead.guide.tab.commands", "Commands");

		// Advancements
		t.add("advancement.cozyhomestead.root.title", "Cozy Homestead Life");
		t.add("advancement.cozyhomestead.root.description", "Begin your cozy homestead journey with pets, skillet cooking, and a neighborhood shop.");
		t.add("advancement.cozyhomestead.cat_care.first_setup.title", "Home Sweet Kitty");
		t.add("advancement.cozyhomestead.cat_care.first_setup.description", "Place a Cat Bowl or Cat Litter Box for your feline companion.");
		t.add("advancement.cozyhomestead.cat_care.groom_and_walk.title", "Purrs & Pavements");
		t.add("advancement.cozyhomestead.cat_care.groom_and_walk.description", "Brush a cat or take one on a cozy harness walk.");
		t.add("advancement.cozyhomestead.cat_care.cozy_bond.title", "Inseparable Companion");
		t.add("advancement.cozyhomestead.cat_care.cozy_bond.description", "Reach 75+ Affection with a well-cared-for cat.");
		t.add("advancement.cozyhomestead.hamsters.first_tame.title", "Pocket-Sized Pal");
		t.add("advancement.cozyhomestead.hamsters.first_tame.description", "Tame a wild Hamster with Seed Mix or Veggie Treats.");
		t.add("advancement.cozyhomestead.hamsters.carry_pouch.title", "Snug As a Bug");
		t.add("advancement.cozyhomestead.hamsters.carry_pouch.description", "Scoop a Hamster safely into a Carry Pouch.");
		t.add("advancement.cozyhomestead.hamsters.cage_and_wheel.title", "Wheel of Fortune");
		t.add("advancement.cozyhomestead.hamsters.cage_and_wheel.description", "House a Hamster in a Cage or spin a Hamster Wheel.");
		t.add("advancement.cozyhomestead.homestead_kitchen.first_cook.title", "Cast-Iron Comfort");
		t.add("advancement.cozyhomestead.homestead_kitchen.first_cook.description", "Cook and serve your first dish from a Cast-Iron Skillet.");
		t.add("advancement.cozyhomestead.homestead_kitchen.cozy_dish.title", "Home-Cooked Warmth");
		t.add("advancement.cozyhomestead.homestead_kitchen.cozy_dish.description", "Serve a Cozy-tier dish from the Cast-Iron Skillet.");
		t.add("advancement.cozyhomestead.homestead_kitchen.artisanal_dish.title", "Artisan Chef");
		t.add("advancement.cozyhomestead.homestead_kitchen.artisanal_dish.description", "Combine cozy heat and herbs to craft an Artisanal-tier dish.");
		t.add("advancement.cozyhomestead.shopkeeping.open_shop.title", "Open for Business");
		t.add("advancement.cozyhomestead.shopkeeping.open_shop.description", "Open a Market Stall or flip a Shop Sign to OPEN.");
		t.add("advancement.cozyhomestead.shopkeeping.first_sale.title", "First Customer");
		t.add("advancement.cozyhomestead.shopkeeping.first_sale.description", "Complete your first daytime sale to a browsing villager.");
		t.add("advancement.cozyhomestead.shopkeeping.dusk_summary.title", "Closing the Ledger");
		t.add("advancement.cozyhomestead.shopkeeping.dusk_summary.description", "Receive a Dusk Daily Sales Summary after a day of shopkeeping.");

		// Screens & Toasts
		t.add("screen.cozyhomestead.pet_journal.title", "Pet Care Journal");
		t.add("screen.cozyhomestead.pet_journal.mood", "Mood: %s");
		t.add("screen.cozyhomestead.market_stall.title", "Market Stall Pricing");
		t.add("screen.cozyhomestead.market_stall.status_open", "Shop: OPEN");
		t.add("screen.cozyhomestead.market_stall.status_closed", "Shop: CLOSED");
		t.add("toast.cozyhomestead.daily_sales.title", "Day %s Shop Summary");
		t.add("toast.cozyhomestead.daily_sales.body", "Sold %s item(s) for %s Coins");
		t.add("chat.cozyhomestead.daily_sales.report", "[Cozy Homestead] Dusk Report (Day %s): Sold %s item(s) for %s Homestead Coins. Featured item: %s.");

		// Gameplay actionbar messages
		t.add("message.cozyhomestead.cat_bowl.empty", "The cat bowl is empty. Fill with Kibble, Wet Food, Cooked Fish, or Milk.");
		t.add("message.cozyhomestead.cat_bowl.full", "The cat bowl is already full or holds another food type.");
		t.add("message.cozyhomestead.cat_bowl.filled", "Filled Cat Bowl with %s (%s/4 servings).");
		t.add("message.cozyhomestead.cat_bowl.status", "Cat Bowl: %s (%s/4 servings remaining).");
		t.add("message.cozyhomestead.litter_box.scooped", "Scooped %s waste clump(s). Box smells fresh!");
		t.add("message.cozyhomestead.litter_box.already_clean", "Litter box is already clean.");
		t.add("message.cozyhomestead.litter_box.refilled", "Refilled clean litter (%s/4).");
		t.add("message.cozyhomestead.litter_box.full_clean", "Litter box already has plenty of fresh litter.");
		t.add("message.cozyhomestead.litter_box.status", "Litter Box: Clean %s/4 | Waste %s/4");
		t.add("message.cozyhomestead.scratching_post.info", "Cat Scratching Post - nearby cats scratch here to boost happiness.");
		t.add("message.cozyhomestead.cat_bed.info", "Cozy Cat Bed - nearby cats nap here and wander less.");
		t.add("message.cozyhomestead.cat.cozy_walk", "Walking %s feels cozy! Affection increased.");
		t.add("message.cozyhomestead.cat.brushed", "Brushed %s (Cleanliness %s%%, Affection %s%%).");
		t.add("message.cozyhomestead.cat.fed_cooked_fish", "%s savored the fresh cooked fish! (+%s Happiness, +%s Affection)");
		t.add("message.cozyhomestead.cat_harness.clipped", "Clipped walking harness onto %s.");
		t.add("message.cozyhomestead.cat_harness.unclipped", "Unclipped walking harness from %s.");
		t.add("message.cozyhomestead.pet_journal.none_nearby", "No cat or hamster nearby to inspect.");

		t.add("message.cozyhomestead.hamster.tamed", "The hamster trusts you and is now tamed!");
		t.add("message.cozyhomestead.hamster.sit", "%s settles down to rest.");
		t.add("message.cozyhomestead.hamster.follow", "%s scurries along after you.");
		t.add("message.cozyhomestead.hamster_cage.placed", "Gently placed hamster into the cage.");
		t.add("message.cozyhomestead.hamster_cage.retrieved", "Scooped hamster from the cage into your Carry Pouch.");
		t.add("message.cozyhomestead.hamster_cage.bedding_refilled", "Fluffed fresh hamster bedding.");
		t.add("message.cozyhomestead.hamster_cage.water_refilled", "Refilled hamster water bottle.");
		t.add("message.cozyhomestead.hamster_cage.food_refilled", "Refilled hamster food dish.");
		t.add("message.cozyhomestead.hamster_cage.status_empty", "Empty Cage | Bedding %s/4 | Water %s/4 | Food %s/4");
		t.add("message.cozyhomestead.hamster_cage.status_occupied", "%s (Happy %s%%, Bond %s%%) | Bed %s/4 Water %s/4 Food %s/4");
		t.add("message.cozyhomestead.hamster_wheel.spun", "Gave the hamster wheel a gentle spin!");
		t.add("message.cozyhomestead.carry_pouch.full", "Carry Pouch is already holding a hamster!");
		t.add("message.cozyhomestead.carry_pouch.picked_up", "Tucked %s safely into your Carry Pouch.");
		t.add("message.cozyhomestead.carry_pouch.released", "Released %s from your Carry Pouch.");

		t.add("message.cozyhomestead.skillet.added", "Added ingredient (%s/%s).");
		t.add("message.cozyhomestead.skillet.collected", "Served %s [%s]!");
		t.add("message.cozyhomestead.skillet.status_heated", "Skillet (Hot): %s ingredients, %s%% cooked.");
		t.add("message.cozyhomestead.skillet.status_cold", "Skillet (Cold - place over campfire/smoker/furnace): %s ingredients (%s%%).");

		t.add("message.cozyhomestead.market_stall.stocked", "Displayed %s in Slot %s for %s Coins.");
		t.add("message.cozyhomestead.market_stall.full", "Market Stall display slots are full.");
		t.add("message.cozyhomestead.market_stall.collected_coins", "Collected %s Homestead Coins from stall drawer.");
		t.add("message.cozyhomestead.register.emerald_to_coins", "Exchanged 1 Emerald for %s Homestead Coins.");
		t.add("message.cozyhomestead.register.coins_to_emerald", "Exchanged %s Homestead Coins for 1 Emerald.");
		t.add("message.cozyhomestead.register.balance", "Register Balance: %s Homestead Coins.");
		t.add("message.cozyhomestead.register.withdrawn", "Withdrew %s Homestead Coins from the Register.");
		t.add("message.cozyhomestead.register.empty", "Register is empty (lifetime tips collected: %s).");
		t.add("message.cozyhomestead.shop_sign.opened", "Shop is now OPEN! (%s nearby stall(s) opened)");
		t.add("message.cozyhomestead.shop_sign.closed", "Shop is now CLOSED. (%s nearby stall(s) closed)");
		t.add("message.cozyhomestead.shop_ledger.report", "Shop Ledger | Today: %s sold (%s Coins) | Lifetime: %s sold (%s Coins)");
	}
}
