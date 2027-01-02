package dev.cozyhomestead.village;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Keeps vanilla villages off steep hillsides and out of lakes, so that their streets are easy to walk. Only the
 * choice of the site changes: terrain, village layouts, and villages that already exist stay as they are.
 */
public final class VillageTerrain {
	private static final int MAX_RELIEF = 16;
	private static final int MAX_WET_SAMPLES = 15;
	private static final int SAMPLE_RADIUS = 48;
	private static final int SAMPLE_STEP = 16;
	/** This many of the 49 samples may stick out at either end: a single hill or ravine can be walked around. */
	private static final int IGNORED_EXTREMES = 4;

	private VillageTerrain() {
	}

	/**
	 * @param relief     height difference in blocks across the site, without the few highest and lowest samples
	 * @param wetSamples number of samples that are water
	 */
	public record Site(int relief, int wetSamples) {
		public boolean isWalkable() {
			return relief <= MAX_RELIEF && wetSamples <= MAX_WET_SAMPLES;
		}

		/** Lower is easier to walk. */
		public int roughness() {
			return relief + wetSamples;
		}
	}

	public static boolean isWalkable(Structure.GenerationContext context) {
		// Hardly any spot of an amplified world would pass, and the search for a village would go on and on.
		return context.chunkGenerator() instanceof NoiseBasedChunkGenerator generator
				&& generator.generatorSettings().is(NoiseGeneratorSettings.AMPLIFIED)
				|| survey(context.chunkGenerator(), context.randomState(), context.heightAccessor(), context.chunkPos()).isWalkable();
	}

	/** Measures the natural terrain around {@code center}, whether or not it has been generated yet. */
	public static Site survey(ChunkGenerator generator, RandomState randomState, LevelHeightAccessor level, ChunkPos center) {
		IntList heights = new IntArrayList();
		int wet = 0;
		for (int x = -SAMPLE_RADIUS; x <= SAMPLE_RADIUS; x += SAMPLE_STEP) {
			for (int z = -SAMPLE_RADIUS; z <= SAMPLE_RADIUS; z += SAMPLE_STEP) {
				int height = generator.getBaseHeight(center.getMiddleBlockX() + x, center.getMiddleBlockZ() + z,
						Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
				heights.add(height);
				// The water surface lies exactly at sea level, dry land above it
				if (height == generator.getSeaLevel()) {
					wet++;
				}
			}
		}
		heights.sort(null);
		return new Site(heights.getInt(heights.size() - 1 - IGNORED_EXTREMES) - heights.getInt(IGNORED_EXTREMES), wet);
	}
}
