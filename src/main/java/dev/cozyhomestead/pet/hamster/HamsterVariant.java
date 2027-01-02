package dev.cozyhomestead.pet.hamster;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;

public enum HamsterVariant implements StringRepresentable {
	GOLDEN(0, "golden", 0xD49A52),
	CREAM(1, "cream", 0xF2DFC1),
	CINNAMON(2, "cinnamon", 0xB5683E),
	PANDA(3, "panda", 0x3A3A3A),
	FROST(4, "frost", 0xCFD8DC);

	public static final Codec<HamsterVariant> CODEC = StringRepresentable.fromEnum(HamsterVariant::values);
	public static final StreamCodec<ByteBuf, HamsterVariant> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
			HamsterVariant::byId,
			HamsterVariant::id
	);

	/** Price of a hamster at the Pet Store. */
	public static final int ADOPTION_PRICE = 20;

	private final int id;
	private final String name;
	private final int tintColor;

	HamsterVariant(int id, String name, int tintColor) {
		this.id = id;
		this.name = name;
		this.tintColor = tintColor;
	}

	public int id() {
		return id;
	}

	public int tintColor() {
		return tintColor;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	public String translationKey() {
		return "hamster_coat.cozyhomestead." + name;
	}

	public static HamsterVariant byId(int id) {
		HamsterVariant[] values = values();
		return values[Math.floorMod(id, values.length)];
	}

	public static HamsterVariant random(RandomSource random) {
		HamsterVariant[] values = values();
		return values[random.nextInt(values.length)];
	}
}
