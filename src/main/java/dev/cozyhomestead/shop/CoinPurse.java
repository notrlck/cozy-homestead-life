package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Counts, charges, and pays out Homestead Coins stored in the player's persistent Wallet
 * (with seamless fallback to any physical Homestead Coin items carried in inventory).
 */
public final class CoinPurse {
	private CoinPurse() {
	}

	public static int wallet(Player player) {
		return Math.max(0, player.getAttachedOrCreate(HomesteadAttachments.WALLET));
	}

	public static int inventoryCoins(Player player) {
		Inventory inventory = player.getInventory();
		int total = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(HomesteadItems.HOMESTEAD_COIN)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	/** Total spendable coins: persistent Wallet balance plus any physical coins in inventory. */
	public static int count(Player player) {
		return wallet(player) + inventoryCoins(player);
	}

	public static void deposit(Player player, int amount) {
		if (amount <= 0) {
			return;
		}
		int current = wallet(player);
		int updated = (int) Math.min(Integer.MAX_VALUE, (long) current + amount);
		player.setAttached(HomesteadAttachments.WALLET, updated);
	}

	/** Withdraws up to {@code amount} coins from the Wallet as physical Homestead Coin items. */
	public static int withdrawToInventory(Player player, int amount) {
		if (amount <= 0) {
			return 0;
		}
		int current = wallet(player);
		int taken = Math.min(current, amount);
		if (taken <= 0) {
			return 0;
		}
		player.setAttached(HomesteadAttachments.WALLET, current - taken);
		givePhysical(player, HomesteadItems.HOMESTEAD_COIN, taken);
		return taken;
	}

	public static boolean canAfford(Player player, int price) {
		return player.getAbilities().instabuild || count(player) >= price;
	}

	/** Takes the full price or nothing (Wallet first, then physical coins). Creative players pay nothing. */
	public static boolean charge(Player player, int price) {
		if (!canAfford(player, price)) {
			return false;
		}
		if (player.getAbilities().instabuild) {
			return true;
		}
		int remaining = price;
		int inWallet = wallet(player);
		if (inWallet > 0) {
			int fromWallet = Math.min(inWallet, remaining);
			player.setAttached(HomesteadAttachments.WALLET, inWallet - fromWallet);
			remaining -= fromWallet;
		}
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize() && remaining > 0; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(HomesteadItems.HOMESTEAD_COIN)) {
				int taken = Math.min(remaining, stack.getCount());
				inventory.removeItem(i, taken);
				remaining -= taken;
			}
		}
		return true;
	}

	public static void give(Player player, Item item, int amount) {
		if (item == HomesteadItems.HOMESTEAD_COIN) {
			deposit(player, amount);
			return;
		}
		givePhysical(player, item, amount);
	}

	/** Drops coins as items where a block holding them was removed. */
	static void spill(Level level, BlockPos pos, int coins) {
		int maxStack = new ItemStack(HomesteadItems.HOMESTEAD_COIN).getMaxStackSize();
		for (int left = coins; left > 0; left -= maxStack) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
					new ItemStack(HomesteadItems.HOMESTEAD_COIN, Math.min(maxStack, left)));
		}
	}

	private static void givePhysical(Player player, Item item, int amount) {
		int maxStack = new ItemStack(item).getMaxStackSize();
		while (amount > 0) {
			ItemStack batch = new ItemStack(item, Math.min(maxStack, amount));
			amount -= batch.getCount();
			if (!player.getInventory().add(batch)) {
				player.drop(batch, false);
			}
		}
	}
}
