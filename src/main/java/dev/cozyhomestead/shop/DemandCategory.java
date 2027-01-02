package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.HomesteadTags;
import dev.cozyhomestead.cooking.CozyMealItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Groups of goods that take turns being the village's featured demand of the day. */
public enum DemandCategory {
	FISH {
		@Override
		public boolean matches(ItemStack stack) {
			return stack.is(HomesteadTags.Items.SHOP_FISH);
		}
	},
	HUNTED_GOODS {
		@Override
		public boolean matches(ItemStack stack) {
			return stack.is(HomesteadTags.Items.SHOP_HUNTING_GOODS);
		}
	},
	KITCHEN_MEALS {
		@Override
		public boolean matches(ItemStack stack) {
			return !PET_GOODS.matches(stack)
					&& (stack.getItem() instanceof CozyMealItem
							|| stack.is(HomesteadTags.Items.SHOP_MEALS)
							|| stack.is(HomesteadTags.Items.SHOP_PASTRIES));
		}
	},
	HERBS_AND_FLOWERS {
		@Override
		public boolean matches(ItemStack stack) {
			return stack.is(HomesteadTags.Items.SHOP_FLOWERS) || stack.is(HomesteadItems.CULINARY_HERBS);
		}
	},
	PET_GOODS {
		@Override
		public boolean matches(ItemStack stack) {
			return stack.is(HomesteadTags.Items.SHOP_PET_GOODS);
		}
	};

	public abstract boolean matches(ItemStack stack);

	public String translationKey() {
		return "demand.cozyhomestead." + name().toLowerCase(Locale.ROOT);
	}

	public static @Nullable DemandCategory byOrdinal(int ordinal) {
		return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
	}
}
