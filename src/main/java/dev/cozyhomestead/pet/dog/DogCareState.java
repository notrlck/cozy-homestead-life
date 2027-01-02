package dev.cozyhomestead.pet.dog;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/** Needs of one dog, each from 0 to 100. */
public record DogCareState(int hunger, int thirst, int happiness, int cleanliness, int affection) {
	public static final DogCareState DEFAULT = new DogCareState(85, 85, 80, 90, 25);

	public static final Codec<DogCareState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("hunger", 85).forGetter(DogCareState::hunger),
			Codec.INT.optionalFieldOf("thirst", 85).forGetter(DogCareState::thirst),
			Codec.INT.optionalFieldOf("happiness", 80).forGetter(DogCareState::happiness),
			Codec.INT.optionalFieldOf("cleanliness", 90).forGetter(DogCareState::cleanliness),
			Codec.INT.optionalFieldOf("affection", 25).forGetter(DogCareState::affection)
	).apply(instance, DogCareState::new));

	public static final StreamCodec<ByteBuf, DogCareState> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, DogCareState::hunger,
			ByteBufCodecs.VAR_INT, DogCareState::thirst,
			ByteBufCodecs.VAR_INT, DogCareState::happiness,
			ByteBufCodecs.VAR_INT, DogCareState::cleanliness,
			ByteBufCodecs.VAR_INT, DogCareState::affection,
			DogCareState::new
	);

	public DogCareState {
		hunger = Mth.clamp(hunger, 0, 100);
		thirst = Mth.clamp(thirst, 0, 100);
		happiness = Mth.clamp(happiness, 0, 100);
		cleanliness = Mth.clamp(cleanliness, 0, 100);
		affection = Mth.clamp(affection, 0, 100);
	}

	public DogCareState adjust(int hungerDelta, int thirstDelta, int happinessDelta, int cleanlinessDelta, int affectionDelta) {
		return new DogCareState(hunger + hungerDelta, thirst + thirstDelta, happiness + happinessDelta,
				cleanliness + cleanlinessDelta, affection + affectionDelta);
	}

	public boolean isHungry() {
		return hunger <= 55;
	}

	public boolean isThirsty() {
		return thirst <= 55;
	}

	public String moodKey() {
		int average = (hunger + thirst + happiness + cleanliness) / 4;
		if (average >= 80 && affection >= 50) {
			return "mood.cozyhomestead.ecstatic";
		}
		if (average >= 65) {
			return "mood.cozyhomestead.content";
		}
		return average >= 40 ? "mood.cozyhomestead.restless" : "mood.cozyhomestead.neglected";
	}
}
