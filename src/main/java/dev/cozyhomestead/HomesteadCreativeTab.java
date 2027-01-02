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
						output.accept(HomesteadBlocks.CAT_WATER_FOUNTAIN);
						output.accept(HomesteadBlocks.YARN_BALL);
						output.accept(HomesteadBlocks.CATNIP_MOUSE);
						output.accept(HomesteadItems.DRY_KIBBLE);
						output.accept(HomesteadItems.WET_CAT_FOOD);
						output.accept(HomesteadItems.CAT_BRUSH);
						output.accept(HomesteadItems.FEATHER_WAND);
						output.accept(HomesteadItems.CAT_HARNESS);
						output.accept(HomesteadItems.CAT_COLLAR);
						output.accept(HomesteadItems.FETCH_BALL);
						output.accept(HomesteadItems.PET_JOURNAL);
						output.accept(HomesteadItems.LITTER_SCOOP);
						output.accept(HomesteadItems.CLEAN_LITTER);
						output.accept(HomesteadItems.CAT_COLD_DROPS);
						output.accept(HomesteadItems.CAT_TUMMY_TONIC);
						output.accept(HomesteadItems.CAT_VITAMIN_PASTE);
						output.accept(HomesteadItems.PET_FIRST_AID_KIT);

						// Hamsters
						output.accept(HomesteadBlocks.HAMSTER_CAGE);
						output.accept(HomesteadBlocks.HAMSTER_WHEEL);
						output.accept(HomesteadBlocks.HAMSTER_TUNNEL);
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
						output.accept(HomesteadBlocks.COZY_STOVE);
						output.accept(HomesteadItems.TOMATO_BASIL_SOUP);
						output.accept(HomesteadItems.HOMESTEAD_STEW);
						output.accept(HomesteadItems.STRAWBERRY_PASTRY);
						output.accept(HomesteadItems.LAVENDER_HERBAL_TEA);
						output.accept(HomesteadItems.ARTISAN_PET_TREATS);
						output.accept(HomesteadItems.HERB_BASTED_FISH);
						output.accept(HomesteadItems.WOODLAND_HUNTERS_STEW);
						output.accept(HomesteadItems.LAVENDER_GLAZED_POULTRY);
						output.accept(HomesteadItems.CAMPFIRE_HERB_ROAST);
						output.accept(HomesteadItems.FLUFFY_PANCAKES);
						output.accept(HomesteadItems.GARDEN_OMELETTE);
						output.accept(HomesteadItems.BERRY_OATMEAL);
						output.accept(HomesteadItems.HERB_BREAD);
						output.accept(HomesteadItems.LAVENDER_COOKIES);
						output.accept(HomesteadItems.STRAWBERRY_PIE);

						// Shopkeeping
						output.accept(HomesteadBlocks.MARKET_STALL);
						output.accept(HomesteadBlocks.TIP_REGISTER);
						output.accept(HomesteadBlocks.SHOP_SIGN);
						output.accept(HomesteadItems.HOMESTEAD_COIN);
						output.accept(HomesteadItems.SHOP_LEDGER);
						output.accept(HomesteadBlocks.STORE_COUNTER);
						output.accept(HomesteadBlocks.ADOPTION_COUNTER);
						output.accept(HomesteadBlocks.VET_COUNTER);

						// Home furniture
						output.accept(HomesteadBlocks.COZY_CHAIR);
						output.accept(HomesteadBlocks.DINING_TABLE);
						output.accept(HomesteadBlocks.COZY_SOFA);
						output.accept(HomesteadBlocks.COZY_RUG);
						output.accept(HomesteadBlocks.COZY_LAMP);
						output.accept(HomesteadBlocks.KITCHEN_SINK);
						output.accept(HomesteadBlocks.BATHTUB);
						output.accept(HomesteadBlocks.TOILET);
						output.accept(HomesteadBlocks.COZY_BOOKSHELF);
						output.accept(HomesteadBlocks.POTTED_PLANT);
						output.accept(HomesteadBlocks.WINDOW_CURTAINS);
						output.accept(HomesteadBlocks.WALL_CLOCK);
						output.accept(HomesteadBlocks.DOORMAT);
						output.accept(HomesteadBlocks.PHOTO_FRAME);
						output.accept(HomesteadBlocks.SEASONAL_WREATH);
						output.accept(HomesteadBlocks.NOTICE_BOARD);
					})
					.build()
	);

	private HomesteadCreativeTab() {
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead creative tab");
	}
}
