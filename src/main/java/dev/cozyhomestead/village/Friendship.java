package dev.cozyhomestead.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Locale;

/**
 * What one villager thinks of one player. Days are counted from 1, so 0 means never.
 *
 * @param points 0 to {@link #MAX}
 */
public record Friendship(int points, int lastGiftDay, int lastRequestDay, int lastPresentDay) {
	public static final int MAX = 100;
	public static final Friendship NONE = new Friendship(0, 0, 0, 0);

	public static final Codec<Friendship> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("points", 0).forGetter(Friendship::points),
			Codec.INT.optionalFieldOf("last_gift_day", 0).forGetter(Friendship::lastGiftDay),
			Codec.INT.optionalFieldOf("last_request_day", 0).forGetter(Friendship::lastRequestDay),
			Codec.INT.optionalFieldOf("last_present_day", 0).forGetter(Friendship::lastPresentDay)
	).apply(instance, Friendship::new));

	public enum Level {
		STRANGER(0, 0),
		ACQUAINTANCE(20, 0),
		FRIEND(50, 1),
		BEST_FRIEND(80, 2);

		private final int pointsNeeded;
		private final int tip;

		Level(int pointsNeeded, int tip) {
			this.pointsNeeded = pointsNeeded;
			this.tip = tip;
		}

		public static Level of(int points) {
			Level reached = STRANGER;
			for (Level level : values()) {
				if (points >= level.pointsNeeded) {
					reached = level;
				}
			}
			return reached;
		}

		/** Extra coins on every purchase at the player's stall. */
		public int tip() {
			return tip;
		}

		public String translationKey() {
			return "friendship.cozyhomestead." + name().toLowerCase(Locale.ROOT);
		}
	}

	public Level level() {
		return Level.of(points);
	}

	public Friendship plus(int amount) {
		return new Friendship(Math.clamp(points + amount, 0, MAX), lastGiftDay, lastRequestDay, lastPresentDay);
	}

	public Friendship giftedOn(int day) {
		return new Friendship(points, day, lastRequestDay, lastPresentDay);
	}

	public Friendship helpedOn(int day) {
		return new Friendship(points, lastGiftDay, day, lastPresentDay);
	}

	public Friendship presentOn(int day) {
		return new Friendship(points, lastGiftDay, lastRequestDay, day);
	}
}
