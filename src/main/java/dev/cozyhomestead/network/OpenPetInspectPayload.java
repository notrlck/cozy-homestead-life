package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.animal.feline.Cat;

public record OpenPetInspectPayload(
		String petName,
		boolean isCat,
		String variantLabel,
		int hunger,
		int happiness,
		int thirdStat,
		int fourthStat,
		int walkCooldownSeconds,
		String moodKey
) implements CustomPacketPayload {

	public static final Type<OpenPetInspectPayload> TYPE = new Type<>(HomesteadConstants.id("open_pet_inspect"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenPetInspectPayload> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public OpenPetInspectPayload decode(RegistryFriendlyByteBuf buf) {
			return new OpenPetInspectPayload(
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.BOOL.decode(buf),
					ByteBufCodecs.STRING_UTF8.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.VAR_INT.decode(buf),
					ByteBufCodecs.STRING_UTF8.decode(buf)
			);
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buf, OpenPetInspectPayload value) {
			ByteBufCodecs.STRING_UTF8.encode(buf, value.petName());
			ByteBufCodecs.BOOL.encode(buf, value.isCat());
			ByteBufCodecs.STRING_UTF8.encode(buf, value.variantLabel());
			ByteBufCodecs.VAR_INT.encode(buf, value.hunger());
			ByteBufCodecs.VAR_INT.encode(buf, value.happiness());
			ByteBufCodecs.VAR_INT.encode(buf, value.thirdStat());
			ByteBufCodecs.VAR_INT.encode(buf, value.fourthStat());
			ByteBufCodecs.VAR_INT.encode(buf, value.walkCooldownSeconds());
			ByteBufCodecs.STRING_UTF8.encode(buf, value.moodKey());
		}
	};

	public static OpenPetInspectPayload forCat(Cat cat, CatCareState state) {
		return new OpenPetInspectPayload(
				cat.getDisplayName().getString(),
				true,
				cat.isTame() ? "Tame Cat" : "Stray Cat",
				state.hunger(),
				state.happiness(),
				state.cleanliness(),
				state.affection(),
				state.walkCooldown() / 20,
				state.moodKey()
		);
	}

	public static OpenPetInspectPayload forHamster(HamsterEntity hamster) {
		String mood = (hamster.getHunger() + hamster.getHappiness()) / 2 >= 75
				? "mood.cozyhomestead.ecstatic"
				: "mood.cozyhomestead.content";
		return new OpenPetInspectPayload(
				hamster.getDisplayName().getString(),
				false,
				hamster.getVariant().getSerializedName(),
				hamster.getHunger(),
				hamster.getHappiness(),
				hamster.getEnclosureBond(),
				hamster.isTame() ? 100 : 0,
				0,
				mood
		);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
