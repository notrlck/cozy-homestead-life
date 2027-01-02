package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadComponents;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.NpcShopScreen;
import dev.cozyhomestead.network.BuyOfferPayload;
import dev.cozyhomestead.network.SellItemPayload;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.DemandCategory;
import dev.cozyhomestead.shop.MarketDemand;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.NpcShopService;
import dev.cozyhomestead.shop.SellPrice;
import dev.cozyhomestead.shop.ShopPreference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The NPC shops: buying, selling, adoption and the price table. */
final class ShopTests extends TestBase {
	ShopTests(TestSession session) {
		super(session);
	}

	void partShop() {
		placeShops();
		cmd("cozyhomestead debug rotate_demand"); // hunted goods, so fish sell at the plain price
		buying();
		selling();
		screens();
		adoption();
	}

	private void buying() {
		cmd("give @s cozyhomestead:homestead_coin 15");
		ctx.waitTicks(5);
		send(6, new BuyOfferPayload(0, 0));
		check("buy chair for 12", hasCoinsAndOneChair(3));
		check("furniture advancement", on(p -> adv(p, HomesteadAdvancements.HOME_FIRST_FURNITURE)));
		send(6, new BuyOfferPayload(0, 0));
		check("cannot overspend", hasCoinsAndOneChair(3));
		send(6, new BuyOfferPayload(0, 999), new BuyOfferPayload(77, 0), new SellItemPayload(9999, Items.DIRT, true));
		check("malformed requests ignored", on(p -> CoinPurse.count(p) == 3));
	}

	private boolean hasCoinsAndOneChair(int coins) {
		return on(p -> CoinPurse.count(p) == coins && p.getInventory().countItem(HomesteadBlocks.COZY_CHAIR.asItem()) == 1);
	}

	private void selling() {
		cmd("clear @s");
		cmd("give @s cod 10");
		cmd("give @s dirt 5");
		ctx.waitTicks(5);
		send(6, new SellItemPayload(0, Items.COD, false), new SellItemPayload(1, Items.DIRT, true));
		check("sell 1 cod for 2, dirt refused " + on(CoinPurse::count), on(p -> CoinPurse.count(p) == 2
				&& p.getInventory().countItem(Items.COD) == 9 && p.getInventory().countItem(Items.DIRT) == 5));
		send(6, new SellItemPayload(0, Items.SALMON, true));
		check("slot mismatch refused", on(p -> p.getInventory().countItem(Items.COD) == 9));
		send(6, new SellItemPayload(0, Items.COD, true));
		check("sell stack", on(p -> CoinPurse.count(p) == 20));
	}

	private void screens() {
		cmd("give @s cozyhomestead:homestead_coin 300");
		cmd("give @s wheat 12");
		cmd("give @s cozyhomestead:lavender 5");
		cmd("give @s cozyhomestead:herb_basted_fish 2");
		cmd("give @s leather 3");
		use(at(1, -7));
		ctx.waitForScreen(NpcShopScreen.class);
		shot("store_buy");
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.sell");
		shot("store_sell");
		closeScreen();
		use(at(3, -7));
		ctx.waitForScreen(NpcShopScreen.class);
		shot("adoption");
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.supplies");
		shot("supplies");
		closeScreen();
		use(at(5, -7));
		shotScreen(NpcShopScreen.class, "vet");
		check("interact villager opens shop", on(p -> {
			Villager villager = p.level().getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(30)).get(0);
			return NpcShopService.interact(p, villager).consumesAction();
		}));
		ctx.waitForScreen(NpcShopScreen.class);
		closeScreen();
	}

	private void adoption() {
		send(6, new BuyOfferPayload(1, NpcShopService.petCount() + 1));
		check("pet store sells yarn ball", on(p -> p.getInventory().countItem(HomesteadBlocks.YARN_BALL.asItem()) == 1));
		send(6, new BuyOfferPayload(1, 500));
		int coins = on(CoinPurse::count);
		for (int breed = 11; breed < 16; breed++) {
			send(4, new BuyOfferPayload(1, breed));
			if (breed == 13) {
				cmd("give @s cozyhomestead:homestead_coin 300");
			}
		}
		ctx.waitTicks(6);
		check("adopted 5 custom breeds, tame, charged", on(p -> cats(p).stream()
				.filter(cat -> cat.isOwnedBy(p) && CatBreeds.breedOf(cat).getNamespace().equals("cozyhomestead"))
				.count() == 5 && CoinPurse.count(p) == coins + 300 - 360));
		check("adoption advancement", on(p -> adv(p, HomesteadAdvancements.CAT_FIRST_ADOPTION)));
		check("collection synced to client", ctx.computeOnClient(
				client -> client.player.getAttachedOrCreate(HomesteadAttachments.CAT_BREEDS).size() == 5));
		run(p -> {
			int i = 0;
			for (Cat cat : cats(p)) {
				cat.setOrderedToSit(i % 2 == 1);
				cat.setNoAi(true);
				cat.teleportTo(-1.5 + i, y, -5.4);
				cat.setYRot(20);
				cat.setYBodyRot(20);
				cat.setYHeadRot(20);
				i++;
			}
		});
		cmd("summon cat 3.5 " + y + " -5.4 {NoAI:1b,Age:-24000,variant:\"cozyhomestead:maple_tortie\",Rotation:[20f,0f]}");
		cmd("tp @s 1 " + y + " -2.6 180 25");
		ctx.waitTicks(10);
		shot("cats");
		cmd("kill @e[type=cat]");
		ctx.waitTicks(25);
	}

	void partTrade() {
		priceTable();
		ItemStack pouch = new ItemStack(HomesteadItems.CARRY_POUCH);
		check("empty pouch sellable", SellPrice.of(pouch) != null);
		pouch.set(HomesteadComponents.HAMSTER_STATE,
				on(p -> HomesteadEntities.HAMSTER.create(p.level(), EntitySpawnReason.COMMAND).toState()));
		check("pouch with hamster refused", SellPrice.of(pouch) == null);
		ItemStack box = new ItemStack(Items.SHULKER_BOX);
		box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND))));
		check("filled shulker refused", SellPrice.of(box) == null);

		setblock(0, -3, "cozyhomestead:store_counter");
		setblock(2, -3, "cozyhomestead:adoption_counter");
		summonShopVillager(0, "0.5 " + y + " -4.5", "");
		summonShopVillager(1, "2.5 " + y + " -4.5", "");
		cmd("gamemode survival");
		cmd("clear @s");
		cmd("tp @s 0.5 " + y + " -0.5 180 20");
		cmd("give @s dirt 20");
		cmd("give @s diamond 2");
		cmd("give @s stone_pickaxe");
		cmd("give @s cobblestone 5");
		cmd("give @s cozyhomestead:cat_bed");
		ctx.waitTicks(5);
		use(at(0, -3));
		ctx.waitForScreen(NpcShopScreen.class);
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.sell");
		shot("sell_any");
		closeScreen();
		send(5, new SellItemPayload(0, Items.DIRT, true));
		check("20 dirt sells as 2 bundles, 4 left",
				on(p -> CoinPurse.count(p) == 2 && p.getInventory().countItem(Items.DIRT) == 4));
		send(5, new SellItemPayload(1, Items.DIAMOND, false));
		check("diamond sells for 20", on(p -> CoinPurse.count(p) == 22 && p.getInventory().countItem(Items.DIAMOND) == 1));
		buyEveryStoreOffer();
		use(at(0, -3));
		shotScreen(NpcShopScreen.class, "store_new");
		use(at(2, -3));
		ctx.waitForScreen(NpcShopScreen.class);
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.supplies");
		shot("pet_supplies");
		closeScreen();
	}

	private void priceTable() {
		List<String> profitable = new ArrayList<>();
		List<String> stallAboveCost = new ArrayList<>();
		Set<Item> purchasable = new HashSet<>();
		int offers = 0;
		for (NpcShop shop : NpcShop.values()) {
			for (NpcShop.Offer offer : shop.offers()) {
				offers++;
				Item item = offer.item().asItem();
				ItemStack stack = new ItemStack(item);
				purchasable.add(item);
				SellPrice sell = SellPrice.of(stack);
				if (sell != null) {
					for (DemandCategory category : DemandCategory.values()) {
						boolean bundle = MarketDemand.withBonus(sell.coinsFor(offer.count()), stack, category) >= offer.price();
						boolean single = sell.items() == 1
								&& MarketDemand.withBonus(sell.coins(), stack, category) * offer.count() >= offer.price();
						if (bundle || single) {
							profitable.add("FEATURED " + item);
						}
					}
					if (sell.coins() * offer.count() >= offer.price() * sell.items()) {
						profitable.add(item + " buy " + offer.count() + "/" + offer.price() + " sell " + sell);
					}
				}
				int suggested = ShopPreference.suggestedPrice(stack);
				if (suggested * offer.count() > offer.price()) {
					stallAboveCost.add(item + " buy " + offer.count() + "/" + offer.price() + " stall " + suggested);
				}
			}
		}
		List<String> notPurchasable = new ArrayList<>();
		List<String> notSellable = new ArrayList<>();
		int all = 0;
		int mod = 0;
		for (Item item : BuiltInRegistries.ITEM) {
			if (item == Items.AIR) {
				continue;
			}
			all++;
			var id = BuiltInRegistries.ITEM.getKey(item);
			if (SellPrice.of(new ItemStack(item)) == null) {
				notSellable.add(id.toString());
			}
			if (id.getNamespace().equals("cozyhomestead")) {
				mod++;
				if (!purchasable.contains(item)) {
					notPurchasable.add(id.getPath());
				}
			}
		}
		check("every mod item purchasable except coin: mod=" + mod + " missing=" + notPurchasable,
				notPurchasable.equals(List.of("homestead_coin")));
		check("every item sellable except coin: all=" + all + " missing=" + notSellable,
				notSellable.equals(List.of("cozyhomestead:homestead_coin")));
		check("resale below purchase for " + offers + " offers: " + profitable, profitable.isEmpty());
		info("stall-price-above-cost " + stallAboveCost);
	}

	private void buyEveryStoreOffer() {
		List<NpcShop.Offer> offers = NpcShop.values()[0].offers();
		int bad = 0;
		for (int i = 0; i < offers.size(); i++) {
			NpcShop.Offer offer = offers.get(i);
			cmd("clear @s");
			cmd("give @s cozyhomestead:homestead_coin 60");
			ctx.waitTicks(2);
			send(3, new BuyOfferPayload(0, i));
			if (!on(p -> CoinPurse.count(p) == 60 - offer.price()
					&& p.getInventory().countItem(offer.item().asItem()) == offer.count())) {
				bad++;
				info("bad offer " + offer);
			}
		}
		check("bought each of " + offers.size() + " store offers", bad == 0);
	}
}
