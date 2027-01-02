package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BuyOfferPayload(int shop, int offer) implements CustomPacketPayload {
	public static final Type<BuyOfferPayload> TYPE = new Type<>(HomesteadConstants.id("buy_offer"));

	public static final StreamCodec<RegistryFriendlyByteBuf, BuyOfferPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, BuyOfferPayload::shop,
			ByteBufCodecs.VAR_INT, BuyOfferPayload::offer,
			BuyOfferPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
