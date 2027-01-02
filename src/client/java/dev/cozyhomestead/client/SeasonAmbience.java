package dev.cozyhomestead.client;

import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/** A few drifting petals, fireflies, leaves, or snowflakes around the player, outdoors and depending on the season. */
public final class SeasonAmbience {
	private static final int RADIUS = 10;
	private static final int ODDS = 6;
	private static final int[] LEAF_COLORS = {0xFFD9822B, 0xFFB8432F, 0xFFE0B040};

	private SeasonAmbience() {
	}

	public static void tick(Minecraft client) {
		if (client.player == null || client.level == null || client.isPaused() || client.level.dimension() != Level.OVERWORLD) {
			return;
		}
		Season season = Seasons.of(client.player);
		RandomSource random = client.level.getRandom();
		if (season == null || random.nextInt(ODDS) != 0) {
			return;
		}
		BlockPos pos = client.player.blockPosition().offset(
				random.nextInt(2 * RADIUS + 1) - RADIUS, 1 + random.nextInt(5), random.nextInt(2 * RADIUS + 1) - RADIUS);
		ParticleOptions particle = particle(season, client.level, random);
		if (particle != null && client.level.getBlockState(pos).isAir() && client.level.canSeeSky(pos)) {
			client.level.addParticle(particle,
					pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(),
					0.0, season == Season.WINTER ? -0.04 : 0.0, 0.0);
		}
	}

	private static ParticleOptions particle(Season season, ClientLevel level, RandomSource random) {
		return switch (season) {
			case SPRING -> ParticleTypes.CHERRY_LEAVES;
			case SUMMER -> level.isDarkOutside() ? ParticleTypes.FIREFLY : null;
			case AUTUMN -> ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, LEAF_COLORS[random.nextInt(LEAF_COLORS.length)]);
			case WINTER -> ParticleTypes.SNOWFLAKE;
		};
	}
}
