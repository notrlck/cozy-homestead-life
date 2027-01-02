package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadConfig;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.HomesteadGuideScreen;
import dev.cozyhomestead.client.NoticeBoardScreen;
import dev.cozyhomestead.client.RegisterScreen;
import dev.cozyhomestead.client.VillagerFriendScreen;
import dev.cozyhomestead.cooking.CozyStoveBlock;
import dev.cozyhomestead.cooking.SkilletBlockEntity;
import dev.cozyhomestead.home.CurtainsBlock;
import dev.cozyhomestead.home.HomeColor;
import dev.cozyhomestead.home.PhotoFrameBlockEntity;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import dev.cozyhomestead.network.JoinContestPayload;
import dev.cozyhomestead.network.VillagerFriendActionPayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatTraining;
import dev.cozyhomestead.pet.cat.CatTrick;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.SeasonalWreathBlock;
import dev.cozyhomestead.season.Seasons;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.MarketDemand;
import dev.cozyhomestead.shop.MarketStallBlockEntity;
import dev.cozyhomestead.shop.RegisterBlockEntity;
import dev.cozyhomestead.shop.Sale;
import dev.cozyhomestead.shop.SalesBook;
import dev.cozyhomestead.shop.ShopLedgerData;
import dev.cozyhomestead.shop.StallTier;
import dev.cozyhomestead.village.Friendship;
import dev.cozyhomestead.village.VillageContests;
import dev.cozyhomestead.village.VillageEvent;
import dev.cozyhomestead.village.VillagerFriends;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Settings, seasons, the sales book, friendships, village events, decoration and baking. */
final class VillageLifeTests extends TestBase {
	VillageLifeTests(TestSession session) {
		super(session);
	}

	// Settings, seasons

	void partSeasons() {
		config();
		seasonCycle();
		cropGrowth();
		catThirst();
		wreath();
		cmd("cozyhomestead debug reload_config");
	}

	private void config() {
		HomesteadConfig partial = HomesteadConfig.parse("{\"needs_speed_percent\": 0, \"season_days\": 3}");
		check("config: missing entries use the defaults", partial.equals(new HomesteadConfig(0, 100, true, 3, true)));
		HomesteadConfig wrong = HomesteadConfig.parse("{\"needs_speed_percent\": -5, \"cat_illness_percent\": \"x\"}");
		check("config: wrong values use the defaults", wrong.equals(HomesteadConfig.DEFAULT));
		survival();
		HomesteadConfig.override(partial);
		cmd("cozyhomestead debug set_needs 50");
		cmd("tick rate 200");
		ctx.waitTicks(1200);
		check("needs speed 0: needs stay", on(p -> PlayerNeedsManager.get(p).thirst() == 50));
		cmd("tick rate 20");
		HomesteadConfig.override(new HomesteadConfig(100, 100, true, 0, false));
		ctx.waitTicks(50);
		check("season days 0: no season", on(p -> Seasons.current(p.level().getServer()) == null && Seasons.of(p) == null));
		check("events off: none in a week", on(p -> {
			for (int i = 0; i < 7; i++) {
				if (VillageEvent.on(p.level().getServer(), i) != null) {
					return false;
				}
			}
			return true;
		}));
		shot("hud_no_season");
		HomesteadConfig.override(HomesteadConfig.DEFAULT);
	}

	private void seasonCycle() {
		cmd("time set 2000");
		ctx.waitTicks(50);
		check("the first week is spring, day 1", on(p -> Seasons.current(p.level().getServer()) == Season.SPRING
				&& Seasons.dayOfSeason(p.level().getServer()) == 1));
		cmd("time set " + (7 * 24000 + 2000));
		check("day 8 is summer", on(p -> Seasons.current(p.level().getServer()) == Season.SUMMER));
		cmd("time set " + (28 * 24000 + 2000));
		check("day 29 is spring again", on(p -> Seasons.current(p.level().getServer()) == Season.SPRING));
		cmd("time set 2000");
		for (Season season : Season.values()) {
			cmd("cozyhomestead debug set_season " + season.getSerializedName());
			ctx.waitTicks(60);
			check("season reaches the client: " + season, on(p -> Seasons.current(p.level().getServer()) == season
					&& Seasons.dayOfSeason(p.level().getServer()) == 1)
					&& ctx.computeOnClient(client -> Seasons.of(client.player) == season));
			shot("season_" + season.getSerializedName());
		}
		cmd("cozyhomestead debug set_season summer");
		check("summer customers tip for fish, not for leather", on(p ->
				MarketDemand.seasonalTip(p.level(), new ItemStack(Items.COD)) > 0
						&& MarketDemand.seasonalTip(p.level(), new ItemStack(Items.LEATHER)) == 0));
	}

	/** Random ticks a field many times and counts the grown stages. */
	private int growth(Season season) {
		cmd("cozyhomestead debug set_season " + season.getSerializedName());
		return on(p -> {
			BlockPos pos = at(6, 0);
			p.level().setBlockAndUpdate(pos.below(), Blocks.FARMLAND.defaultBlockState());
			int stages = 0;
			for (int i = 0; i < 6000; i++) {
				p.level().setBlockAndUpdate(pos, HomesteadBlocks.TOMATO_CROP.defaultBlockState());
				p.level().getBlockState(pos).randomTick(p.level(), pos, p.level().getRandom());
				stages += HomesteadBlocks.TOMATO_CROP.getAge(p.level().getBlockState(pos));
			}
			return stages;
		});
	}

	private void cropGrowth() {
		int spring = growth(Season.SPRING);
		int summer = growth(Season.SUMMER);
		int winter = growth(Season.WINTER);
		check("tomatoes: summer " + summer + " > spring " + spring + " > winter " + winter,
				summer > spring * 1.25 && winter < spring * .75 && winter > 0);
		cmd("setblock 6 " + (y + 3) + " 0 oak_planks");
		// The sky light above the field needs a moment to update
		ctx.waitTicks(20);
		int sheltered = growth(Season.WINTER);
		check("a roof shelters crops in winter: " + sheltered, sheltered > winter * 1.3);
	}

	/** Thirst a cat loses in two care intervals. */
	private int thirstLoss(Season season) {
		cmd("cozyhomestead debug set_season " + season.getSerializedName());
		return on(p -> {
			CatCareHelper.setState(cat(p), needs(90, 90, 90, 90, 90));
			for (int i = 1; i <= 2; i++) {
				cat(p).tickCount = i * CatCareHelper.CARE_DECAY_INTERVAL;
				CatCareHelper.tickCatCare(cat(p));
			}
			return 90 - care(p).thirst();
		});
	}

	private void catThirst() {
		run(p -> tameCat(p, 2.5, 0.5, "Biscuit"));
		check("cats get thirstier in summer", thirstLoss(Season.SPRING) == 2 && thirstLoss(Season.SUMMER) == 3);
		cmd("kill @e[type=cat]");
	}

	private void wreath() {
		cmd("fill -3 " + y + " -4 3 " + (y + 3) + " -4 oak_planks");
		cmd("tp @s 0.5 " + y + " -0.8 180 0");
		for (int i = 0; i < 4; i++) {
			cmd("cozyhomestead debug set_season " + Season.values()[i].getSerializedName());
			cmd("setblock " + (-2 + i) + " " + (y + 1) + " -3 cozyhomestead:seasonal_wreath[facing=south]");
			ctx.waitTicks(5);
			int index = i;
			check("wreath follows " + Season.values()[i], on(p -> p.level().getBlockState(at(-2 + index, -3).above())
					.getValue(SeasonalWreathBlock.SEASON) == Season.values()[index]));
			shot("wreath_" + Season.values()[i].getSerializedName());
		}
	}

	// Sales book

	void partSales() {
		survival();
		cmd("clear @s");
		offlineSales();
		registerScreen();
		contentsDrop();
		walledStall();
	}

	/** Customers ignore a stall they cannot walk to instead of waiting at the wall. */
	private void walledStall() {
		cmd("fill 8 " + (y - 1) + " 8 12 " + (y + 3) + " 12 stone hollow");
		cmd("setblock 10 " + y + " 10 cozyhomestead:market_stall");
		run(p -> {
			MarketStallBlockEntity stall = (MarketStallBlockEntity) p.level().getBlockEntity(at(10, 10));
			stall.tryStockItem(new ItemStack(Items.COD));
			stall.setOpen(true);
			Villager customer = net.minecraft.world.entity.EntityTypes.VILLAGER.create(
					p.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
			customer.setPos(0.5, y, 10.5);
			p.level().addFreshEntity(customer);
			// Only the shopping code may move it
			customer.getBrain().removeAllBehaviors();
		});
		ctx.waitTicks(100);
		check("a walled-in stall attracts nobody", on(p -> villager(p).distanceToSqr(0.5, y, 10.5) < 1));
		cmd("setblock 8 " + y + " 10 air");
		cmd("setblock 8 " + (y + 1) + " 10 air");
		check("with a way in, the customer comes", waitUntil(60, 10, p -> villager(p).distanceToSqr(10.5, y, 10.5) < 12));
	}

	private void offlineSales() {
		UUID stranger = UUID.randomUUID();
		run(p -> {
			for (int i = 0; i < 45; i++) {
				SalesBook.record(p.level().getServer(), stranger, new Sale(1, "Cod", "Hazel", 2, 1));
			}
		});
		SalesBook.Away away = on(p -> p.level().getServer().overworld()
				.getAttached(HomesteadAttachments.SALES_WHILE_AWAY).get(stranger));
		check("45 sales of an absent owner are kept, 40 of them listed",
				away.items() == 45 && away.coins() == 135 && away.recent().size() == SalesBook.HISTORY_SIZE);
		check("an absent owner's stall gains reputation",
				on(p -> SalesBook.tier(p.level().getServer(), stranger)) == StallTier.VILLAGE_FAVORITE);

		run(p -> {
			p.setAttached(HomesteadAttachments.SHOP_LEDGER, new ShopLedgerData(0, 0, 39, 200, -1, ""));
			SalesBook.onLeave(p);
		});
		check("leaving keeps the reputation", on(p -> p.level().getServer().overworld()
				.getAttached(HomesteadAttachments.SALES_WHILE_AWAY).get(p.getUUID()).soldBefore() == 39));
		run(p -> {
			p.level().getServer().overworld().setAttached(HomesteadAttachments.SALES_WHILE_AWAY, Map.of(
					p.getUUID(), new SalesBook.Away(39, 2, 11, List.of(new Sale(1, "Cod", "Hazel", 4, 2), new Sale(1, "Leather", "Rowan", 5, 0)))));
			SalesBook.onJoin(p);
			SalesBook.onJoin(p);
		});
		check("joining adds the sales once", on(p -> {
			ShopLedgerData ledger = p.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
			return ledger.totalItemsSold() == 41 && ledger.tier() == StallTier.VILLAGE_FAVORITE
					&& p.getAttachedOrCreate(HomesteadAttachments.SALES_HISTORY).size() == 2
					&& !p.level().getServer().overworld().getAttachedOrElse(HomesteadAttachments.SALES_WHILE_AWAY, Map.of())
					.containsKey(p.getUUID());
		}));
		shot("sales_while_away");
	}

	private void registerScreen() {
		setblock(0, -3, "cozyhomestead:tip_register");
		run(p -> {
			((RegisterBlockEntity) p.level().getBlockEntity(at(0, -3))).deposit(20, 3);
			for (int i = 0; i < 18; i++) {
				SalesBook.record(p.level().getServer(), p.getUUID(),
						new Sale(2 + i / 6, i % 2 == 0 ? "Tomato Basil Soup" : "Lavender Glazed Poultry", "Marigold", 6 + i, i % 3));
			}
		});
		use(at(0, -3));
		ctx.waitForScreen(RegisterScreen.class);
		shot("register");
		check("register pays its coins into the wallet", on(p -> CoinPurse.wallet(p) == 23));
		ctx.clickScreenButton("screen.cozyhomestead.register.older");
		shot("register_older");
		closeScreen();
	}

	private int dropped(Item item) {
		return on(p -> p.level().getEntitiesOfClass(ItemEntity.class, new AABB(at(0, -3)).inflate(3)).stream()
				.map(ItemEntity::getItem).filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum());
	}

	private void breakBlock() {
		ctx.waitTicks(2);
		run(p -> p.level().destroyBlock(at(0, -3), true, p));
		ctx.waitTicks(1);
	}

	/** Nothing may be lost when a filled block is broken. */
	private void contentsDrop() {
		cmd("gamemode spectator");
		cmd("kill @e[type=item]");
		run(p -> ((RegisterBlockEntity) p.level().getBlockEntity(at(0, -3))).deposit(70, 5));
		breakBlock();
		check("broken register drops its 75 coins: " + dropped(HomesteadItems.HOMESTEAD_COIN), dropped(HomesteadItems.HOMESTEAD_COIN) == 75);

		cmd("kill @e[type=item]");
		setblock(0, -3, "cozyhomestead:market_stall");
		run(p -> {
			MarketStallBlockEntity stall = (MarketStallBlockEntity) p.level().getBlockEntity(at(0, -3));
			for (int i = 0; i < 5; i++) {
				stall.tryStockItem(new ItemStack(Items.COD));
			}
			stall.addFallbackCoins(9);
		});
		breakBlock();
		check("broken stall drops goods and coins: " + dropped(Items.COD) + ", " + dropped(HomesteadItems.HOMESTEAD_COIN),
				dropped(Items.COD) == 5 && dropped(HomesteadItems.HOMESTEAD_COIN) == 9);

		for (String block : List.of("cooking_skillet", "cozy_stove")) {
			cmd("kill @e[type=item]");
			setblock(0, -3, "cozyhomestead:" + block);
			run(p -> {
				SkilletBlockEntity pan = (SkilletBlockEntity) p.level().getBlockEntity(at(0, -3));
				pan.tryAddIngredient(new ItemStack(Items.WHEAT));
				pan.tryAddIngredient(new ItemStack(Items.EGG));
			});
			breakBlock();
			check("broken " + block + " drops its ingredients", dropped(Items.WHEAT) == 1 && dropped(Items.EGG) == 1);
		}
		cmd("gamemode survival");
	}

	// Friendships and events

	void partFriends() {
		survival();
		cmd("clear @s");
		cmd("time set 2000");
		cmd("summon villager 0.5 " + y + " -2.5 {NoAI:1b,Rotation:[0f,0f]}");
		cmd("tp @s 0.5 " + y + " 0.5 180 10");
		ctx.waitTicks(5);
		friendScreen();
		gifts();
		request();
		levels();
		noticeBoard();
		fishingContest();
		catShow();
	}

	private Villager villager(ServerPlayer player) {
		return player.level().getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(20)).getFirst();
	}

	private Friendship friendship() {
		return on(p -> VillagerFriends.get(villager(p), p.getUUID()));
	}

	private void setFriendship(int points) {
		run(p -> VillagerFriends.set(villager(p), p.getUUID(), new Friendship(points, 0, 0, 0)));
	}

	private void visit() {
		run(p -> {
			p.setShiftKeyDown(true);
			UseEntityCallback.EVENT.invoker().interact(p, p.level(), InteractionHand.MAIN_HAND, villager(p), null);
			p.setShiftKeyDown(false);
		});
		ctx.waitForScreen(VillagerFriendScreen.class);
	}

	private void act(int action) {
		int id = on(p -> villager(p).getId());
		send(5, new VillagerFriendActionPayload(id, action));
	}

	private void friendScreen() {
		visit();
		check("sneak-using a villager introduces it", on(p -> villager(p).hasCustomName()));
		shot("friend_stranger");
		closeScreen();
		shot("villager_name");
	}

	private void gifts() {
		hold(new ItemStack(Items.DIRT));
		act(VillagerFriends.ACTION_GIFT);
		check("dirt is refused and kept", friendship().points() == 0 && on(p -> p.getMainHandItem().is(Items.DIRT)));
		run(p -> p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(VillagerFriends.favorite(villager(p)), 2)));
		act(VillagerFriends.ACTION_GIFT);
		check("favorite gift: 10 points, one item taken", friendship().points() == 10 && on(p -> p.getMainHandItem().getCount() == 1));
		act(VillagerFriends.ACTION_GIFT);
		check("one gift a day", friendship().points() == 10 && on(p -> p.getMainHandItem().getCount() == 1));
		closeScreen();
		cmd("tp @s 0.5 " + y + " 15");
		cmd("time set 26000");
		act(VillagerFriends.ACTION_GIFT);
		check("no gifts from far away", friendship().points() == 10);
		cmd("tp @s 0.5 " + y + " 0.5 180 10");
		act(VillagerFriends.ACTION_GIFT);
		check("the next day takes another gift", friendship().points() == 20 && friendship().level() == Friendship.Level.ACQUAINTANCE);
		closeScreen();
	}

	private void request() {
		cmd("clear @s");
		int day = on(p -> {
			for (int i = 2; i < 40; i++) {
				if (VillagerFriends.request(villager(p), i) != null) {
					return i;
				}
			}
			return -1;
		});
		cmd("time set " + ((day - 1) * 24000 + 2000));
		check("day number matches", on(p -> PetBonds.today(p.level())) == day);
		VillagerFriends.Request request = on(p -> VillagerFriends.request(villager(p), day));
		act(VillagerFriends.ACTION_REQUEST);
		check("request without the goods pays nothing", on(p -> CoinPurse.wallet(p) == 0) && friendship().points() == 20);
		run(p -> p.getInventory().add(new ItemStack(request.item(), request.count() + 1)));
		visit();
		shot("friend_request");
		ctx.clickScreenButton("screen.cozyhomestead.friend.deliver");
		ctx.waitTicks(5);
		check("request " + request, on(p -> CoinPurse.wallet(p) == request.reward()
				&& p.getInventory().countItem(request.item()) == 1) && friendship().points() == 28);
		shot("friend_request_done");
		act(VillagerFriends.ACTION_REQUEST);
		check("one request a day", on(p -> CoinPurse.wallet(p) == request.reward()));
		closeScreen();
	}

	private void levels() {
		setFriendship(49);
		run(p -> VillagerFriends.onPurchase(villager(p), p.getUUID(), new ItemStack(Items.LEATHER)));
		check("a purchase makes a friend, with advancement", friendship().level() == Friendship.Level.FRIEND
				&& on(p -> adv(p, HomesteadAdvancements.VILLAGE_FIRST_FRIEND)));
		check("friends tip more", Friendship.Level.STRANGER.tip() == 0 && Friendship.Level.FRIEND.tip() == 1
				&& Friendship.Level.BEST_FRIEND.tip() == 2);
		setFriendship(85);
		cmd("clear @s");
		cmd("time set 220000");
		visit();
		int items = on(p -> p.getInventory().getNonEquipmentItems().stream().mapToInt(ItemStack::getCount).sum());
		check("a best friend gives a present: " + items, items > 0);
		shot("friend_best");
		closeScreen();
		visit();
		check("but not on every visit",
				on(p -> p.getInventory().getNonEquipmentItems().stream().mapToInt(ItemStack::getCount).sum()) == items);
		closeScreen();
		boolean saved = on(p -> {
			var output = TagValueOutput.createWithContext(
					ProblemReporter.DISCARDING, p.registryAccess());
			villager(p).saveWithoutId(output);
			String tag = output.buildResult().toString();
			info("villager data " + tag);
			return tag.contains("friendships") && tag.contains(p.getUUID().toString());
		});
		check("friendships are saved with the villager", saved);
	}

	private void noticeBoard() {
		cmd("time set 2000");
		setblock(2, -3, "cozyhomestead:notice_board[facing=south]");
		cmd("tp @s 1.5 " + y + " -0.5 190 20");
		shot("notice_board_block");
		use(at(2, -3));
		shotScreen(NoticeBoardScreen.class, "notice_board");
		for (int i = 0; i < 10; i++) {
			int tab = i;
			ctx.setScreen(() -> new HomesteadGuideScreen(tab));
			shot("guide" + tab);
		}
		closeScreen();
		check("weekly events", on(p -> {
			var server = p.level().getServer();
			return VillageEvent.on(server, 0) == null && VillageEvent.on(server, 2) == VillageEvent.FISHING_CONTEST
					&& VillageEvent.on(server, 4) == VillageEvent.MARKET_DAY && VillageEvent.on(server, 6) == VillageEvent.CAT_SHOW;
		}));
		check("no contest on a quiet day", on(p -> VillageContests.status(p)) == VillageContests.Status.NO_CONTEST);
	}

	private void fishingContest() {
		cmd("clear @s");
		cmd("cozyhomestead debug start_event fishing_contest");
		use(at(2, -3));
		ctx.waitForScreen(NoticeBoardScreen.class);
		shot("notice_contest");
		send(5, new JoinContestPayload(at(2, -3)));
		check("joined the fishing contest", on(p -> VillageContests.status(p)) == VillageContests.Status.JOINED);
		run(p -> p.awardStat(Stats.CUSTOM.get(Stats.FISH_CAUGHT), 20));
		check("catches count from the start", on(VillageContests::fishCaught) == 20);
		closeScreen();
		cmd("time set 12500");
		ctx.waitTicks(25);
		check("20 fish win 30 coins and the advancement", on(p -> CoinPurse.wallet(p) == 30
				&& VillageContests.status(p) == VillageContests.Status.FINISHED
				&& adv(p, HomesteadAdvancements.VILLAGE_CONTEST_WINNER)));
		ctx.waitTicks(25);
		check("the prize is paid once", on(p -> CoinPurse.wallet(p) == 30));
		shot("contest_won");
		check("rivals: places 1 to 4", VillageContests.place(VillageEvent.FISHING_CONTEST, 3, 0) == 4
				&& VillageContests.place(VillageEvent.FISHING_CONTEST, 3, 99) == 1);
	}

	private void catShow() {
		cmd("time set 2000");
		cmd("clear @s");
		cmd("cozyhomestead debug start_event cat_show");
		send(5, new JoinContestPayload(at(2, -3)));
		check("no cat, no entry", on(p -> VillageContests.status(p)) == VillageContests.Status.CAN_JOIN);
		run(p -> tameCat(p, 2.5, 0.5, "Biscuit"));
		int score = on(p -> VillageContests.showScore(cat(p)));
		run(p -> CatCareHelper.setState(cat(p), needs(20, 20, 20, 20, 90)));
		check("a neglected cat scores less than " + score, on(p -> VillageContests.showScore(cat(p))) < score);
		run(p -> CatCareHelper.setState(cat(p), needs(100, 100, 100, 100, 100)));
		run(p -> cat(p).setAttached(HomesteadAttachments.CAT_TRAINING, CatTraining.DEFAULT
				.practiced(CatTrick.SPIN, CatTraining.LEARNED).practiced(CatTrick.HIGH_FIVE, CatTraining.LEARNED)));
		int trained = on(p -> VillageContests.showScore(cat(p)));
		run(p -> cat(p).setAttached(HomesteadAttachments.CAT_TRAINING, CatTraining.DEFAULT));
		check("two tricks are worth 8 points", trained - on(p -> VillageContests.showScore(cat(p))) == 8);
		cmd("tp @s 1.5 " + y + " 9");
		send(5, new JoinContestPayload(at(2, -3)));
		check("no entry from far away", on(p -> VillageContests.status(p)) == VillageContests.Status.CAN_JOIN);
		cmd("tp @s 1.5 " + y + " -0.5 190 20");
		use(at(2, -3));
		ctx.waitForScreen(NoticeBoardScreen.class);
		shot("notice_cat_show");
		send(5, new JoinContestPayload(at(2, -3)), new JoinContestPayload(at(2, -3)));
		int coins = on(CoinPurse::wallet);
		check("the cat show pays one prize: " + coins, List.of(30, 18, 10, 4).contains(coins));
		shot("notice_cat_show_done");
		closeScreen();
		shot("cat_show_result");
	}

	// Decoration and baking

	void partDecor() {
		survival();
		cmd("clear @s");
		cmd("fill -6 " + y + " -6 6 " + (y + 3) + " -6 oak_planks");
		dyes();
		curtains();
		photoFrame();
		clock();
		decorRecipes();
		baking();
	}

	private void dyes() {
		String[] blocks = {"cozy_sofa", "cozy_rug", "cat_bed", "window_curtains"};
		Item[] dyes = {Items.DYE.green(), Items.DYE.pink(), Items.DYE.lightBlue(), Items.DYE.purple()};
		cmd("tp @s 0.5 " + (y + 2) + " -0.5 180 35");
		cmd("gamemode creative");
		ctx.runOnClient(client -> client.player.getAbilities().flying = true);
		for (int row = 0; row < 4; row++) {
			for (int column = 0; column < 4; column++) {
				BlockPos pos = row == 3 ? at(-3 + 2 * column, -5).above(2) : at(-3 + 2 * column, -3 - row);
				cmd("setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " cozyhomestead:" + blocks[row]
						+ (blocks[row].equals("cat_bed") ? "" : "[facing=south]"));
				hold(new ItemStack(dyes[column]));
				use(pos);
				HomeColor wanted = HomeColor.values()[column + 1];
				check(blocks[row] + " dyed " + wanted,
						on(p -> p.level().getBlockState(pos).getValue(HomeColor.PROPERTY)) == wanted);
			}
		}
		hold(ItemStack.EMPTY);
		ctx.waitTicks(10);
		shot("dyed");
		cmd("gamemode survival");
		cmd("kill @e[type=item]");
		run(p -> {
			p.level().destroyBlock(at(-3, -3), true, p);
			p.level().setBlockAndUpdate(at(-3, -4), p.level().getBlockState(at(-3, -4)).setValue(HomeColor.PROPERTY, HomeColor.CLASSIC));
			p.level().destroyBlock(at(-3, -4), true, p);
		});
		List<ItemStack> drops = on(p -> p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(12)).stream()
				.map(ItemEntity::getItem).toList());
		check("a dyed sofa keeps its color as an item", drops.stream().anyMatch(stack -> stack.is(HomesteadBlocks.COZY_SOFA.asItem())
				&& stack.get(DataComponents.BLOCK_STATE).get(HomeColor.PROPERTY) == HomeColor.SAGE));
		check("an undyed rug drops without extra data, so it stacks",
				drops.stream().anyMatch(stack -> ItemStack.isSameItemSameComponents(stack, new ItemStack(HomesteadBlocks.COZY_RUG))));
		cmd("fill -6 " + y + " -5 6 " + (y + 3) + " -2 air");
		cmd("kill @e[type=item]");
	}

	private void curtains() {
		cmd("tp @s 0.5 " + y + " -2 180 0");
		for (int x = -1; x <= 1; x++) {
			cmd("setblock " + x + " " + (y + 1) + " -6 glass");
			cmd("setblock " + x + " " + (y + 1) + " -5 cozyhomestead:window_curtains[facing=south]");
		}
		ctx.waitTicks(5);
		shot("curtains_open");
		use(at(0, -5).above());
		check("curtains in a row close together", on(p -> {
			for (int x = -1; x <= 1; x++) {
				if (p.level().getBlockState(at(x, -5).above()).getValue(CurtainsBlock.OPEN)) {
					return false;
				}
			}
			return true;
		}));
		shot("curtains_closed");
		use(at(1, -5).above());
		check("and open together", on(p -> p.level().getBlockState(at(-1, -5).above()).getValue(CurtainsBlock.OPEN)));
	}

	private PhotoFrameBlockEntity frame(ServerPlayer player, int x) {
		return (PhotoFrameBlockEntity) player.level().getBlockEntity(at(x, -5).above());
	}

	private void photoFrame() {
		cmd("setblock 3 " + (y + 1) + " -5 cozyhomestead:photo_frame[facing=south]");
		cmd("setblock 4 " + (y + 1) + " -5 cozyhomestead:photo_frame[facing=south]");
		use(at(3, -5).above());
		check("no pet, no photo", on(p -> !frame(p, 3).hasPhoto()));
		run(p -> tameCat(p, 2.5, -1.5, "Mochi"));
		cmd("summon cozyhomestead:hamster 4.5 " + y + " -1.5");
		run(p -> {
			var hamster = hamsters(p).getFirst();
			hamster.tame(p);
			hamster.setCustomName(Component.literal("Peanut"));
		});
		use(at(3, -5).above());
		use(at(4, -5).above());
		use(at(4, -5).above());
		check("frames show both pets", on(p -> List.of(frame(p, 3).petName(), frame(p, 4).petName())).containsAll(List.of("Mochi", "Peanut")));
		cmd("tp @s 3.9 " + y + " -3.6 180 0");
		cmd("tp @e[type=cat] 0.5 " + y + " 6");
		cmd("tp @e[type=cozyhomestead:hamster] 0.5 " + y + " 6");
		ctx.waitTicks(10);
		shot("photo_frames");
	}

	private void clock() {
		cmd("setblock 3 " + (y + 2) + " -5 cozyhomestead:wall_clock[facing=south]");
		cmd("tp @s 3.5 " + (y + 1) + " -3.6 180 0");
		for (int time : new int[] {3000, 15500}) {
			cmd("time set " + time);
			ctx.waitTicks(10);
			use(at(3, -5).above(2));
			ctx.waitTicks(3);
			shot("clock_" + time);
		}
		cmd("time set 2000");
	}

	private void decorRecipes() {
		List<String> crafted = List.of("cozy_chair", "dining_table", "cozy_sofa", "cozy_rug", "cozy_lamp", "kitchen_sink", "bathtub",
				"toilet", "cozy_bookshelf", "potted_plant", "window_curtains", "wall_clock", "doormat", "photo_frame", "seasonal_wreath",
				"notice_board");
		List<String> missing = on(p -> crafted.stream().filter(name -> p.level().recipeAccess().byKey(
				ResourceKey.create(Registries.RECIPE,
						HomesteadConstants.id(name))).isEmpty()).toList());
		check("every piece of decor can be crafted, missing: " + missing, missing.isEmpty());
	}

	private SkilletBlockEntity oven(ServerPlayer player) {
		return (SkilletBlockEntity) player.level().getBlockEntity(at(-4, -4));
	}

	private void bake(String dish, Item expected, int count, Item... ingredients) {
		cmd("clear @s");
		for (Item ingredient : ingredients) {
			hold(new ItemStack(ingredient));
			use(at(-4, -4));
		}
		boolean done = waitUntil(40, 10, p -> oven(p).hasFinishedDish());
		check("oven bakes " + dish, done && on(p -> oven(p).getFinishedDish().is(expected) && oven(p).getFinishedDish().getCount() == count));
		hold(ItemStack.EMPTY);
		use(at(-4, -4));
		check(dish + " is served, stove stays lit", on(p -> p.getInventory().countItem(expected) == count
				&& p.level().getBlockState(at(-4, -4)).getValue(CozyStoveBlock.LIT)));
	}

	private void baking() {
		cmd("tick rate 60");
		cmd("tp @s -3.5 " + y + " -2 180 30");
		setblock(-4, -4, "cozyhomestead:cozy_stove[facing=south,lit=true]");
		bake("herb bread", HomesteadItems.HERB_BREAD, 2, Items.WHEAT, Items.WHEAT, HomesteadItems.CULINARY_HERBS);
		bake("lavender cookies", HomesteadItems.LAVENDER_COOKIES, 4, Items.SUGAR, Items.WHEAT, HomesteadItems.DRIED_LAVENDER);
		bake("strawberry pie", HomesteadItems.STRAWBERRY_PIE, 1, Items.EGG, HomesteadItems.STRAWBERRY, Items.WHEAT);
		hold(new ItemStack(Items.DIRT));
		use(at(-4, -4));
		check("dirt does not go into the oven", on(p -> oven(p).getIngredientCount() == 0 && p.getMainHandItem().is(Items.DIRT)));
		setblock(-4, -4, "cozyhomestead:cozy_stove[facing=south,lit=true]");
		cmd("setblock -4 " + (y + 1) + " -4 cozyhomestead:cooking_skillet");
		run(p -> {
			SkilletBlockEntity pan = (SkilletBlockEntity) p.level().getBlockEntity(at(-4, -4).above());
			for (Item ingredient : List.of(Items.WHEAT, Items.EGG, HomesteadItems.STRAWBERRY)) {
				pan.tryAddIngredient(new ItemStack(ingredient));
			}
		});
		check("skillet makes pancakes", waitUntil(40, 10, p -> ((SkilletBlockEntity) p.level()
				.getBlockEntity(at(-4, -4).above())).getFinishedDish().is(HomesteadItems.FLUFFY_PANCAKES)));
		run(p -> {
			for (Item meal : List.of(HomesteadItems.FLUFFY_PANCAKES, HomesteadItems.GARDEN_OMELETTE, HomesteadItems.BERRY_OATMEAL,
					HomesteadItems.HERB_BREAD, HomesteadItems.LAVENDER_COOKIES, HomesteadItems.STRAWBERRY_PIE)) {
				p.getInventory().add(new ItemStack(meal));
			}
		});
		cmd("tick rate 20");
		shot("baking");
	}
}
