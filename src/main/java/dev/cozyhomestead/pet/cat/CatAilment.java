package dev.cozyhomestead.pet.cat;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Gentle, always-curable cat illness states. None of them ever hurt the cat.
 */
public enum CatAilment implements StringRepresentable {
	NONE("none", ParticleTypes.HAPPY_VILLAGER),
	COLD("cold", ParticleTypes.SNEEZE),
	TUMMY_ACHE("tummy_ache", ParticleTypes.WITCH),
	LOW_ENERGY("low_energy", ParticleTypes.WHITE_ASH);

	public static final Codec<CatAilment> CODEC = StringRepresentable.fromEnum(CatAilment::values);
	public static final StreamCodec<ByteBuf, CatAilment> STREAM_CODEC =
			ByteBufCodecs.VAR_INT.map(CatAilment::byOrdinal, CatAilment::ordinal);

	private final String name;
	private final SimpleParticleType particle;

	CatAilment(String name, SimpleParticleType particle) {
		this.name = name;
		this.particle = particle;
	}

	public SimpleParticleType particle() {
		return particle;
	}

	public String translationKey() {
		return "ailment.cozyhomestead." + name;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	private static CatAilment byOrdinal(int ordinal) {
		return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : NONE;
	}
}
