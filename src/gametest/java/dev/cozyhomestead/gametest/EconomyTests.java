package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.HomesteadGuideScreen;
import dev.cozyhomestead.client.MarketStallScreen;
import dev.cozyhomestead.client.NpcShopScreen;
import dev.cozyhomestead.network.SellItemPayload;
import dev.cozyhomestead.network.WithdrawCoinsPayload;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.DemandCategory;
import dev.cozyhomestead.shop.MarketDemand;
import dev.cozyhomestead.shop.MarketStallBlockEntity;
import dev.cozyhomestead.shop.ShopLedgerData;
import dev.cozyhomestead.shop.StallTier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Set;

/** The wallet, the category of the day, the player's market stall and its reputation. */
final class EconomyTests extends TestBase {
	EconomyTests(TestSession session) {
		super(session);
	}

	void partEcon() {
		cmd("gamemode survival");
		cmd("clear @s");
		cmd("effect give @s resistance infinite 4 true");
		cmd("tp @s 0.5 " + y + " -0.5 180 20");
		withdrawals();
		shopScreens();
		featuredCategory();
		stall();
		reputation();
		stallScreens();
	}

	private void withdraw(int amount) {
		send(5, new WithdrawCoinsPayload(amount));
	}

	private boolean coins(int wallet, int inventory) {
		return on(p -> CoinPurse.wallet(p) == wallet && CoinPurse.inventoryCoins(p) == inventory);
	}

	private void withdrawals() {
		cmd("cozyhomestead wallet withdraw 5");
		run(p -> CoinPurse.deposit(p, 75));
		ctx.waitTicks(3);
		withdraw(8);
		check("withdraw 8", coins(67, 8));
		withdraw(64);
		withdraw(1);
		check("withdraw 64 and 1", coins(2, 73));
		withdraw(7);
		withdraw(-5);
		withdraw(1000000);
		check("other amounts refused", coins(2, 73));
		withdraw(64);
		check("never more than the balance", coins(0, 75));
	}

	private void shopScreens() {
		for (int i = 0; i < 3; i++) {
			setblock(-2 + 2 * i, -3, "cozyhomestead:" + SHOP_COUNTERS[i]);
			summonShopVillager(i, (-1.5 + 2 * i) + " " + y + " -4.5", "");
		}
		ctx.waitTicks(5);
		run(p -> CoinPurse.deposit(p, 12));
		cmd("give @s cod 10");
		ctx.waitTicks(260);
		for (int i = 0; i < 3; i++) {
			use(at(-2 + 2 * i, -3));
			ctx.waitForScreen(NpcShopScreen.class);
			shot("shop" + i);
			if (i == 0) {
				ctx.clickScreenButton("screen.cozyhomestead.npc_shop.sell");
				shot("shop_sell");
			}
			if (i < 2) {
				closeScreen();
			}
		}
		ctx.runOnClient(client -> client.gui.screen().children().stream()
				.filter(widget -> widget instanceof Button button && button.getMessage().getString().equals("8"))
				.forEach(widget -> ((Button) widget).onPress(new KeyEvent(257, 0, 0))));
		ctx.waitTicks(5);
		check("vet screen button withdraws 8", on(p -> CoinPurse.wallet(p) == 4));
		closeScreen();
	}

	private DemandCategory featured() {
		return on(p -> MarketDemand.featured(p.level().getServer()));
	}

	private void featuredCategory() {
		check("day 1 features fish", featured() == DemandCategory.FISH);
		cmd("clear @s");
		cmd("give @s cod 10");
		cmd("give @s leather 10");
		ctx.waitTicks(3);
		send(5, new SellItemPayload(0, Items.COD, true));
		check("10 cod: 20 + 25% = 25", on(p -> CoinPurse.count(p) == 25));
		send(5, new SellItemPayload(1, Items.LEATHER, true));
		check("leather at the plain price 30", on(p -> CoinPurse.count(p) == 55));
		Set<DemandCategory> seen = new HashSet<>();
		for (int i = 0; i < 5; i++) {
			cmd("cozyhomestead debug rotate_demand");
			seen.add(featured());
		}
		check("rotate_demand visits all 5", seen.size() == 5 && featured() == DemandCategory.FISH);
		cmd("time set 25000");
		check("next day features another category", featured() == DemandCategory.HUNTED_GOODS);
		cmd("time set 2000");
		cmd("cozyhomestead debug economy_status");
	}

	private MarketStallBlockEntity stall(ServerPlayer player) {
		return (MarketStallBlockEntity) player.level().getBlockEntity(at(0, -4));
	}

	/** Offers only {@code goods} at the stall and returns what the next customer paid, or -1. */
	private int sale(ItemStack goods, int price) {
		run(p -> {
			MarketStallBlockEntity stall = stall(p);
			while (!stall.popLastStockedItem().isEmpty()) {
				// empty the stall
			}
			stall.withdrawFallbackCoins();
			stall.tryStockItem(goods.copy());
			stall.setPrice(0, price);
			stall.setOpen(true);
		});
		return waitForSale();
	}

	private int waitForSale() {
		cmd("kill @e[type=villager]");
		cmd("summon villager 0.5 " + y + " -2.5");
		for (int i = 0; i < 60; i++) {
			ctx.waitTicks(10);
			int coins = on(p -> stall(p).withdrawFallbackCoins());
			if (coins > 0) {
				return coins;
			}
		}
		return -1;
	}

	private void stall() {
		cmd("kill @e[type=villager]");
		cmd("fill -2 " + y + " -6 2 " + y + " -3 air");
		setblock(0, -4, "cozyhomestead:market_stall");
		run(p -> stall(p).setOwnerUuid(p.getUUID()));
		cmd("tick rate 100");
		int plain = sale(new ItemStack(Items.LEATHER), 8);
		check("plain stall sale 8 pays 8-9: " + plain, plain == 8 || plain == 9);
		int featured = sale(new ItemStack(Items.COOKED_COD), 8);
		check("featured stall sale 8 pays 10-11: " + featured, featured == 10 || featured == 11);
		ItemStack tea = new ItemStack(HomesteadItems.LAVENDER_HERBAL_TEA);
		int dry = sale(tea, 6);
		cmd("weather rain");
		ctx.waitTicks(150);
		int wet = sale(tea, 6);
		check("tea in rain " + wet + " vs dry " + dry, dry >= 6 && wet >= 7 && wet > 6);
		run(p -> {
			MarketStallBlockEntity stall = stall(p);
			stall.tryStockItem(new ItemStack(Items.LEATHER));
			stall.tryStockItem(new ItemStack(Items.COD));
			stall.tryStockItem(tea);
			stall.setPrice(0, 6);
			stall.setPrice(1, 4);
		});
		waitForSale();
		check("rainy customer picks tea over earlier slots", on(p -> stall(p).getSlot(2).isEmpty()
				&& !stall(p).getSlot(0).isEmpty() && !stall(p).getSlot(1).isEmpty()));
		cmd("weather clear");
		ctx.waitTicks(150);
		waitForSale();
		check("dry customer picks the featured fish",
				on(p -> stall(p).getSlot(1).isEmpty() && !stall(p).getSlot(0).isEmpty()));
	}

	private void reputation() {
		int sold = on(p -> p.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER).totalItemsSold());
		check("6 sales in ledger: " + sold, sold == 6);
		run(p -> p.setAttached(HomesteadAttachments.SHOP_LEDGER, new ShopLedgerData(0, 0, 39, 200, -1, "")));
		sale(new ItemStack(Items.LEATHER), 6);
		check("40th sale reaches tier 2",
				on(p -> p.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER).tier()) == StallTier.VILLAGE_FAVORITE);
		shot("tier_up");
		check("tier table", StallTier.forSales(0) == StallTier.NEIGHBORHOOD_STALL
				&& StallTier.forSales(149) == StallTier.VILLAGE_FAVORITE
				&& StallTier.forSales(150) == StallTier.HOMESTEAD_EMPORIUM
				&& StallTier.VILLAGE_FAVORITE.salesToNext(57) == 93
				&& StallTier.HOMESTEAD_EMPORIUM.returnDelay(400) == 280);
	}

	private void stallScreens() {
		cmd("tick rate 20");
		cmd("kill @e[type=villager]");
		hold(new ItemStack(HomesteadItems.SHOP_LEDGER));
		run(p -> stall(p).tryStockItem(new ItemStack(HomesteadItems.TOMATO_BASIL_SOUP)));
		use(at(0, -4));
		shotScreen(MarketStallScreen.class, "stall");
		useInAir();
		ctx.waitTicks(5);
		shot("ledger");
		for (int i = 0; i < 10; i++) {
			int tab = i;
			ctx.setScreen(() -> new HomesteadGuideScreen(tab));
			shot("guide" + tab);
		}
		closeScreen();
	}
}
