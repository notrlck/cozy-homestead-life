package dev.cozyhomestead.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** One item sold at a Market Stall, as listed in the Tip Register. Days are counted from 1. */
public record Sale(int day, String item, String customer, int price, int tip) {
	public static final Codec<Sale> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.fieldOf("day").forGetter(Sale::day),
			Codec.STRING.fieldOf("item").forGetter(Sale::item),
			Codec.STRING.optionalFieldOf("customer", "").forGetter(Sale::customer),
			Codec.INT.fieldOf("price").forGetter(Sale::price),
			Codec.INT.optionalFieldOf("tip", 0).forGetter(Sale::tip)
	).apply(instance, Sale::new));

	public static final StreamCodec<ByteBuf, Sale> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, Sale::day,
			ByteBufCodecs.STRING_UTF8, Sale::item,
			ByteBufCodecs.STRING_UTF8, Sale::customer,
			ByteBufCodecs.VAR_INT, Sale::price,
			ByteBufCodecs.VAR_INT, Sale::tip,
			Sale::new
	);

	public int coins() {
		return price + tip;
	}
}
