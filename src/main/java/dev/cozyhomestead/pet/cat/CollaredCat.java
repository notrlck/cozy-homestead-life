package dev.cozyhomestead.pet.cat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.pet.PetBonds;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.animal.feline.Cat;

/** Where and when one collared cat was last seen. {@code seenAt} is the overworld game time, {@code day} is for display. */
public record CollaredCat(CatFamily.Kin cat, GlobalPos pos, int day, long seenAt) {
	public static final Codec<CollaredCat> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			CatFamily.Kin.CODEC.fieldOf("cat").forGetter(CollaredCat::cat),
			GlobalPos.CODEC.fieldOf("pos").forGetter(CollaredCat::pos),
			Codec.INT.optionalFieldOf("day", PetBonds.UNKNOWN_DAY).forGetter(CollaredCat::day),
			Codec.LONG.optionalFieldOf("seen_at", 0L).forGetter(CollaredCat::seenAt)
	).apply(instance, CollaredCat::new));

	public static final StreamCodec<ByteBuf, CollaredCat> STREAM_CODEC = StreamCodec.composite(
			CatFamily.Kin.STREAM_CODEC, CollaredCat::cat,
			GlobalPos.STREAM_CODEC, CollaredCat::pos,
			ByteBufCodecs.VAR_INT, CollaredCat::day,
			ByteBufCodecs.VAR_LONG, CollaredCat::seenAt,
			CollaredCat::new
	);

	public static CollaredCat of(Cat cat) {
		return new CollaredCat(
				CatFamily.Kin.of(cat),
				GlobalPos.of(cat.level().dimension(), cat.blockPosition()),
				PetBonds.today(cat.level()),
				cat.level().getGameTime()
		);
	}
}
