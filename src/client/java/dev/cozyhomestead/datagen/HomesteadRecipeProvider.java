package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class HomesteadRecipeProvider extends FabricRecipeProvider {
	public HomesteadRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
		return new RecipeProvider(registries, output) {
			@Override
			public void buildRecipes() {
				// Cat Care stations & tools
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.CAT_BOWL)
						.pattern("C C")
						.pattern("CCC")
						.define('C', Items.CLAY_BALL)
						.unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.LITTER_BOX)
						.pattern("P P")
						.pattern("PSP")
						.pattern("PPP")
						.define('P', ItemTags.PLANKS)
						.define('S', Items.SAND)
						.unlockedBy(getHasName(Items.SAND), has(Items.SAND))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.CAT_SCRATCHING_POST)
						.pattern(" S ")
						.pattern(" W ")
						.pattern("PPP")
						.define('S', Items.STRING)
						.define('W', ItemTags.LOGS)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(Items.STRING), has(Items.STRING))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.CAT_BED)
						.pattern("W W")
						.pattern("WWW")
						.define('W', ItemTags.WOOL)
						.unlockedBy("has_wool", has(ItemTags.WOOL))
						.save(output);

				shaped(RecipeCategory.TOOLS, HomesteadItems.CAT_BRUSH)
						.pattern("  F")
						.pattern(" S ")
						.pattern("P  ")
						.define('F', Items.FEATHER)
						.define('S', Items.STRING)
						.define('P', Items.STICK)
						.unlockedBy(getHasName(Items.FEATHER), has(Items.FEATHER))
						.save(output);

				shaped(RecipeCategory.TOOLS, HomesteadItems.FEATHER_WAND)
						.pattern("  F")
						.pattern(" PS")
						.pattern("P  ")
						.define('F', Items.FEATHER)
						.define('S', Items.STRING)
						.define('P', Items.STICK)
						.unlockedBy(getHasName(Items.STRING), has(Items.STRING))
						.save(output);

				shapeless(RecipeCategory.TOOLS, HomesteadItems.FETCH_BALL)
						.requires(Items.LEATHER)
						.requires(Items.STRING)
						.requires(ItemTags.WOOL)
						.unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.YARN_BALL)
						.pattern(" S ")
						.pattern("SWS")
						.pattern(" S ")
						.define('S', Items.STRING)
						.define('W', ItemTags.WOOL)
						.unlockedBy(getHasName(Items.STRING), has(Items.STRING))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.CATNIP_MOUSE)
						.pattern("SWH")
						.define('S', Items.STRING)
						.define('W', ItemTags.WOOL)
						.define('H', HomesteadItems.CULINARY_HERBS)
						.unlockedBy(getHasName(HomesteadItems.CULINARY_HERBS), has(HomesteadItems.CULINARY_HERBS))
						.save(output);

				shaped(RecipeCategory.TOOLS, HomesteadItems.CAT_HARNESS)
						.pattern("L L")
						.pattern(" S ")
						.pattern("L L")
						.define('L', Items.LEATHER)
						.define('S', Items.STRING)
						.unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
						.save(output);

				shaped(RecipeCategory.TOOLS, HomesteadItems.CAT_COLLAR)
						.pattern("LSL")
						.pattern(" T ")
						.define('L', Items.LEATHER)
						.define('S', Items.STRING)
						.define('T', Items.IRON_NUGGET)
						.unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
						.save(output);

				// Zero-mining surface alternative: fired clay name tag
				shaped(RecipeCategory.TOOLS, HomesteadItems.CAT_COLLAR)
						.pattern("LSL")
						.pattern(" T ")
						.define('L', Items.LEATHER)
						.define('S', Items.STRING)
						.define('T', Items.BRICK)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output, "cozyhomestead:cat_collar_brick");

				shapeless(RecipeCategory.TOOLS, HomesteadItems.PET_JOURNAL)
						.requires(Items.BOOK)
						.requires(Items.FEATHER)
						.unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
						.save(output);

				shaped(RecipeCategory.TOOLS, HomesteadItems.LITTER_SCOOP)
						.pattern(" I ")
						.pattern(" S ")
						.define('I', Items.IRON_INGOT)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
						.save(output);

				// Zero-mining surface alternative: fired riverbank brick scoop
				shaped(RecipeCategory.TOOLS, HomesteadItems.LITTER_SCOOP)
						.pattern(" B ")
						.pattern(" S ")
						.define('B', Items.BRICK)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output, "cozyhomestead:litter_scoop_brick");

				shapeless(RecipeCategory.MISC, HomesteadItems.CLEAN_LITTER, 4)
						.requires(Items.SAND)
						.requires(Items.CLAY_BALL)
						.unlockedBy(getHasName(Items.SAND), has(Items.SAND))
						.save(output);

				shapeless(RecipeCategory.FOOD, HomesteadItems.DRY_KIBBLE, 4)
						.requires(Items.WHEAT)
						.requires(Items.COD)
						.unlockedBy(getHasName(Items.COD), has(Items.COD))
						.save(output);

				shapeless(RecipeCategory.FOOD, HomesteadItems.WET_CAT_FOOD, 2)
						.requires(Items.SALMON)
						.requires(Items.BOWL)
						.unlockedBy(getHasName(Items.SALMON), has(Items.SALMON))
						.save(output);

				// Hamster blocks & items
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.HAMSTER_CAGE)
						.pattern("GGG")
						.pattern("G G")
						.pattern("PPP")
						.define('G', Items.GLASS_PANE)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(Items.GLASS_PANE), has(Items.GLASS_PANE))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.HAMSTER_WHEEL)
						.pattern(" S ")
						.pattern("S S")
						.pattern("PPP")
						.define('S', Items.STICK)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(Items.STICK), has(Items.STICK))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.HAMSTER_TUNNEL, 4)
						.pattern("GGG")
						.pattern("P P")
						.pattern("GGG")
						.define('G', Items.GLASS_PANE)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(HomesteadBlocks.HAMSTER_CAGE), has(HomesteadBlocks.HAMSTER_CAGE))
						.save(output);

				shaped(RecipeCategory.TOOLS, HomesteadItems.CARRY_POUCH)
						.pattern(" S ")
						.pattern("W W")
						.pattern(" WWW".trim())
						.define('S', Items.STRING)
						.define('W', ItemTags.WOOL)
						.unlockedBy("has_wool", has(ItemTags.WOOL))
						.save(output);

				shapeless(RecipeCategory.MISC, HomesteadItems.HAMSTER_BEDDING, 4)
						.requires(Items.PAPER)
						.requires(Items.WHEAT)
						.unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
						.save(output);

				shapeless(RecipeCategory.FOOD, HomesteadItems.HAMSTER_SEED_MIX, 4)
						.requires(Items.WHEAT_SEEDS)
						.requires(Items.PUMPKIN_SEEDS)
						.unlockedBy(getHasName(Items.WHEAT_SEEDS), has(Items.WHEAT_SEEDS))
						.save(output);

				shapeless(RecipeCategory.FOOD, HomesteadItems.VEGGIE_TREATS, 3)
						.requires(Items.CARROT)
						.requires(HomesteadItems.STRAWBERRY)
						.unlockedBy(getHasName(HomesteadItems.STRAWBERRY), has(HomesteadItems.STRAWBERRY))
						.save(output);

				// Farming seeds & dried lavender
				shapeless(RecipeCategory.MISC, HomesteadItems.TOMATO_SEEDS, 2)
						.requires(HomesteadItems.TOMATO)
						.unlockedBy(getHasName(HomesteadItems.TOMATO), has(HomesteadItems.TOMATO))
						.save(output);

				shapeless(RecipeCategory.MISC, HomesteadItems.STRAWBERRY_SEEDS, 2)
						.requires(HomesteadItems.STRAWBERRY)
						.unlockedBy(getHasName(HomesteadItems.STRAWBERRY), has(HomesteadItems.STRAWBERRY))
						.save(output);

				shapeless(RecipeCategory.MISC, HomesteadItems.HERB_SEEDS, 2)
						.requires(HomesteadItems.CULINARY_HERBS)
						.unlockedBy(getHasName(HomesteadItems.CULINARY_HERBS), has(HomesteadItems.CULINARY_HERBS))
						.save(output);

				shapeless(RecipeCategory.MISC, HomesteadItems.DRIED_LAVENDER, 2)
						.requires(HomesteadBlocks.LAVENDER)
						.unlockedBy(getHasName(HomesteadBlocks.LAVENDER), has(HomesteadBlocks.LAVENDER))
						.save(output);

				// Cooking Skillet (iron + zero-mining terracotta/brick & copper alternatives)
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COOKING_SKILLET)
						.pattern("II ")
						.pattern("IIS")
						.define('I', Items.IRON_INGOT)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COOKING_SKILLET)
						.pattern("BB ")
						.pattern("BBS")
						.define('B', Items.BRICK)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output, "cozyhomestead:cooking_skillet_brick");

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COOKING_SKILLET)
						.pattern("CC ")
						.pattern("CCS")
						.define('C', Items.COPPER_INGOT)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
						.save(output, "cozyhomestead:cooking_skillet_copper");

				// Cozy Stove (zero-mining bricks + campfire/coal)
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COZY_STOVE)
						.pattern("BBB")
						.pattern("BCB")
						.pattern("BBB")
						.define('B', Items.BRICK)
						.define('C', Items.CAMPFIRE)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output);

				// Shopkeeping (ore + zero-mining surface & Homestead Coin alternatives)
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.MARKET_STALL)
						.pattern("WWW")
						.pattern("P P")
						.pattern("PPP")
						.define('W', ItemTags.WOOL)
						.define('P', ItemTags.PLANKS)
						.unlockedBy("has_wool", has(ItemTags.WOOL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.TIP_REGISTER)
						.pattern("GGG")
						.pattern("GIG")
						.pattern("PPP")
						.define('G', Items.GOLD_NUGGET)
						.define('I', Items.IRON_INGOT)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.TIP_REGISTER)
						.pattern(" G ")
						.pattern("GBG")
						.pattern("PPP")
						.define('G', Items.GLASS)
						.define('B', Items.BRICK)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(Items.GLASS), has(Items.GLASS))
						.save(output, "cozyhomestead:tip_register_surface");

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.TIP_REGISTER)
						.pattern(" G ")
						.pattern("GCG")
						.pattern("PPP")
						.define('G', Items.GLASS)
						.define('C', HomesteadItems.HOMESTEAD_COIN)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(HomesteadItems.HOMESTEAD_COIN), has(HomesteadItems.HOMESTEAD_COIN))
						.save(output, "cozyhomestead:tip_register_coins");

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.SHOP_SIGN)
						.pattern("PPP")
						.pattern("PBP")
						.pattern(" S ")
						.define('P', ItemTags.PLANKS)
						.define('B', Items.GOLD_NUGGET)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.SHOP_SIGN)
						.pattern("PPP")
						.pattern("PTP")
						.pattern(" S ")
						.define('P', ItemTags.PLANKS)
						.define('T', Items.STRING)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.STRING), has(Items.STRING))
						.save(output, "cozyhomestead:shop_sign_surface");

				shapeless(RecipeCategory.TOOLS, HomesteadItems.SHOP_LEDGER)
						.requires(Items.BOOK)
						.requires(Items.GOLD_NUGGET)
						.unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
						.save(output);

				shapeless(RecipeCategory.TOOLS, HomesteadItems.SHOP_LEDGER)
						.requires(Items.BOOK)
						.requires(Items.INK_SAC)
						.requires(Items.FEATHER)
						.unlockedBy(getHasName(Items.INK_SAC), has(Items.INK_SAC))
						.save(output, "cozyhomestead:shop_ledger_surface");

				shapeless(RecipeCategory.TOOLS, HomesteadItems.SHOP_LEDGER)
						.requires(Items.BOOK)
						.requires(HomesteadItems.HOMESTEAD_COIN)
						.unlockedBy(getHasName(HomesteadItems.HOMESTEAD_COIN), has(HomesteadItems.HOMESTEAD_COIN))
						.save(output, "cozyhomestead:shop_ledger_coins");

				// Villager-run shop counters, bathroom fixtures & vet supplies (all zero-mining)
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.STORE_COUNTER)
						.pattern("WWW")
						.pattern("PBP")
						.pattern("PPP")
						.define('W', ItemTags.WOOL)
						.define('P', ItemTags.PLANKS)
						.define('B', Items.BARREL)
						.unlockedBy(getHasName(Items.BARREL), has(Items.BARREL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.ADOPTION_COUNTER)
						.pattern("WWW")
						.pattern("PFP")
						.pattern("PPP")
						.define('W', ItemTags.WOOL)
						.define('P', ItemTags.PLANKS)
						.define('F', Items.COD)
						.unlockedBy(getHasName(Items.COD), has(Items.COD))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.VET_COUNTER)
						.pattern("WWW")
						.pattern("PHP")
						.pattern("PPP")
						.define('W', ItemTags.WOOL)
						.define('P', ItemTags.PLANKS)
						.define('H', HomesteadItems.CULINARY_HERBS)
						.unlockedBy(getHasName(HomesteadItems.CULINARY_HERBS), has(HomesteadItems.CULINARY_HERBS))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.CAT_WATER_FOUNTAIN)
						.pattern(" C ")
						.pattern("CWC")
						.pattern("CCC")
						.define('C', Items.CLAY_BALL)
						.define('W', Items.GLASS)
						.unlockedBy(getHasName(Items.CLAY_BALL), has(Items.CLAY_BALL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.KITCHEN_SINK)
						.pattern("B B")
						.pattern("PBP")
						.pattern("PPP")
						.define('B', Items.BRICK)
						.define('P', ItemTags.PLANKS)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.BATHTUB)
						.pattern("B B")
						.pattern("BBB")
						.define('B', Items.BRICK)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.TOILET)
						.pattern("  B")
						.pattern("BBB")
						.pattern(" B ")
						.define('B', Items.BRICK)
						.unlockedBy(getHasName(Items.BRICK), has(Items.BRICK))
						.save(output);

				// Home furniture & decor (zero-mining)
				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COZY_CHAIR)
						.pattern("P  ")
						.pattern("PPP")
						.pattern("S S")
						.define('P', ItemTags.PLANKS)
						.define('S', Items.STICK)
						.unlockedBy("has_planks", has(ItemTags.PLANKS))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.DINING_TABLE)
						.pattern("PPP")
						.pattern("S S")
						.pattern("S S")
						.define('P', ItemTags.PLANKS)
						.define('S', Items.STICK)
						.unlockedBy("has_planks", has(ItemTags.PLANKS))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COZY_SOFA)
						.pattern("W W")
						.pattern("WWW")
						.pattern("S S")
						.define('W', ItemTags.WOOL)
						.define('S', Items.STICK)
						.unlockedBy("has_wool", has(ItemTags.WOOL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COZY_RUG, 4)
						.pattern("CCC")
						.pattern("CFC")
						.pattern("CCC")
						.define('C', ItemTags.WOOL_CARPETS)
						.define('F', HomesteadBlocks.COZY_SUNFLOWER)
						.unlockedBy("has_carpet", has(ItemTags.WOOL_CARPETS))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COZY_LAMP)
						.pattern("WWW")
						.pattern("WTW")
						.pattern(" S ")
						.define('W', ItemTags.WOOL)
						.define('T', Items.TORCH)
						.define('S', Items.STICK)
						.unlockedBy("has_wool", has(ItemTags.WOOL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.COZY_BOOKSHELF)
						.pattern("PPP")
						.pattern("BBB")
						.pattern("PPP")
						.define('P', ItemTags.WOODEN_SLABS)
						.define('B', Items.BOOK)
						.unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.POTTED_PLANT)
						.pattern("L")
						.pattern("F")
						.define('L', ItemTags.SAPLINGS)
						.define('F', Items.FLOWER_POT)
						.unlockedBy(getHasName(Items.FLOWER_POT), has(Items.FLOWER_POT))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.WINDOW_CURTAINS, 2)
						.pattern("SSS")
						.pattern("W W")
						.pattern("W W")
						.define('S', Items.STICK)
						.define('W', ItemTags.WOOL)
						.unlockedBy("has_wool", has(ItemTags.WOOL))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.WALL_CLOCK)
						.pattern(" P ")
						.pattern("PSP")
						.pattern(" P ")
						.define('P', ItemTags.PLANKS)
						.define('S', HomesteadBlocks.COZY_SUNFLOWER)
						.unlockedBy(getHasName(HomesteadBlocks.COZY_SUNFLOWER), has(HomesteadBlocks.COZY_SUNFLOWER))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.DOORMAT)
						.pattern("WWW")
						.define('W', Items.WHEAT)
						.unlockedBy(getHasName(Items.WHEAT), has(Items.WHEAT))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.PHOTO_FRAME)
						.pattern("SSS")
						.pattern("SPS")
						.pattern("SSS")
						.define('S', Items.STICK)
						.define('P', Items.PAPER)
						.unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.SEASONAL_WREATH)
						.pattern(" L ")
						.pattern("LSL")
						.pattern(" L ")
						.define('L', ItemTags.LEAVES)
						.define('S', Items.STRING)
						.unlockedBy(getHasName(Items.STRING), has(Items.STRING))
						.save(output);

				shaped(RecipeCategory.DECORATIONS, HomesteadBlocks.NOTICE_BOARD)
						.pattern("PPP")
						.pattern("PAP")
						.pattern("S S")
						.define('P', ItemTags.PLANKS)
						.define('A', Items.PAPER)
						.define('S', Items.STICK)
						.unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
						.save(output);

				shapeless(RecipeCategory.MISC, HomesteadItems.PET_FIRST_AID_KIT)
						.requires(Items.PAPER)
						.requires(Items.STRING)
						.requires(HomesteadItems.CULINARY_HERBS)
						.requires(HomesteadItems.DRIED_LAVENDER)
						.unlockedBy(getHasName(HomesteadItems.CULINARY_HERBS), has(HomesteadItems.CULINARY_HERBS))
						.save(output);

				shapeless(RecipeCategory.TOOLS, HomesteadItems.HOMESTEAD_GUIDE)
						.requires(Items.BOOK)
						.requires(Items.WHEAT_SEEDS)
						.unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
						.save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Cozy Homestead Recipes";
	}
}
