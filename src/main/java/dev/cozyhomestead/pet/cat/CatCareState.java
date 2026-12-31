package dev.cozyhomestead.pet.cat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * Persisted & synced per-cat realistic slice-of-life care state.
 * Stored via Fabric Data Attachments API ({@code cozyhomestead:cat_care}).
 * All needs are normalized to 0..100.
 */
public record CatCareState(
		int hunger,
		int happiness,
		int cleanliness,
		int affection,
		int walkCooldown,
		int walkTicks
) {
	public static final int MAX_STAT = 100;
	public static final CatCareState DEFAULT = new CatCareState(85, 80, 90, 25, 0, 0);

	public static final Codec<CatCareState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("hunger", 85).forGetter(CatCareState::hunger),
			Codec.INT.optionalFieldOf("happiness", 80).forGetter(CatCareState::happiness),
			Codec.INT.optionalFieldOf("cleanliness", 90).forGetter(CatCareState::cleanliness),
			Codec.INT.optionalFieldOf("affection", 25).forGetter(CatCareState::affection),
			Codec.INT.optionalFieldOf("walk_cooldown", 0).forGetter(CatCareState::walkCooldown),
			Codec.INT.optionalFieldOf("walk_ticks", 0).forGetter(CatCareState::walkTicks)
	).apply(instance, CatCareState::new));

	public static final StreamCodec<ByteBuf, CatCareState> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CatCareState::hunger,
			ByteBufCodecs.VAR_INT, CatCareState::happiness,
			ByteBufCodecs.VAR_INT, CatCareState::cleanliness,
			ByteBufCodecs.VAR_INT, CatCareState::affection,
			ByteBufCodecs.VAR_INT, CatCareState::walkCooldown,
			ByteBufCodecs.VAR_INT, CatCareState::walkTicks,
			CatCareState::new
	);

	public CatCareState {
		hunger = clampStat(hunger);
		happiness = clampStat(happiness);
		cleanliness = clampStat(cleanliness);
		affection = clampStat(affection);
		walkCooldown = Math.max(0, walkCooldown);
		walkTicks = Math.max(0, walkTicks);
	}

	private static int clampStat(int value) {
		return Mth.clamp(value, 0, MAX_STAT);
	}

	public CatCareState withHungerDelta(int delta) {
		return new CatCareState(hunger + delta, happiness, cleanliness, affection, walkCooldown, walkTicks);
	}

	public CatCareState withHappinessDelta(int delta) {
		return new CatCareState(hunger, happiness + delta, cleanliness, affection, walkCooldown, walkTicks);
	}

	public CatCareState withCleanlinessDelta(int delta) {
		return new CatCareState(hunger, happiness, cleanliness + delta, affection, walkCooldown, walkTicks);
	}

	public CatCareState withAffectionDelta(int delta) {
		return new CatCareState(hunger, happiness, cleanliness, affection + delta, walkCooldown, walkTicks);
	}

	public CatCareState withWalkProgress(int newCooldown, int newWalkTicks) {
		return new CatCareState(hunger, happiness, cleanliness, affection, newCooldown, newWalkTicks);
	}

	public boolean isHungry() {
		return hunger <= 55;
	}

	public boolean needsLitter() {
		return cleanliness <= 65;
	}

	public boolean wantsFurniture() {
		return happiness <= 70;
	}

	public String moodKey() {
		int average = (hunger + happiness + cleanliness) / 3;
		if (average >= 80 && affection >= 50) {
			return "mood.cozyhomestead.ecstatic";
		}
		if (average >= 65) {
			return "mood.cozyhomestead.content";
		}
		if (average >= 40) {
			return "mood.cozyhomestead.restless";
		}
		return "mood.cozyhomestead.neglected";
	}
}
