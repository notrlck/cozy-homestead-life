package dev.cozyhomestead.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Per-player persisted shopkeeping ledger used for tracking daily revenue
 * and emitting the Daily Sales Summary at dusk.
 */
public record ShopLedgerData(
		int itemsSoldToday,
		int coinsEarnedToday,
		int totalItemsSold,
		int totalCoinsEarned,
		long lastSummaryDay,
		String lastBestSeller
) {
	public static final ShopLedgerData DEFAULT = new ShopLedgerData(0, 0, 0, 0, -1L, "");

	public static final Codec<ShopLedgerData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("items_sold_today", 0).forGetter(ShopLedgerData::itemsSoldToday),
			Codec.INT.optionalFieldOf("coins_earned_today", 0).forGetter(ShopLedgerData::coinsEarnedToday),
			Codec.INT.optionalFieldOf("total_items_sold", 0).forGetter(ShopLedgerData::totalItemsSold),
			Codec.INT.optionalFieldOf("total_coins_earned", 0).forGetter(ShopLedgerData::totalCoinsEarned),
			Codec.LONG.optionalFieldOf("last_summary_day", -1L).forGetter(ShopLedgerData::lastSummaryDay),
			Codec.STRING.optionalFieldOf("last_best_seller", "").forGetter(ShopLedgerData::lastBestSeller)
	).apply(instance, ShopLedgerData::new));

	public static final StreamCodec<ByteBuf, ShopLedgerData> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ShopLedgerData::itemsSoldToday,
			ByteBufCodecs.VAR_INT, ShopLedgerData::coinsEarnedToday,
			ByteBufCodecs.VAR_INT, ShopLedgerData::totalItemsSold,
			ByteBufCodecs.VAR_INT, ShopLedgerData::totalCoinsEarned,
			ByteBufCodecs.VAR_LONG, ShopLedgerData::lastSummaryDay,
			ByteBufCodecs.STRING_UTF8, ShopLedgerData::lastBestSeller,
			ShopLedgerData::new
	);

	public StallTier tier() {
		return StallTier.forSales(totalItemsSold);
	}

	public ShopLedgerData recordSale(int quantity, int coins, String itemName) {
		return new ShopLedgerData(
				itemsSoldToday + quantity,
				coinsEarnedToday + coins,
				totalItemsSold + quantity,
				totalCoinsEarned + coins,
				lastSummaryDay,
				itemName == null || itemName.isEmpty() ? lastBestSeller : itemName
		);
	}

	public ShopLedgerData completeDaySummary(long dayNumber) {
		return new ShopLedgerData(0, 0, totalItemsSold, totalCoinsEarned, dayNumber, "");
	}
}
