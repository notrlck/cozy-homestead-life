package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record DailySalesSummaryPayload(
		long dayNumber,
		int itemsSold,
		int coinsEarned,
		String bestSeller
) implements CustomPacketPayload {

	public static final Type<DailySalesSummaryPayload> TYPE = new Type<>(HomesteadConstants.id("daily_sales_summary"));

	public static final StreamCodec<RegistryFriendlyByteBuf, DailySalesSummaryPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_LONG, DailySalesSummaryPayload::dayNumber,
			ByteBufCodecs.VAR_INT, DailySalesSummaryPayload::itemsSold,
			ByteBufCodecs.VAR_INT, DailySalesSummaryPayload::coinsEarned,
			ByteBufCodecs.STRING_UTF8, DailySalesSummaryPayload::bestSeller,
			DailySalesSummaryPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
