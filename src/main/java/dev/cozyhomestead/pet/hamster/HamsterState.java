package dev.cozyhomestead.pet.hamster;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.pet.PetBonds;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * Immutable persisted snapshot of a hamster's identity and care stats.
 * Attached as a DataComponent on {@code CarryPouchItem} and stored inside {@code HamsterCageBlockEntity}.
 */
public record HamsterState(
		String customName,
		HamsterVariant variant,
		int hunger,
		int happiness,
		int enclosureBond,
		String ownerUuid,
		int adoptedDay
) {
	public static final HamsterState DEFAULT = new HamsterState("", HamsterVariant.GOLDEN, 85, 80, 20, "", PetBonds.UNKNOWN_DAY);

	public static final Codec<HamsterState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.optionalFieldOf("custom_name", "").forGetter(HamsterState::customName),
			HamsterVariant.CODEC.optionalFieldOf("variant", HamsterVariant.GOLDEN).forGetter(HamsterState::variant),
			Codec.INT.optionalFieldOf("hunger", 85).forGetter(HamsterState::hunger),
			Codec.INT.optionalFieldOf("happiness", 80).forGetter(HamsterState::happiness),
			Codec.INT.optionalFieldOf("enclosure_bond", 20).forGetter(HamsterState::enclosureBond),
			Codec.STRING.optionalFieldOf("owner_uuid", "").forGetter(HamsterState::ownerUuid),
			Codec.INT.optionalFieldOf("adopted_day", PetBonds.UNKNOWN_DAY).forGetter(HamsterState::adoptedDay)
	).apply(instance, HamsterState::new));

	public static final StreamCodec<ByteBuf, HamsterState> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, HamsterState::customName,
			HamsterVariant.STREAM_CODEC, HamsterState::variant,
			ByteBufCodecs.VAR_INT, HamsterState::hunger,
			ByteBufCodecs.VAR_INT, HamsterState::happiness,
			ByteBufCodecs.VAR_INT, HamsterState::enclosureBond,
			ByteBufCodecs.STRING_UTF8, HamsterState::ownerUuid,
			ByteBufCodecs.VAR_INT, HamsterState::adoptedDay,
			HamsterState::new
	);

	public HamsterState {
		customName = customName == null ? "" : customName;
		variant = variant == null ? HamsterVariant.GOLDEN : variant;
		hunger = Mth.clamp(hunger, 0, 100);
		happiness = Mth.clamp(happiness, 0, 100);
		enclosureBond = Mth.clamp(enclosureBond, 0, 100);
		ownerUuid = ownerUuid == null ? "" : ownerUuid;
	}

	public HamsterState withStats(int newHunger, int newHappiness, int newBond) {
		return new HamsterState(customName, variant, newHunger, newHappiness, newBond, ownerUuid, adoptedDay);
	}
}
