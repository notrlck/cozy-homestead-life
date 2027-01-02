package dev.cozyhomestead;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class HomesteadTags {
	public static final class Blocks {
		public static final TagKey<Block> HEAT_SOURCES = create("heat_sources");
		public static final TagKey<Block> CAT_FURNITURE = create("cat_furniture");
		public static final TagKey<Block> SHOP_BLOCKS = create("shop_blocks");
		/** Blocks that count towards the Cozy Home aura. */
		public static final TagKey<Block> COZY_HOME_DECOR = create("cozy_home_decor");

		private Blocks() {
		}

		private static TagKey<Block> create(String path) {
			return TagKey.create(Registries.BLOCK, HomesteadConstants.id(path));
		}
	}

	public static final class Items {
		public static final TagKey<Item> CAT_FOOD = create("cat_food");
		public static final TagKey<Item> HAMSTER_FOOD = create("hamster_food");
		public static final TagKey<Item> SHOP_FLOWERS = create("shop_flowers");
		public static final TagKey<Item> SHOP_PRODUCE = create("shop_produce");
		public static final TagKey<Item> SHOP_MEALS = create("shop_meals");
		public static final TagKey<Item> SHOP_PASTRIES = create("shop_pastries");
		public static final TagKey<Item> SHOP_PET_GOODS = create("shop_pet_goods");
		public static final TagKey<Item> SHOP_FISH = create("shop_fish");
		public static final TagKey<Item> SHOP_HUNTING_GOODS = create("shop_hunting_goods");
		/** Warm food and drinks that villagers look for while it rains. */
		public static final TagKey<Item> RAINY_DAY_FAVORITES = create("rainy_day_favorites");

		private Items() {
		}

		private static TagKey<Item> create(String path) {
			return TagKey.create(Registries.ITEM, HomesteadConstants.id(path));
		}
	}

	private HomesteadTags() {
	}
}
