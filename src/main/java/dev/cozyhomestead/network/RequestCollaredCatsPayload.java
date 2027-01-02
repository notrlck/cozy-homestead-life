package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RequestCollaredCatsPayload() implements CustomPacketPayload {
	public static final RequestCollaredCatsPayload INSTANCE = new RequestCollaredCatsPayload();
	public static final Type<RequestCollaredCatsPayload> TYPE = new Type<>(HomesteadConstants.id("request_collared_cats"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RequestCollaredCatsPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
