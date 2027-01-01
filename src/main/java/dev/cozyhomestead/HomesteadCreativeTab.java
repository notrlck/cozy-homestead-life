package dev.cozyhomestead;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class HomesteadCreativeTab {
	public static final ResourceKey<CreativeModeTab> MAIN_TAB_KEY =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, HomesteadConstants.id("cozy_homestead"));

	public static final CreativeModeTab MAIN_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			MAIN_TAB_KEY,
			FabricCreativeModeTab.builder()
					.title(Component.translatable("itemGroup.cozyhomestead.main"))
					.icon(() -> new ItemStack(HomesteadItems.TOMATO_BASIL_SOUP))
					.displayItems((params, output) -> {
						// Guide
						output.accept(HomesteadItems.HOMESTEAD_GUIDE);

						// Cat Care
						output.accept(HomesteadBlocks.CAT_BOWL);
						output.accept(HomesteadBlocks.LITTER_BOX);
						output.accept(HomesteadBlocks.CAT_SCRATCHING_POST);
						output.accept(HomesteadBlocks.CAT_BED);
						output.accept(HomesteadItems.DRY_KIBBLE);
						output.accept(HomesteadItems.WET_CAT_FOOD);
						output.accept(HomesteadItems.CAT_BRUSH);
						output.accept(HomesteadItems.CAT_HARNESS);
						output.accept(HomesteadItems.PET_JOURNAL);
						output.accept(HomesteadItems.LITTER_SCOOP);
						output.accept(HomesteadItems.CLEAN_LITTER);

						// Hamsters
						output.accept(HomesteadBlocks.HAMSTER_CAGE);
						output.accept(HomesteadBlocks.HAMSTER_WHEEL);
						output.accept(HomesteadItems.HAMSTER_SEED_MIX);
						output.accept(HomesteadItems.VEGGIE_TREATS);
						output.accept(HomesteadItems.CARRY_POUCH);
						output.accept(HomesteadItems.HAMSTER_BEDDING);
						output.accept(HomesteadItems.HAMSTER_SPAWN_EGG);

						// Farming & Flowers
						output.accept(HomesteadItems.TOMATO_SEEDS);
						output.accept(HomesteadItems.TOMATO);
						output.accept(HomesteadItems.STRAWBERRY_SEEDS);
						output.accept(HomesteadItems.STRAWBERRY);
						output.accept(HomesteadItems.HERB_SEEDS);
						output.accept(HomesteadItems.CULINARY_HERBS);
						output.accept(HomesteadBlocks.LAVENDER);
						output.accept(HomesteadItems.DRIED_LAVENDER);
						output.accept(HomesteadBlocks.COZY_SUNFLOWER);

						// Cooking
						output.accept(HomesteadBlocks.COOKING_SKILLET);
						output.accept(HomesteadItems.TOMATO_BASIL_SOUP);
						output.accept(HomesteadItems.HOMESTEAD_STEW);
						output.accept(HomesteadItems.STRAWBERRY_PASTRY);
						output.accept(HomesteadItems.LAVENDER_HERBAL_TEA);
						output.accept(HomesteadItems.ARTISAN_PET_TREATS);
						output.accept(HomesteadItems.HERB_BASTED_FISH);
						output.accept(HomesteadItems.WOODLAND_HUNTERS_STEW);
						output.accept(HomesteadItems.LAVENDER_GLAZED_POULTRY);
						output.accept(HomesteadItems.CAMPFIRE_HERB_ROAST);

						// Shopkeeping
						output.accept(HomesteadBlocks.MARKET_STALL);
						output.accept(HomesteadBlocks.TIP_REGISTER);
						output.accept(HomesteadBlocks.SHOP_SIGN);
						output.accept(HomesteadItems.HOMESTEAD_COIN);
						output.accept(HomesteadItems.SHOP_LEDGER);
					})
					.build()
	);

	private HomesteadCreativeTab() {
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead creative tab");
	}
}
