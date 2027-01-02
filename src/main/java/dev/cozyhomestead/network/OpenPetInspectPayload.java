package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatTraining;
import dev.cozyhomestead.pet.cat.CatTrick;
import dev.cozyhomestead.pet.cat.KittenStage;
import dev.cozyhomestead.pet.dog.DogBreeds;
import dev.cozyhomestead.pet.dog.DogCare;
import dev.cozyhomestead.pet.dog.DogCareState;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;

import java.util.Arrays;
import java.util.List;

/**
 * For cats {@code variantLabel} is the breed's translation key; for hamsters it is the coat name.
 * Thirst, bladder, and ailment only apply to cats, and an empty {@code ailmentKey} means healthy.
 * {@code adoptedDay} is {@link PetBonds#UNKNOWN_DAY} for pets nobody has tamed yet.
 * Growth stage and trick progress (in {@link CatTrick} order) are empty for hamsters and dogs.
 */
public record OpenPetInspectPayload(
		String petName,
		Kind kind,
		String variantLabel,
		int hunger,
		int happiness,
		int thirdStat,
		int fourthStat,
		int walkCooldownSeconds,
		String moodKey,
		int thirst,
		int bladder,
		String ailmentKey,
		int adoptedDay,
		int daysTogether,
		int entityId,
		String stageKey,
		int growthPercent,
		List<Integer> trickProgress
) implements CustomPacketPayload {
	public enum Kind {
		CAT, DOG, HAMSTER
	}

	public boolean isCat() {
		return kind == Kind.CAT;
	}

	public static final Type<OpenPetInspectPayload> TYPE = new Type<>(HomesteadConstants.id("open_pet_inspect"));

	private static final StreamCodec<ByteBuf, List<Integer>> TRICKS_CODEC = ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list());

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenPetInspectPayload> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public OpenPetInspectPayload decode(RegistryFriendlyByteBuf buf) {
			return new OpenPetInspectPayload(
					ByteBufCodecs.STRING_UTF8.decode(buf),
					buf.readEnum(Kind.class),
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					TRICKS_CODEC.decode(buf)
			);
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buf, OpenPetInspectPayload value) {
			ByteBufCodecs.STRING_UTF8.encode(buf, value.petName());
			buf.writeEnum(value.kind());
			ByteBufCodecs.STRING_UTF8.encode(buf, value.variantLabel());
			ByteBufCodecs.VAR_INT.encode(buf, value.hunger());
			ByteBufCodecs.VAR_INT.encode(buf, value.happiness());
			ByteBufCodecs.VAR_INT.encode(buf, value.thirdStat());
			ByteBufCodecs.VAR_INT.encode(buf, value.fourthStat());
			ByteBufCodecs.VAR_INT.encode(buf, value.walkCooldownSeconds());
			ByteBufCodecs.STRING_UTF8.encode(buf, value.moodKey());
			ByteBufCodecs.VAR_INT.encode(buf, value.thirst());
			ByteBufCodecs.VAR_INT.encode(buf, value.bladder());
			ByteBufCodecs.STRING_UTF8.encode(buf, value.ailmentKey());
			ByteBufCodecs.VAR_INT.encode(buf, value.adoptedDay());
			ByteBufCodecs.VAR_INT.encode(buf, value.daysTogether());
			ByteBufCodecs.VAR_INT.encode(buf, value.entityId());
			ByteBufCodecs.STRING_UTF8.encode(buf, value.stageKey());
			ByteBufCodecs.VAR_INT.encode(buf, value.growthPercent());
			TRICKS_CODEC.encode(buf, value.trickProgress());
		}
	};

	public static OpenPetInspectPayload forCat(Cat cat, CatCareState state) {
		return new OpenPetInspectPayload(
				cat.getDisplayName().getString(),
				Kind.CAT,
				CatBreeds.translationKey(cat),
				state.hunger(),
				state.happiness(),
				state.cleanliness(),
				state.affection(),
				state.walkCooldown() / 20,
				state.moodKey(),
				state.thirst(),
				state.bladder(),
				state.isSick() ? state.ailment().translationKey() : "",
				PetBonds.adoptedDay(cat),
				PetBonds.daysTogether(cat),
				cat.getId(),
				KittenStage.of(cat).translationKey(),
				KittenStage.growthPercent(cat),
				Arrays.stream(CatTrick.values()).map(CatTraining.of(cat)::progressOf).toList()
		);
	}

	public static OpenPetInspectPayload forDog(Wolf dog) {
		DogCareState state = DogCare.get(dog);
		return new OpenPetInspectPayload(
				dog.getDisplayName().getString(),
				Kind.DOG,
				DogBreeds.translationKey(dog),
				state.hunger(),
				state.happiness(),
				state.cleanliness(),
				state.affection(),
				0,
				state.moodKey(),
				state.thirst(),
				0,
				"",
				PetBonds.adoptedDay(dog),
				PetBonds.daysTogether(dog),
				dog.getId(),
				"",
				100,
				List.of()
		);
	}

	public static OpenPetInspectPayload forHamster(HamsterEntity hamster) {
		String mood = (hamster.getHunger() + hamster.getHappiness()) / 2 >= 75
				? "mood.cozyhomestead.ecstatic"
				: "mood.cozyhomestead.content";
		return new OpenPetInspectPayload(
				hamster.getDisplayName().getString(),
				Kind.HAMSTER,
				hamster.getVariant().getSerializedName(),
				hamster.getHunger(),
				hamster.getHappiness(),
				hamster.getEnclosureBond(),
				hamster.isTame() ? 100 : 0,
				0,
				mood,
				0,
				0,
				"",
				PetBonds.adoptedDay(hamster),
				PetBonds.daysTogether(hamster),
				hamster.getId(),
				"",
				100,
				List.of()
		);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
