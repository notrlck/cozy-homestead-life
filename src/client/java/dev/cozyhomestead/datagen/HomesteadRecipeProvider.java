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

				shaped(RecipeCategory.TOOLS, HomesteadItems.CAT_HARNESS)
						.pattern("L L")
						.pattern(" S ")
						.pattern("L L")
						.define('L', Items.LEATHER)
						.define('S', Items.STRING)
						.unlockedBy(getHasName(Items.LEATHER), has(Items.LEATHER))
						.save(output);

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
