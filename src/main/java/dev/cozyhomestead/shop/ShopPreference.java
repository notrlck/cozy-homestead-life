package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadTags;
import dev.cozyhomestead.cooking.CozyMealItem;
import dev.cozyhomestead.cooking.FoodQuality;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Evaluates villager shopping preferences and fair price ceilings for Market Stall goods.
 */
public final class ShopPreference {
	private ShopPreference() {
	}

	public static int suggestedPrice(ItemStack stack) {
		if (stack.isEmpty()) {
			return 1;
		}
		if (stack.getItem() instanceof CozyMealItem) {
			return CozyMealItem.effectiveSellValue(stack);
		}
		if (stack.is(HomesteadTags.Items.SHOP_PASTRIES) || stack.is(HomesteadTags.Items.SHOP_MEALS)) {
			return 8;
		}
		if (stack.is(HomesteadTags.Items.SHOP_PET_GOODS)) {
			return 6;
		}
		// Hunting pelts, leather, and trophy goods
		if (stack.is(Items.RABBIT_FOOT)) {
			return 10;
		}
		if (stack.is(Items.LEATHER)) {
			return 6;
		}
		if (stack.is(Items.RABBIT_HIDE)) {
			return 4;
		}
		// Fishing catches & cooked meats
		if (stack.is(Items.COOKED_SALMON) || stack.is(Items.COOKED_COD)) {
			return 6;
		}
		if (stack.is(Items.SALMON) || stack.is(Items.COD) || stack.is(Items.TROPICAL_FISH)) {
			return 4;
		}
		if (stack.is(Items.COOKED_BEEF)
				|| stack.is(Items.COOKED_MUTTON)
				|| stack.is(Items.COOKED_RABBIT)
				|| stack.is(Items.COOKED_PORKCHOP)
				|| stack.is(Items.COOKED_CHICKEN)) {
			return 6;
		}
		if (stack.is(Items.BEEF)
				|| stack.is(Items.MUTTON)
				|| stack.is(Items.RABBIT)
				|| stack.is(Items.PORKCHOP)
				|| stack.is(Items.CHICKEN)) {
			return 3;
		}
		if (stack.is(Items.FEATHER) || stack.is(Items.BONE)) {
			return 2;
		}
		if (stack.is(HomesteadTags.Items.SHOP_FLOWERS) || stack.is(ItemTags.BEE_FOOD)) {
			return 4;
		}
		if (stack.is(HomesteadTags.Items.SHOP_PRODUCE)) {
			return 3;
		}
		if (stack.is(Items.BREAD) || stack.is(Items.CAKE) || stack.is(Items.PUMPKIN_PIE)) {
			return 6;
		}
		return 3;
	}

	public static boolean isDesiredByVillager(Villager villager, ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		// Cozy homestead goods, flowers, meals, pastries, pet goods, fish, pelts & hunted meats
		if (stack.getItem() instanceof CozyMealItem
				|| stack.is(HomesteadTags.Items.SHOP_FLOWERS)
				|| stack.is(HomesteadTags.Items.SHOP_PRODUCE)
				|| stack.is(HomesteadTags.Items.SHOP_MEALS)
				|| stack.is(HomesteadTags.Items.SHOP_PASTRIES)
				|| stack.is(HomesteadTags.Items.SHOP_PET_GOODS)
				|| stack.is(HomesteadTags.Items.SHOP_FISH)
				|| stack.is(HomesteadTags.Items.SHOP_HUNTING_GOODS)
				|| stack.is(ItemTags.BEE_FOOD)) {
			return true;
		}
		// Profession-based bonus interest in vanilla produce/baked goods
		String profKey = villager.getVillagerData().profession().getRegisteredName();
		if (profKey.contains("farmer") || profKey.contains("butcher")) {
			return stack.is(Items.BREAD) || stack.is(Items.WHEAT) || stack.is(Items.CARROT) || stack.is(Items.POTATO);
		}
		return stack.is(Items.BREAD) || stack.is(Items.COOKIE) || stack.is(Items.CAKE) || stack.is(Items.PUMPKIN_PIE);
	}

	public static boolean isPriceAcceptable(Villager villager, ItemStack stack, int askingPrice) {
		int fair = suggestedPrice(stack);
		// Villagers accept up to 1.5x fair price (higher tolerance for Artisanal quality!)
		float tolerance = 1.5f;
		if (stack.getItem() instanceof CozyMealItem && CozyMealItem.getQuality(stack) == FoodQuality.ARTISANAL) {
			tolerance = 1.8f;
		}
		return askingPrice >= 1 && askingPrice <= Math.max(2, Math.round(fair * tolerance));
	}

	public static int computeTip(Villager villager, ItemStack stack) {
		int bonus = 0;
		String profKey = villager.getVillagerData().profession().getRegisteredName();
		if (profKey.contains("fisherman") && stack.is(HomesteadTags.Items.SHOP_FISH)) {
			bonus += 1;
		} else if (profKey.contains("leatherworker")
				&& (stack.is(Items.LEATHER) || stack.is(Items.RABBIT_HIDE) || stack.is(Items.RABBIT_FOOT))) {
			bonus += 1;
		} else if (profKey.contains("butcher") && stack.is(HomesteadTags.Items.SHOP_HUNTING_GOODS)) {
			bonus += 1;
		}

		if (stack.getItem() instanceof CozyMealItem) {
			FoodQuality quality = CozyMealItem.getQuality(stack);
			if (quality == FoodQuality.ARTISANAL) {
				return 2 + bonus;
			}
			if (quality == FoodQuality.COZY) {
				return 1 + bonus;
			}
		}
		return bonus + (villager.getRandom().nextInt(5) == 0 ? 1 : 0);
	}
}
