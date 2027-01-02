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
 * All needs are normalized to 0..100, where 100 is fully satisfied (so 100 bladder means "just went").
 */
public record CatCareState(
		int hunger,
		int happiness,
		int cleanliness,
		int affection,
		int walkCooldown,
		int walkTicks,
		int thirst,
		int bladder,
		CatAilment ailment,
		boolean stray
) {
	public static final int MAX_STAT = 100;
	public static final CatCareState DEFAULT = new CatCareState(85, 80, 90, 25, 0, 0, 85, 90, CatAilment.NONE, false);

	public static final Codec<CatCareState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("hunger", 85).forGetter(CatCareState::hunger),
			Codec.INT.optionalFieldOf("happiness", 80).forGetter(CatCareState::happiness),
			Codec.INT.optionalFieldOf("cleanliness", 90).forGetter(CatCareState::cleanliness),
			Codec.INT.optionalFieldOf("affection", 25).forGetter(CatCareState::affection),
			Codec.INT.optionalFieldOf("walk_cooldown", 0).forGetter(CatCareState::walkCooldown),
			Codec.INT.optionalFieldOf("walk_ticks", 0).forGetter(CatCareState::walkTicks),
			Codec.INT.optionalFieldOf("thirst", 85).forGetter(CatCareState::thirst),
			Codec.INT.optionalFieldOf("bladder", 90).forGetter(CatCareState::bladder),
			CatAilment.CODEC.optionalFieldOf("ailment", CatAilment.NONE).forGetter(CatCareState::ailment),
			Codec.BOOL.optionalFieldOf("stray", false).forGetter(CatCareState::stray)
	).apply(instance, CatCareState::new));

	public static final StreamCodec<ByteBuf, CatCareState> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CatCareState::hunger,
			ByteBufCodecs.VAR_INT, CatCareState::happiness,
			ByteBufCodecs.VAR_INT, CatCareState::cleanliness,
			ByteBufCodecs.VAR_INT, CatCareState::affection,
			ByteBufCodecs.VAR_INT, CatCareState::walkCooldown,
			ByteBufCodecs.VAR_INT, CatCareState::walkTicks,
			ByteBufCodecs.VAR_INT, CatCareState::thirst,
			ByteBufCodecs.VAR_INT, CatCareState::bladder,
			CatAilment.STREAM_CODEC, CatCareState::ailment,
			ByteBufCodecs.BOOL, CatCareState::stray,
			CatCareState::new
	);

	public CatCareState {
		hunger = clampStat(hunger);
		happiness = clampStat(happiness);
		cleanliness = clampStat(cleanliness);
		affection = clampStat(affection);
		walkCooldown = Math.max(0, walkCooldown);
		walkTicks = Math.max(0, walkTicks);
		thirst = clampStat(thirst);
		bladder = clampStat(bladder);
	}

	private static int clampStat(int value) {
		return Mth.clamp(value, 0, MAX_STAT);
	}

	/** Applies deltas to the four original care stats, leaving every other field untouched. */
	public CatCareState adjust(int hungerDelta, int happinessDelta, int cleanlinessDelta, int affectionDelta) {
		return new CatCareState(
				hunger + hungerDelta,
				happiness + happinessDelta,
				cleanliness + cleanlinessDelta,
				affection + affectionDelta,
				walkCooldown, walkTicks, thirst, bladder, ailment, stray
		);
	}

	public CatCareState adjustWater(int thirstDelta, int bladderDelta) {
		return new CatCareState(hunger, happiness, cleanliness, affection, walkCooldown, walkTicks,
				thirst + thirstDelta, bladder + bladderDelta, ailment, stray);
	}

	public CatCareState withWalkProgress(int newCooldown, int newWalkTicks) {
		return new CatCareState(hunger, happiness, cleanliness, affection, newCooldown, newWalkTicks,
				thirst, bladder, ailment, stray);
	}

	public CatCareState withAilment(CatAilment newAilment) {
		return new CatCareState(hunger, happiness, cleanliness, affection, walkCooldown, walkTicks,
				thirst, bladder, newAilment, stray);
	}

	public CatCareState withStray(boolean newStray) {
		return new CatCareState(hunger, happiness, cleanliness, affection, walkCooldown, walkTicks,
				thirst, bladder, ailment, newStray);
	}

	public boolean isHungry() {
		return hunger <= 55;
	}

	public boolean isThirsty() {
		return thirst <= 55;
	}

	public boolean needsLitter() {
		return cleanliness <= 65 || bladder <= 35;
	}

	public boolean wantsFurniture() {
		return happiness <= 70;
	}

	public boolean isSick() {
		return ailment != CatAilment.NONE;
	}

	public String moodKey() {
		if (isSick()) {
			return "mood.cozyhomestead.unwell";
		}
		int average = (hunger + happiness + cleanliness + thirst + bladder) / 5;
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
