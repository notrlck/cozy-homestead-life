package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadTags;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** The featured category, which changes every Overworld day, and the extra demand for warm food in the rain. */
public final class MarketDemand {
	private static final int BONUS_PERCENT = 25;
	private static final int RAINY_DAY_TIP = 1;
	private static final int SEASONAL_TIP = 1;

	private MarketDemand() {
	}

	public static DemandCategory featured(MinecraftServer server) {
		return featured(server, 0);
	}

	/** The category featured {@code daysAhead} days from today. */
	public static DemandCategory featured(MinecraftServer server, int daysAhead) {
		ServerLevel overworld = server.overworld();
		long day = Math.floorDiv(overworld.getDefaultClockTime(), 24000L);
		int offset = overworld.getAttachedOrElse(HomesteadAttachments.DEMAND_OFFSET, 0);
		DemandCategory[] categories = DemandCategory.values();
		return categories[(int) Math.floorMod(day + offset + daysAhead, (long) categories.length)];
	}

	/** Skips ahead to the next category. */
	public static DemandCategory rotate(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		int offset = overworld.getAttachedOrElse(HomesteadAttachments.DEMAND_OFFSET, 0);
		overworld.setAttached(HomesteadAttachments.DEMAND_OFFSET, (offset + 1) % DemandCategory.values().length);
		return featured(server);
	}

	/** Coins after the featured bonus, rounded to the nearest coin. */
	public static int withBonus(int coins, ItemStack stack, @Nullable DemandCategory featured) {
		return featured != null && featured.matches(stack)
				? coins + (coins * BONUS_PERCENT + 50) / 100
				: coins;
	}

	public static boolean isRainyDayFavorite(Level level, ItemStack stack) {
		return level.isRaining() && stack.is(HomesteadTags.Items.RAINY_DAY_FAVORITES);
	}

	/** One extra coin for the kind of goods the current season calls for. */
	public static int seasonalTip(ServerLevel level, ItemStack stack) {
		Season season = Seasons.current(level.getServer());
		return season != null && season.favorite().matches(stack) ? SEASONAL_TIP : 0;
	}

	public static int weatherTip(Level level, ItemStack stack) {
		return isRainyDayFavorite(level, stack) ? RAINY_DAY_TIP : 0;
	}
}
