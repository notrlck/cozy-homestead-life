package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TreatCatsPayload() implements CustomPacketPayload {
	public static final TreatCatsPayload INSTANCE = new TreatCatsPayload();
	public static final Type<TreatCatsPayload> TYPE = new Type<>(HomesteadConstants.id("treat_cats"));
	public static final StreamCodec<RegistryFriendlyByteBuf, TreatCatsPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
