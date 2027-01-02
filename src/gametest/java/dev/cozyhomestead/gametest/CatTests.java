package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.PetJournalScreen;
import dev.cozyhomestead.network.TreatCatsPayload;
import dev.cozyhomestead.pet.cat.CatAction;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatHealth;
import dev.cozyhomestead.shop.CoinPurse;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Strays, illness, grooming, toys and the animations of cats that look after themselves. */
final class CatTests extends TestBase {
	CatTests(TestSession session) {
		super(session);
	}

	void partCats() {
		placeShops();
		strays();
		illness();
		careTools();
		needsGoals();
	}

	private void interactWithCat(ServerPlayer player) {
		CatCareHelper.interact(cat(player), player, InteractionHand.MAIN_HAND);
	}

	private void strays() {
		cmd("clear @s");
		cmd("cozyhomestead debug spawn_stray");
		cmd("give @s cod 5");
		ctx.waitTicks(3);
		check("spawn_stray", on(p -> cats(p).size() == 1 && care(p).stray()));
		run(p -> {
			CatHealth.makeSick(cat(p), CatAilment.NONE);
			interactWithCat(p);
			interactWithCat(p);
		});
		check("stray needs more trust", on(p -> !cat(p).isTame()));
		run(this::interactWithCat);
		check("stray rescued on 3rd feeding", on(p -> cat(p).isOwnedBy(p) && !care(p).stray()
				&& p.getInventory().countItem(Items.COD) == 2 && adv(p, HomesteadAdvancements.CAT_FIRST_RESCUE)));
	}

	private void illness() {
		cmd("clear @s");
		cmd("cozyhomestead debug make_cat_sick tummy_ache");
		ctx.waitTicks(3);
		check("make_cat_sick", on(p -> care(p).ailment() == CatAilment.TUMMY_ACHE));
		cmd("give @s cozyhomestead:cat_cold_drops 1");
		run(this::interactWithCat);
		check("wrong medicine kept, still sick",
				on(p -> p.getInventory().countItem(HomesteadItems.CAT_COLD_DROPS) == 1 && care(p).isSick()));
		cmd("clear @s");
		cmd("give @s cozyhomestead:pet_journal");
		run(p -> p.getMainHandItem().interactLivingEntity(p, cat(p), InteractionHand.MAIN_HAND));
		ctx.waitForScreen(PetJournalScreen.class);
		shot("journal_sick");
		ctx.clickScreenButton("screen.cozyhomestead.breeds.title");
		shot("breeds");
		closeScreen();
		cmd("clear @s");
		cmd("give @s cozyhomestead:cat_tummy_tonic 1");
		run(this::interactWithCat);
		check("right medicine cures and is used", on(p -> p.getMainHandItem().isEmpty() && !care(p).isSick()
				&& adv(p, HomesteadAdvancements.CAT_FIRST_CURE)));
		cmd("cozyhomestead debug make_cat_sick");
		cmd("give @s cozyhomestead:homestead_coin 9");
		ctx.waitTicks(3);
		send(5, TreatCatsPayload.INSTANCE);
		check("vet refuses 9 coins", on(p -> CoinPurse.count(p) == 9 && care(p).isSick()));
		cmd("give @s cozyhomestead:homestead_coin 3");
		ctx.waitTicks(3);
		send(5, TreatCatsPayload.INSTANCE);
		check("vet cures for 10", on(p -> CoinPurse.count(p) == 2 && !care(p).isSick()));
	}

	/** Right-clicks the cat with an item through the real client input. */
	private void clickCat(String item) {
		cmd("clear @s");
		cmd("give @s cozyhomestead:" + item);
		ctx.waitTicks(4);
		run(p -> {
			cat(p).setNoAi(true);
			cat(p).teleportTo(0.5, y, -3.9);
		});
		setblock(0, -4, "air");
		cmd("tp @s 0.5 " + y + " -2.2 180 36");
		ctx.waitTicks(8);
		ctx.runOnClient(client -> info("target " + client.hitResult.getType()));
		ctx.getInput().pressMouse(1);
		ctx.waitTicks(6);
	}

	private void careTools() {
		run(p -> {
			cat(p).setOrderedToSit(false);
			CatCareHelper.setState(cat(p), needs(90, 20, 20, 90, 90));
		});
		clickCat("cat_brush");
		check("right-click brush grooms own cat, no sit toggle",
				on(p -> care(p).cleanliness() >= 39 && !cat(p).isOrderedToSit()));
		shot("brushed");
		clickCat("feather_wand");
		check("right-click feather wand plays", on(p -> care(p).happiness() >= 48));
		shot("wand");
		clickCat("cat_harness");
		check("right-click harness leashes own cat", on(p -> cat(p).isLeashed()));
		run(p -> cat(p).removeLeash());
		clickCat("pet_journal");
		ctx.waitForScreen(PetJournalScreen.class);
		check("right-click journal opens", true);
		closeScreen();
		cmd("clear @s");
		run(p -> {
			cat(p).setNoAi(false);
			CatCareHelper.setState(cat(p), needs(90, 20, 90, 90, 90));
		});
		setblock(2, -2, "cozyhomestead:yarn_ball");
		setblock(3, -2, "cozyhomestead:catnip_mouse");
		cmd("tp @s 2.6 " + y + " -.2 180 45");
		ctx.waitTicks(5);
		shot("toys");
		check("cat plays with placed toy by itself", waitUntil(40, 20, p -> care(p).happiness() >= 44));
		setblock(2, -2, "air");
		setblock(3, -2, "air");
	}

	private void needsGoals() {
		cmd("tick rate 100");
		setblock(-3, -1, "cozyhomestead:litter_box");
		cmd("kill @e[type=villager]");
		run(p -> {
			cat(p).setOrderedToSit(false);
			cat(p).teleportTo(0.5, y, -2.5);
			CatCareHelper.setState(cat(p), needs(90, 95, 90, 20, 90));
		});
		check("thirsty cat drinks from fountain", waitUntil(40, 20, p -> care(p).thirst() > 60));
		run(p -> CatCareHelper.setState(cat(p), needs(90, 95, 90, 90, 20)));
		check("cat uses litter box when bladder low", waitUntil(40, 20, p -> care(p).bladder() > 90));
	}

	private CatAction action(ServerPlayer player) {
		return cat(player).getAttachedOrElse(HomesteadAttachments.CAT_ACTION, CatAction.NONE);
	}

	/** Puts a fresh cat next to {@code block} and waits for the action; NONE means lying down. */
	private void expectAction(String block, CatAction want, CatCareState state, String name, int delay) {
		run(p -> cats(p).forEach(Entity::discard));
		ctx.waitTicks(5);
		setblock(0, -4, block);
		cmd("summon cat 1.5 " + y + " -2.5 {variant:\"cozyhomestead:maple_tortie\"}");
		ctx.waitTicks(3);
		if (name.equals("eat")) {
			hold(new ItemStack(HomesteadItems.DRY_KIBBLE, 4));
			use(at(0, -4));
			cmd("clear @s");
		}
		run(p -> {
			cat(p).tame(p);
			cat(p).setOrderedToSit(false);
			CatCareHelper.setState(cat(p), state);
		});
		boolean started = waitUntil(400, 1, p -> want == CatAction.NONE ? cat(p).isLying() : action(p) == want);
		ctx.waitTicks(delay);
		CatAction seen = ctx.computeOnClient(client -> {
			for (Entity entity : client.level.entitiesForRendering()) {
				if (entity instanceof Cat cat) {
					CatAction.Animated animated = (CatAction.Animated) cat;
					return animated.cozyhomestead$actionAmount(1) > .9f ? animated.cozyhomestead$shownAction() : CatAction.NONE;
				}
			}
			return null;
		});
		check("cat " + name + " starts, client shows " + seen, started && seen == want);
		shot("cat_" + name);
	}

	void partCatAnim() {
		cmd("tp @s 2.4 " + y + " -2.2 130 38");
		expectAction("cozyhomestead:cat_scratching_post", CatAction.SCRATCH, needs(90, 20, 95, 90, 90), "scratch", 12);
		expectAction("cozyhomestead:litter_box", CatAction.DIG, needs(90, 95, 95, 90, 10), "dig", 12);
		ctx.waitTicks(35);
		shot("cat_poop");
		check("poop pose", on(p -> action(p) == CatAction.POOP));
		boolean done = waitUntil(20, 10, p -> care(p).bladder() > 90);
		ctx.waitTicks(10);
		check("litter done, pose cleared", done && on(p -> action(p) == CatAction.NONE));
		expectAction("cozyhomestead:cat_bowl", CatAction.EAT, needs(10, 95, 95, 90, 90), "eat", 12);
		expectAction("cozyhomestead:cat_water_fountain", CatAction.DRINK, needs(90, 95, 95, 10, 90), "drink", 12);
		expectAction("cozyhomestead:yarn_ball", CatAction.PLAY, needs(90, 20, 95, 90, 90), "play", 10);
		expectAction("cozyhomestead:cat_bed", CatAction.NONE, needs(90, 20, 95, 90, 90), "bed", 40);
	}
}
