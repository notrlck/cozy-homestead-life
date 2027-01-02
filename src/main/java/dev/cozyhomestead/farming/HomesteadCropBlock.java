package dev.cozyhomestead.farming;

import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * Reusable 26.2 crop block for Cozy Homestead crops (tomatoes, strawberries, culinary herbs).
 */
public class HomesteadCropBlock extends CropBlock {
	private final Supplier<Item> seedSupplier;
	private final Season favoriteSeason;

	public HomesteadCropBlock(Properties properties, Supplier<Item> seedSupplier, Season favoriteSeason) {
		super(properties);
		this.seedSupplier = seedSupplier;
		this.favoriteSeason = favoriteSeason;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int percent = Seasons.growthPercent(level, pos, favoriteSeason);
		if (percent < 100 && random.nextInt(100) >= percent) {
			return;
		}
		super.randomTick(state, level, pos, random);
		if (percent > 100 && random.nextInt(100) < percent - 100) {
			super.randomTick(level.getBlockState(pos), level, pos, random);
		}
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seedSupplier.get();
	}
}
