package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.HomesteadGuideScreen;
import dev.cozyhomestead.client.NpcShopScreen;
import dev.cozyhomestead.client.PetJournalScreen;
import dev.cozyhomestead.network.BuyOfferPayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatBowlBlock;
import dev.cozyhomestead.pet.cat.CatBowlBlockEntity;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.dog.DogBreeds;
import dev.cozyhomestead.pet.dog.DogCare;
import dev.cozyhomestead.pet.dog.DogCareState;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.pet.hamster.HamsterVariant;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.NpcShopService;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Dogs: petting, needs, feeding, fetch, walks, beds, and adoption. */
final class DogTests extends TestBase {
	DogTests(TestSession session) {
		super(session);
	}

	void partDogs() {
		survival();
		run(p -> {
			Wolf dog = EntityTypes.WOLF.create(p.level(), EntitySpawnReason.COMMAND);
			dog.setPos(0.5, y, -2.5);
			dog.tame(p);
			dog.setCustomName(Component.literal("Waffle"));
			p.level().addFreshEntity(dog);
		});
		petting();
		feeding();
		brushAndJournal();
		bowls();
		fetch();
		walk();
		bed();
		adoption();
		wildWolf();
	}

	private Wolf dog(ServerPlayer player) {
		return player.level().getEntitiesOfClass(Wolf.class, player.getBoundingBox().inflate(40), Wolf::isTame).getFirst();
	}

	private DogCareState state() {
		return on(p -> DogCare.get(dog(p)));
	}

	private void setState(int hunger, int thirst, int happiness, int cleanliness, int affection) {
		run(p -> DogCare.set(dog(p), new DogCareState(hunger, thirst, happiness, cleanliness, affection)));
	}

	private static InteractionResult touch(ServerPlayer player, Entity pet, boolean sneaking) {
		player.setShiftKeyDown(sneaking);
		InteractionResult result = UseEntityCallback.EVENT.invoker().interact(player, player.level(), InteractionHand.MAIN_HAND, pet, null);
		player.setShiftKeyDown(false);
		return result;
	}

	private void sit(boolean sitting) {
		run(p -> dog(p).setOrderedToSit(sitting));
		ctx.waitTicks(5);
	}

	private void petting() {
		sit(true);
		cmd("tp @s 0.5 " + y + " -0.5 180 30");
		setState(80, 80, 50, 80, 20);
		run(p -> touch(p, dog(p), true));
		check("petting a dog: happiness 55, affection 21", state().equals(new DogCareState(80, 80, 55, 80, 21)));
		run(p -> touch(p, dog(p), true));
		check("petting again at once adds nothing", state().happiness() == 55);
		ctx.waitTicks(8);
		check("the dog tilts its head, still sitting", on(p -> dog(p).isInterested() && dog(p).isOrderedToSit()));
		shot("petting_dog");
		ctx.waitTicks(40);
		check("and stops after two seconds", on(p -> !dog(p).isInterested()));
		check("a click without sneaking still toggles sitting", on(p -> touch(p, dog(p), false)) == InteractionResult.PASS);
		run(p -> tameCat(p, 2.5, -2.5, "Mochi"));
		run(p -> CatCareHelper.setState(cat(p), needs(80, 50, 80, 80, 80)));
		run(p -> touch(p, cat(p), true));
		check("petting a cat", catState().happiness() == 55 && catState().affection() == 51);
		cmd("summon cozyhomestead:hamster -1.5 " + y + " -2.5");
		run(p -> hamsters(p).getFirst().setHappiness(50));
		check("a wild hamster cannot be petted", on(p -> touch(p, hamsters(p).getFirst(), true)) == InteractionResult.PASS);
		run(p -> hamsters(p).getFirst().tame(p));
		run(p -> touch(p, hamsters(p).getFirst(), true));
		check("petting a hamster", on(p -> hamsters(p).getFirst().getHappiness()) == 55);
		shot("petting_all");
		cmd("kill @e[type=cat]");
		cmd("kill @e[type=cozyhomestead:hamster]");
	}

	private CatCareState catState() {
		return on(this::care);
	}

	private void feeding() {
		setState(50, 80, 50, 80, 20);
		hold(new ItemStack(HomesteadItems.DRY_KIBBLE, 2));
		run(p -> touch(p, dog(p), false));
		check("kibble feeds a dog", state().hunger() == 80 && on(p -> p.getMainHandItem().getCount() == 1));
		setState(95, 80, 50, 80, 20);
		hold(new ItemStack(Items.BEEF));
		check("a full dog takes meat the vanilla way", on(p -> touch(p, dog(p), false)) == InteractionResult.PASS);
		DogCareState before = new DogCareState(80, 80, 80, 80, 80);
		run(p -> {
			DogCare.set(dog(p), before);
			dog(p).tickCount = DogCare.DECAY_INTERVAL;
			DogCare.tick(dog(p));
		});
		check("needs fall with time", state().equals(new DogCareState(79, 79, 79, 79, 80)));
		check("the dog's first day is remembered", on(p -> PetBonds.adoptedDay(dog(p))) == 1);
	}

	private void brushAndJournal() {
		setState(80, 80, 50, 50, 20);
		hold(new ItemStack(HomesteadItems.CAT_BRUSH));
		run(p -> touch(p, dog(p), false));
		check("brushing a dog", state().cleanliness() == 70 && state().happiness() == 64);
		hold(new ItemStack(HomesteadItems.PET_JOURNAL));
		run(p -> touch(p, dog(p), false));
		shotScreen(PetJournalScreen.class, "dog_journal");
		cmd("clear @s");
		ctx.setScreen(() -> new HomesteadGuideScreen(2));
		shot("dog_guide");
		closeScreen();
	}

	private void bowls() {
		sit(false);
		cmd("tp @s 0.5 " + y + " 2.5 180 20");
		setblock(3, -2, "cozyhomestead:cat_bowl");
		run(p -> ((CatBowlBlockEntity) p.level().getBlockEntity(at(3, -2))).tryFill(CatBowlBlock.FoodType.DRY_KIBBLE));
		setState(40, 90, 50, 80, 20);
		check("a hungry dog eats from the bowl", waitUntil(60, 10, p -> DogCare.get(dog(p)).hunger() > 60)
				&& on(p -> ((CatBowlBlockEntity) p.level().getBlockEntity(at(3, -2))).getServings() == 1));
		setblock(3, -2, "cozyhomestead:cat_water_fountain");
		setState(90, 40, 50, 80, 20);
		check("a thirsty dog drinks at the fountain", waitUntil(60, 10, p -> DogCare.get(dog(p)).thirst() > 80));
		setblock(3, -2, "air");
	}

	private void fetch() {
		cmd("clear @s");
		cmd("tp @s 0.5 " + y + " 0.5 180 -10");
		cmd("tp @e[type=wolf] 1.5 " + y + " 0.5");
		setState(90, 90, 50, 80, 20);
		hold(new ItemStack(HomesteadItems.FETCH_BALL));
		useInAir();
		check("the ball leaves the hand", on(p -> p.getInventory().countItem(HomesteadItems.FETCH_BALL) == 0));
		boolean carried = false;
		for (int i = 0; i < 100 && !carried; i++) {
			ctx.waitTicks(2);
			carried = on(p -> p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(30)).stream()
					.anyMatch(item -> item.getItem().is(HomesteadItems.FETCH_BALL) && item.isNoGravity()));
		}
		check("the dog picks the ball up", carried);
		ctx.waitTicks(6);
		shot("dog_fetching");
		check("and brings it back", waitUntil(40, 10, p -> p.getInventory().countItem(HomesteadItems.FETCH_BALL) == 1)
				&& state().happiness() >= 60 && on(p -> adv(p, HomesteadAdvancements.DOG_FIRST_FETCH)));
		sit(true);
		useInAir();
		ctx.waitTicks(100);
		check("a sitting dog leaves the ball", on(p -> p.getInventory().countItem(HomesteadItems.FETCH_BALL) == 0));
		sit(false);
		cmd("kill @e[type=item]");
	}

	private void walk() {
		setState(90, 90, 50, 80, 20);
		run(p -> dog(p).setLeashedTo(p, true));
		boolean happier = false;
		for (int i = 0; i < 60 && !happier; i++) {
			int step = i;
			if (step % 4 == 0) {
				cmd("tp @s " + (step / 4 % 2 == 0 ? "5.5 " : "-4.5 ") + y + " 0.5");
			}
			ctx.waitTicks(10);
			happier = state().happiness() > 50;
		}
		check("walks make a dog happy, " + on(p -> "moved " + dog(p).moveDist + " sitting=" + dog(p).isInSittingPose()
				+ " leashed=" + dog(p).isLeashed() + " at " + dog(p).blockPosition()) + " " + state(), happier);
		run(p -> dog(p).removeLeash());
		cmd("tp @s 0.5 " + y + " 0.5");
		cmd("kill @e[type=item]");
	}

	private void bed() {
		setblock(3, -2, "cozyhomestead:cat_bed");
		cmd("tp @s 0.5 " + y + " 1.5 200 25");
		cmd("time set 14000");
		cmd("effect give @s night_vision infinite 0 true");
		check("a dog goes to bed at night", waitUntil(80, 10, p -> dog(p).isInSittingPose()
				&& dog(p).position().distanceTo(Vec3.atBottomCenterOf(at(3, -2))) < 1.0));
		ctx.waitTicks(10);
		shot("dog_in_bed");
		cmd("time set 1000");
		ctx.waitTicks(20);
		check("and gets up in the morning", on(p -> !dog(p).isInSittingPose()));
		setblock(3, -2, "air");
	}

	private void adoption() {
		cmd("kill @e[type=wolf]");
		ctx.waitTicks(25);
		cmd("kill @e[type=item]");
		cmd("tp @s 0.5 " + y + " 0.5 180 10");
		setblock(0, -3, "cozyhomestead:adoption_counter");
		summonShopVillager(1, "0.5 " + y + " -4.5", "");
		ctx.waitTicks(5);
		run(p -> CoinPurse.deposit(p, 35));
		use(at(0, -3));
		ctx.waitForScreen(NpcShopScreen.class);
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.dogs");
		shot("shop_dogs");
		int rusty = CatBreeds.ALL.size() + 5;
		send(5, new BuyOfferPayload(1, rusty), new BuyOfferPayload(1, rusty));
		check("one dog adopted for 30 coins, no money for two", on(p -> CoinPurse.wallet(p) == 5
				&& p.level().getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(10)).size() == 1
				&& dog(p).isOwnedBy(p) && DogBreeds.translationKey(dog(p)).endsWith("rusty")));
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.hamsters");
		shot("shop_hamsters");
		run(p -> CoinPurse.deposit(p, 20));
		int panda = CatBreeds.ALL.size() + DogBreeds.ALL.size() + HamsterVariant.PANDA.ordinal();
		send(5, new BuyOfferPayload(1, panda), new BuyOfferPayload(1, panda));
		check("one hamster adopted for 20 coins in the chosen color, no money for two", on(p -> {
			List<HamsterEntity> hamsters = p.level().getEntitiesOfClass(HamsterEntity.class, p.getBoundingBox().inflate(10));
			return CoinPurse.wallet(p) == 5 && hamsters.size() == 1 && hamsters.getFirst().isOwnedBy(p)
					&& hamsters.getFirst().getVariant() == HamsterVariant.PANDA;
		}));
		ctx.clickScreenButton("screen.cozyhomestead.npc_shop.supplies");
		shot("shop_supplies");
		closeScreen();
		shot("adopted_dog");
		run(p -> CoinPurse.deposit(p, 1));
		int lastOffer = NpcShopService.petCount() + NpcShop.ADOPTION.offers().size() - 1;
		send(5, new BuyOfferPayload(1, lastOffer));
		check("the last supply is the Fetch Ball", on(p -> p.getInventory().countItem(HomesteadItems.FETCH_BALL) == 1));
		check("the Fetch Ball can be crafted", on(p -> p.level().recipeAccess().byKey(ResourceKey.create(
				Registries.RECIPE, HomesteadConstants.id("fetch_ball"))).isPresent()));
	}

	private void wildWolf() {
		cmd("kill @e[type=wolf]");
		ctx.waitTicks(25);
		cmd("summon wolf 0.5 " + y + " 2.5");
		ctx.waitTicks(3);
		List<InteractionResult> results = on(p -> {
			Wolf wolf = p.level().getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(10)).getFirst();
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HomesteadItems.CAT_BRUSH));
			InteractionResult brushed = touch(p, wolf, false);
			p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			return List.of(brushed, touch(p, wolf, true));
		});
		check("wild wolves stay vanilla", results.stream().allMatch(result -> result == InteractionResult.PASS));
	}
}
