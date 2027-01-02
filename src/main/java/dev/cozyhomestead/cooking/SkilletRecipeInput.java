package dev.cozyhomestead.cooking;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record SkilletRecipeInput(List<ItemStack> items, boolean oven) implements RecipeInput {
	@Override
	public ItemStack getItem(int index) {
		if (index < 0 || index >= items.size()) {
			return ItemStack.EMPTY;
		}
		return items.get(index);
	}

	@Override
	public int size() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}
		return true;
	}
}
