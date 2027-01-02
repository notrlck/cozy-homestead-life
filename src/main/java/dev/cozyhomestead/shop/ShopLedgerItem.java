package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Pocket Shop Ledger: reports daily & lifetime sales, and converts Homestead Coins <-> Emeralds while sneaking.
 */
public class ShopLedgerItem extends Item {
	public ShopLedgerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			if (player.isShiftKeyDown()) {
				ItemStack offhand = player.getOffhandItem();
				if (offhand.is(Items.EMERALD)) {
					offhand.shrink(1);
					ItemStack coins = new ItemStack(HomesteadItems.HOMESTEAD_COIN, ShopEconomy.COINS_PER_EMERALD);
					if (!player.getInventory().add(coins)) {
						player.drop(coins, false);
					}
					player.playSound(SoundEvents.VILLAGER_TRADE, 0.7f, 1.15f);
					serverPlayer.sendOverlayMessage(Component.translatable(
							"message.cozyhomestead.register.emerald_to_coins",
							ShopEconomy.COINS_PER_EMERALD
					));
					return InteractionResult.SUCCESS;
				}
				if (offhand.is(HomesteadItems.HOMESTEAD_COIN) && offhand.getCount() >= ShopEconomy.COINS_PER_EMERALD) {
					offhand.shrink(ShopEconomy.COINS_PER_EMERALD);
					ItemStack emerald = new ItemStack(Items.EMERALD, 1);
					if (!player.getInventory().add(emerald)) {
						player.drop(emerald, false);
					}
					player.playSound(SoundEvents.VILLAGER_TRADE, 0.7f, 1.25f);
					serverPlayer.sendOverlayMessage(Component.translatable(
							"message.cozyhomestead.register.coins_to_emerald",
							ShopEconomy.COINS_PER_EMERALD
					));
					return InteractionResult.SUCCESS;
				}
			}

			ShopLedgerData ledger = serverPlayer.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
			serverPlayer.sendSystemMessage(Component.translatable(
					"message.cozyhomestead.shop_ledger.report",
					ledger.itemsSoldToday(),
					ledger.coinsEarnedToday(),
					ledger.totalItemsSold(),
					ledger.totalCoinsEarned()
			).withStyle(ChatFormatting.GOLD));
			serverPlayer.sendSystemMessage(reputationLine(ledger).withStyle(ChatFormatting.YELLOW));
			serverPlayer.sendSystemMessage(Component.translatable(
					"screen.cozyhomestead.demand.today",
					Component.translatable(MarketDemand.featured(serverPlayer.level().getServer()).translationKey())
			).withStyle(ChatFormatting.GREEN));
		}
		return InteractionResult.SUCCESS;
	}

	/** For example "Tier 2: Village Favorite (93 sales to the next tier)". */
	public static MutableComponent reputationLine(ShopLedgerData ledger) {
		StallTier tier = ledger.tier();
		int remaining = tier.salesToNext(ledger.totalItemsSold());
		Component name = Component.translatable(tier.translationKey());
		return remaining > 0
				? Component.translatable("screen.cozyhomestead.stall_tier.progress", tier.number(), name, remaining)
				: Component.translatable("screen.cozyhomestead.stall_tier.top", tier.number(), name);
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		tooltipAdder.accept(Component.translatable("tooltip.cozyhomestead.shop_ledger").withStyle(ChatFormatting.GRAY));
	}
}
