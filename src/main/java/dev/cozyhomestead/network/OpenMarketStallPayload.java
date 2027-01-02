package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record OpenMarketStallPayload(
		BlockPos pos,
		boolean open,
		List<String> slotNames,
		List<Integer> slotCounts,
		List<Integer> slotPrices,
		int storedCoins,
		int featured
) implements CustomPacketPayload {

	public static final Type<OpenMarketStallPayload> TYPE = new Type<>(HomesteadConstants.id("open_market_stall"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenMarketStallPayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, OpenMarketStallPayload::pos,
			ByteBufCodecs.BOOL, OpenMarketStallPayload::open,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenMarketStallPayload::slotNames,
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), OpenMarketStallPayload::slotCounts,
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), OpenMarketStallPayload::slotPrices,
			ByteBufCodecs.VAR_INT, OpenMarketStallPayload::storedCoins,
			ByteBufCodecs.VAR_INT, OpenMarketStallPayload::featured,
			OpenMarketStallPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
