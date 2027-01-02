package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadComponents;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.HomesteadTags;
import dev.cozyhomestead.cooking.CozyMealItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * What the shopkeeper pays: {@code coins} for every {@code items} of a kind, so cheap goods sell in bundles.
 * Anything can be sold except coins and containers that still hold something (a hamster, items).
 */
public record SellPrice(int coins, int items) {
	/** Below market-stall prices on purpose, so running your own stall stays the better-paying option. */
	private static final float STALL_RATE = 0.6f;

	public static @Nullable SellPrice of(ItemStack stack) {
		if (stack.isEmpty() || stack.is(HomesteadItems.HOMESTEAD_COIN) || holdsSomething(stack)) {
			return null;
		}
		if (stack.is(Items.WHEAT) || stack.is(Items.CARROT) || stack.is(Items.POTATO)
				|| stack.is(Items.BEETROOT) || stack.is(Items.PUMPKIN)) {
			return each(1);
		}
		if (stack.getItem() instanceof CozyMealItem || isStallProduce(stack)) {
			return each(Math.max(1, (int) (ShopPreference.suggestedPrice(stack) * STALL_RATE)));
		}
		SellPrice known = KnownPrices.BY_ITEM.get(stack.getItem());
		return known != null ? known : general(stack);
	}

	/** Coins for {@code count} items; leftovers that do not fill a bundle are not sold. */
	public int coinsFor(int count) {
		return count / items * coins;
	}

	private static SellPrice each(int coins) {
		return new SellPrice(coins, 1);
	}

	private static boolean holdsSomething(ItemStack stack) {
		return stack.has(HomesteadComponents.HAMSTER_STATE)
				|| !stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).equals(ItemContainerContents.EMPTY)
				|| !stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty();
	}

	private static boolean isStallProduce(ItemStack stack) {
		return stack.is(HomesteadTags.Items.SHOP_PRODUCE)
				|| stack.is(HomesteadTags.Items.SHOP_FLOWERS)
				|| stack.is(ItemTags.BEE_FOOD)
				|| stack.is(HomesteadTags.Items.SHOP_FISH)
				|| stack.is(HomesteadTags.Items.SHOP_HUNTING_GOODS);
	}

	/** Fallback by rarity and kind for everything without a listed price, including other mods' items. */
	private static SellPrice general(ItemStack stack) {
		switch (stack.getRarity()) {
			case EPIC -> {
				return each(80);
			}
			case RARE -> {
				return each(25);
			}
			case UNCOMMON -> {
				return each(8);
			}
			default -> {
			}
		}
		if (stack.has(DataComponents.MAX_DAMAGE)) {
			return each(2);
		}
		FoodProperties food = stack.get(DataComponents.FOOD);
		if (food != null) {
			return each(Math.max(1, food.nutrition() / 4));
		}
		return stack.getMaxStackSize() > 16 ? new SellPrice(1, 8) : each(1);
	}

	// Holder keeps the table from touching items before registration
	private static final class KnownPrices {
		private static final Map<Item, SellPrice> BY_ITEM = new HashMap<>();

		static {
			// Everything the shops sell is bought back at half price
			for (NpcShop shop : NpcShop.values()) {
				for (NpcShop.Offer offer : shop.offers()) {
					int items = offer.count() * 2;
					BY_ITEM.putIfAbsent(offer.item().asItem(), offer.price() >= items
							? each(offer.price() / items)
							: new SellPrice(1, Math.ceilDiv(items, offer.price())));
				}
			}
			BY_ITEM.put(Items.COAL, new SellPrice(1, 2));
			BY_ITEM.put(Items.COPPER_INGOT, new SellPrice(1, 2));
			BY_ITEM.put(Items.LAPIS_LAZULI, new SellPrice(1, 2));
			BY_ITEM.put(Items.REDSTONE, new SellPrice(1, 4));
			BY_ITEM.put(Items.QUARTZ, new SellPrice(1, 2));
			BY_ITEM.put(Items.AMETHYST_SHARD, new SellPrice(1, 2));
			BY_ITEM.put(Items.IRON_INGOT, each(1));
			BY_ITEM.put(Items.IRON_BLOCK, each(9));
			BY_ITEM.put(Items.GOLD_INGOT, each(3));
			BY_ITEM.put(Items.GOLD_BLOCK, each(27));
			BY_ITEM.put(Items.ENDER_PEARL, each(3));
			BY_ITEM.put(Items.EMERALD, each(6));
			BY_ITEM.put(Items.EMERALD_BLOCK, each(54));
			BY_ITEM.put(Items.DIAMOND, each(20));
			BY_ITEM.put(Items.DIAMOND_BLOCK, each(180));
			BY_ITEM.put(Items.NETHERITE_SCRAP, each(20));
			BY_ITEM.put(Items.NETHERITE_INGOT, each(90));
			BY_ITEM.put(Items.NETHERITE_BLOCK, each(810));
		}
	}
}
