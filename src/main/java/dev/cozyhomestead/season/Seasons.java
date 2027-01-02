package dev.cozyhomestead.season;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Which season it is. Seasons follow the Overworld day, so existing worlds have them too. */
public final class Seasons {
	private static final int SYNC_INTERVAL = 40;
	private static final int FAVORITE_GROWTH_PERCENT = 150;
	private static final int WINTER_GROWTH_PERCENT = 50;

	private Seasons() {
	}

	/** Null while seasons are switched off. */
	public static @Nullable Season current(MinecraftServer server) {
		int length = HomesteadConfig.get().seasonDays();
		return length == 0 ? null : Season.values()[(int) (yearDay(server, length) / length)];
	}

	/** The day within the season, counted from 1. */
	public static int dayOfSeason(MinecraftServer server) {
		int length = HomesteadConfig.get().seasonDays();
		return length == 0 ? 0 : (int) (yearDay(server, length) % length) + 1;
	}

	private static long yearDay(MinecraftServer server, int length) {
		ServerLevel overworld = server.overworld();
		long day = Math.floorDiv(overworld.getDefaultClockTime(), 24000L);
		int offset = overworld.getAttachedOrElse(HomesteadAttachments.SEASON_OFFSET, 0);
		return Math.floorMod(day + offset, (long) length * Season.values().length);
	}

	/** Makes today the first day of {@code season}. */
	public static void set(MinecraftServer server, Season season) {
		int length = HomesteadConfig.get().seasonDays();
		if (length == 0) {
			return;
		}
		ServerLevel overworld = server.overworld();
		int offset = overworld.getAttachedOrElse(HomesteadAttachments.SEASON_OFFSET, 0);
		int year = length * Season.values().length;
		overworld.setAttached(HomesteadAttachments.SEASON_OFFSET,
				(int) Math.floorMod(offset + season.ordinal() * length - yearDay(server, length), (long) year));
	}

	/** The season as known to the player's client; null while seasons are switched off. */
	public static @Nullable Season of(Player player) {
		return player.getAttached(HomesteadAttachments.SEASON);
	}

	/** Tells each player about the current season, with a message when it changes. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % SYNC_INTERVAL != 0) {
			return;
		}
		Season season = current(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (of(player) != season) {
				player.setAttached(HomesteadAttachments.SEASON, season);
				if (season != null) {
					player.sendSystemMessage(Component.translatable("message.cozyhomestead.season." + season.getSerializedName()));
				}
			}
		}
	}

	/**
	 * Growth speed of a crop: faster in its favorite season, slower in winter unless a roof shelters it.
	 */
	public static int growthPercent(ServerLevel level, BlockPos pos, Season favorite) {
		Season season = current(level.getServer());
		if (season == favorite) {
			return FAVORITE_GROWTH_PERCENT;
		}
		return season == Season.WINTER && level.canSeeSky(pos) ? WINTER_GROWTH_PERCENT : 100;
	}

	public static boolean is(Level level, Season season) {
		return level instanceof ServerLevel serverLevel && current(serverLevel.getServer()) == season;
	}
}
