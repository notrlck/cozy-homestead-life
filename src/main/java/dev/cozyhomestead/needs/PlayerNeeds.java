package dev.cozyhomestead.needs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * Persisted & synced cozy player needs, 0..100 where 100 is fully satisfied.
 * Health and hunger stay vanilla. Resets to {@link #DEFAULT} on death.
 */
public record PlayerNeeds(int thirst, int bladder, int hygiene) {
	public static final int MAX = 100;
	public static final PlayerNeeds DEFAULT = new PlayerNeeds(90, 90, 90);

	public static final Codec<PlayerNeeds> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("thirst", 90).forGetter(PlayerNeeds::thirst),
			Codec.INT.optionalFieldOf("bladder", 90).forGetter(PlayerNeeds::bladder),
			Codec.INT.optionalFieldOf("hygiene", 90).forGetter(PlayerNeeds::hygiene)
	).apply(instance, PlayerNeeds::new));

	public static final StreamCodec<ByteBuf, PlayerNeeds> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, PlayerNeeds::thirst,
			ByteBufCodecs.VAR_INT, PlayerNeeds::bladder,
			ByteBufCodecs.VAR_INT, PlayerNeeds::hygiene,
			PlayerNeeds::new
	);

	public PlayerNeeds {
		thirst = Mth.clamp(thirst, 0, MAX);
		bladder = Mth.clamp(bladder, 0, MAX);
		hygiene = Mth.clamp(hygiene, 0, MAX);
	}

	public PlayerNeeds adjust(int thirstDelta, int bladderDelta, int hygieneDelta) {
		return new PlayerNeeds(thirst + thirstDelta, bladder + bladderDelta, hygiene + hygieneDelta);
	}
}
