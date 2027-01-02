package dev.cozyhomestead.shop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Credits stall sales to their owner. Sales made while the owner is offline wait in the Overworld's data and are added
 * to the owner's ledger at the next login.
 */
public final class SalesBook {
	public static final int HISTORY_SIZE = 40;

	private SalesBook() {
	}

	/** Sales made while their owner was away. {@code soldBefore} keeps the stall's reputation meanwhile. */
	public record Away(int soldBefore, int items, int coins, List<Sale> recent) {
		public static final Codec<Away> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("sold_before").forGetter(Away::soldBefore),
				Codec.INT.fieldOf("items").forGetter(Away::items),
				Codec.INT.fieldOf("coins").forGetter(Away::coins),
				Sale.CODEC.listOf().fieldOf("recent").forGetter(Away::recent)
		).apply(instance, Away::new));

		private Away with(Sale sale) {
			return new Away(soldBefore, items + 1, coins + sale.coins(), newestFirst(List.of(sale), recent));
		}
	}

	public static StallTier tier(MinecraftServer server, @Nullable UUID ownerId) {
		if (ownerId == null) {
			return StallTier.NEIGHBORHOOD_STALL;
		}
		ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
		if (owner != null) {
			return owner.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER).tier();
		}
		Away away = allAway(server).get(ownerId);
		return away == null ? StallTier.NEIGHBORHOOD_STALL : StallTier.forSales(away.soldBefore() + away.items());
	}

	public static void record(MinecraftServer server, @Nullable UUID ownerId, Sale sale) {
		if (ownerId == null) {
			return;
		}
		ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
		if (owner == null) {
			Away away = allAway(server).getOrDefault(ownerId, new Away(0, 0, 0, List.of()));
			setAway(server, ownerId, away.with(sale));
			return;
		}
		StallTier before = owner.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER).tier();
		enter(owner, 1, sale.coins(), List.of(sale));
		StallTier after = owner.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER).tier();
		if (after != before) {
			owner.sendSystemMessage(Component.translatable(
					"message.cozyhomestead.stall_tier.reached", Component.translatable(after.translationKey())));
		}
	}

	private static void enter(ServerPlayer owner, int items, int coins, List<Sale> sales) {
		owner.setAttached(HomesteadAttachments.SHOP_LEDGER, owner.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER)
				.recordSale(items, coins, sales.getFirst().item()));
		owner.setAttached(HomesteadAttachments.SALES_HISTORY,
				newestFirst(sales, owner.getAttachedOrCreate(HomesteadAttachments.SALES_HISTORY)));
		HomesteadAdvancements.grant(owner, HomesteadAdvancements.SHOP_FIRST_SALE);
	}

	public static void onJoin(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		Away away = allAway(server).get(player.getUUID());
		if (away == null) {
			return;
		}
		setAway(server, player.getUUID(), null);
		if (away.items() > 0) {
			enter(player, away.items(), away.coins(), away.recent());
			player.sendSystemMessage(Component.translatable("message.cozyhomestead.sales_while_away", away.items(), away.coins())
					.withStyle(ChatFormatting.GOLD));
		}
	}

	public static void onLeave(ServerPlayer player) {
		int sold = player.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER).totalItemsSold();
		if (sold > 0) {
			setAway(player.level().getServer(), player.getUUID(), new Away(sold, 0, 0, List.of()));
		}
	}

	private static Map<UUID, Away> allAway(MinecraftServer server) {
		return server.overworld().getAttachedOrElse(HomesteadAttachments.SALES_WHILE_AWAY, Map.of());
	}

	private static void setAway(MinecraftServer server, UUID ownerId, @Nullable Away away) {
		ServerLevel overworld = server.overworld();
		Map<UUID, Away> updated = new HashMap<>(allAway(server));
		if (away == null) {
			updated.remove(ownerId);
		} else {
			updated.put(ownerId, away);
		}
		overworld.setAttached(HomesteadAttachments.SALES_WHILE_AWAY, Map.copyOf(updated));
	}

	private static List<Sale> newestFirst(List<Sale> added, List<Sale> older) {
		List<Sale> merged = new ArrayList<>(added);
		merged.addAll(older);
		return List.copyOf(merged.subList(0, Math.min(HISTORY_SIZE, merged.size())));
	}
}
