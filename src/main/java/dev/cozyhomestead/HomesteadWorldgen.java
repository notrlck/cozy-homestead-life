package dev.cozyhomestead;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Wild hamsters and flower patches in gentle surface biomes. */
public final class HomesteadWorldgen {
	public static final ResourceKey<PlacedFeature> LAVENDER_PATCH = placedFeature("lavender_patch");
	public static final ResourceKey<PlacedFeature> COZY_SUNFLOWER_PATCH = placedFeature("cozy_sunflower_patch");

	private HomesteadWorldgen() {
	}

	private static ResourceKey<PlacedFeature> placedFeature(String path) {
		return ResourceKey.create(Registries.PLACED_FEATURE, HomesteadConstants.id(path));
	}

	public static void initialize() {
		SpawnPlacements.register(
				HomesteadEntities.HAMSTER,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				Animal::checkAnimalSpawnRules
		);
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FLOWER_FOREST),
				MobCategory.CREATURE, HomesteadEntities.HAMSTER, 5, 1, 2);
		// Meadows have few other animals, so the same weight would make hamsters the most common one there
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(Biomes.MEADOW),
				MobCategory.CREATURE, HomesteadEntities.HAMSTER, 1, 1, 2);

		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.FLOWER_FOREST, Biomes.PLAINS),
				GenerationStep.Decoration.VEGETAL_DECORATION, LAVENDER_PATCH);
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(Biomes.SUNFLOWER_PLAINS, Biomes.PLAINS),
				GenerationStep.Decoration.VEGETAL_DECORATION, COZY_SUNFLOWER_PATCH);
	}
}
