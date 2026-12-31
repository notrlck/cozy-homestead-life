package dev.cozyhomestead.farming;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

import java.util.function.Supplier;

/**
 * Reusable 26.2 crop block for Cozy Homestead crops (tomatoes, strawberries, culinary herbs).
 */
public class HomesteadCropBlock extends CropBlock {
	private final Supplier<Item> seedSupplier;

	public HomesteadCropBlock(Properties properties, Supplier<Item> seedSupplier) {
		super(properties);
		this.seedSupplier = seedSupplier;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seedSupplier.get();
	}
}
