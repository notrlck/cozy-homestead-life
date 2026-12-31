package dev.cozyhomestead.farming;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.registry.CompostableRegistry;

/**
 * Registers composting chances for Cozy Homestead seeds, crops, and flowers using 26.2's {@link CompostableRegistry}.
 */
public final class HomesteadFarming {
	private HomesteadFarming() {
	}

	public static void registerCompostables() {
		CompostableRegistry registry = CompostableRegistry.INSTANCE;
		// Seeds
		registry.add(HomesteadItems.TOMATO_SEEDS, 0.30f);
		registry.add(HomesteadItems.STRAWBERRY_SEEDS, 0.30f);
		registry.add(HomesteadItems.HERB_SEEDS, 0.30f);

		// Harvested crops & flowers
		registry.add(HomesteadItems.TOMATO, 0.65f);
		registry.add(HomesteadItems.STRAWBERRY, 0.65f);
		registry.add(HomesteadItems.CULINARY_HERBS, 0.50f);
		registry.add(HomesteadItems.DRIED_LAVENDER, 0.55f);
		registry.add(HomesteadBlocks.LAVENDER.asItem(), 0.65f);
		registry.add(HomesteadBlocks.COZY_SUNFLOWER.asItem(), 0.65f);

		// Baked goods
		registry.add(HomesteadItems.STRAWBERRY_PASTRY, 0.85f);
	}
}
