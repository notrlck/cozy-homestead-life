package dev.cozyhomestead.cooking;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Food quality tier attached via DataComponent to skillet-cooked dishes.
 * Affects both villager stall purchase value and cozy consumption buffs.
 */
public enum FoodQuality implements StringRepresentable {
	NORMAL(0, "normal", 1.0f, 0, 20 * 20, ChatFormatting.GRAY),
	COZY(1, "cozy", 1.5f, 0, 20 * 45, ChatFormatting.GOLD),
	ARTISANAL(2, "artisanal", 2.25f, 1, 20 * 90, ChatFormatting.LIGHT_PURPLE);

	public static final Codec<FoodQuality> CODEC = StringRepresentable.fromEnum(FoodQuality::values);
	public static final StreamCodec<ByteBuf, FoodQuality> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
			FoodQuality::byId,
			FoodQuality::id
	);

	private final int id;
	private final String name;
	private final float priceMultiplier;
	private final int buffAmplifier;
	private final int buffDurationTicks;
	private final ChatFormatting color;

	FoodQuality(int id, String name, float priceMultiplier, int buffAmplifier, int buffDurationTicks, ChatFormatting color) {
		this.id = id;
		this.name = name;
		this.priceMultiplier = priceMultiplier;
		this.buffAmplifier = buffAmplifier;
		this.buffDurationTicks = buffDurationTicks;
		this.color = color;
	}

	public int id() {
		return id;
	}

	public float priceMultiplier() {
		return priceMultiplier;
	}

	public int buffAmplifier() {
		return buffAmplifier;
	}

	public int buffDurationTicks() {
		return buffDurationTicks;
	}

	public ChatFormatting color() {
		return color;
	}

	public Component displayBadge() {
		return Component.translatable("quality.cozyhomestead." + name).withStyle(color);
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	public static FoodQuality byId(int id) {
		FoodQuality[] values = values();
		return values[Math.floorMod(id, values.length)];
	}
}
