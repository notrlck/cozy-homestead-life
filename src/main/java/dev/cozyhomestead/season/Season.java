package dev.cozyhomestead.season;

import dev.cozyhomestead.shop.DemandCategory;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;

import java.util.Locale;

/** The four seasons and the kind of goods villagers look for in each. */
public enum Season implements StringRepresentable {
	SPRING(DemandCategory.HERBS_AND_FLOWERS),
	SUMMER(DemandCategory.FISH),
	AUTUMN(DemandCategory.HUNTED_GOODS),
	WINTER(DemandCategory.KITCHEN_MEALS);

	public static final Codec<Season> CODEC = StringRepresentable.fromEnum(Season::values);
	public static final StreamCodec<ByteBuf, Season> STREAM_CODEC =
			ByteBufCodecs.VAR_INT.map(index -> values()[Math.floorMod(index, values().length)], Season::ordinal);

	private final DemandCategory favorite;

	Season(DemandCategory favorite) {
		this.favorite = favorite;
	}

	public DemandCategory favorite() {
		return favorite;
	}

	public String translationKey() {
		return "season.cozyhomestead." + getSerializedName();
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
