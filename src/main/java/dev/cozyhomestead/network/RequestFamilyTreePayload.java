package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RequestFamilyTreePayload(int catEntityId) implements CustomPacketPayload {
	public static final Type<RequestFamilyTreePayload> TYPE = new Type<>(HomesteadConstants.id("request_family_tree"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RequestFamilyTreePayload> STREAM_CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, RequestFamilyTreePayload::catEntityId, RequestFamilyTreePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
