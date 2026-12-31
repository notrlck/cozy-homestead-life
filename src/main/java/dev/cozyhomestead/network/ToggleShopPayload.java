package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleShopPayload(BlockPos pos, boolean open) implements CustomPacketPayload {
	public static final Type<ToggleShopPayload> TYPE = new Type<>(HomesteadConstants.id("toggle_shop"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ToggleShopPayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, ToggleShopPayload::pos,
			ByteBufCodecs.BOOL, ToggleShopPayload::open,
			ToggleShopPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
