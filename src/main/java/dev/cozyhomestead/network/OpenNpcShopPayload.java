package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** {@code featured} is the {@code DemandCategory} ordinal of the day. */
public record OpenNpcShopPayload(int shop, int featured) implements CustomPacketPayload {
	public static final Type<OpenNpcShopPayload> TYPE = new Type<>(HomesteadConstants.id("open_npc_shop"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenNpcShopPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, OpenNpcShopPayload::shop,
			ByteBufCodecs.VAR_INT, OpenNpcShopPayload::featured,
			OpenNpcShopPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
