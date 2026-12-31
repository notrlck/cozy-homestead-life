package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetStallPricePayload(BlockPos pos, int slot, int price) implements CustomPacketPayload {
	public static final Type<SetStallPricePayload> TYPE = new Type<>(HomesteadConstants.id("set_stall_price"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SetStallPricePayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SetStallPricePayload::pos,
			ByteBufCodecs.VAR_INT, SetStallPricePayload::slot,
			ByteBufCodecs.VAR_INT, SetStallPricePayload::price,
			SetStallPricePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
