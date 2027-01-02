package dev.cozyhomestead.gametest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.CollaredCatsScreen;
import dev.cozyhomestead.client.FamilyTreeScreen;
import dev.cozyhomestead.client.PetJournalScreen;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatAction;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatCollars;
import dev.cozyhomestead.pet.cat.CatFamily;
import dev.cozyhomestead.pet.cat.CatGenetics;
import dev.cozyhomestead.pet.cat.CatHealth;
import dev.cozyhomestead.pet.cat.CatTraining;
import dev.cozyhomestead.pet.cat.CatTrick;
import dev.cozyhomestead.pet.cat.CollaredCat;
import dev.cozyhomestead.pet.cat.KittenStage;
import dev.cozyhomestead.pet.hamster.HamsterCageBlock;
import dev.cozyhomestead.pet.hamster.HamsterCageBlockEntity;
import dev.cozyhomestead.pet.hamster.HamsterState;
import dev.cozyhomestead.pet.hamster.HamsterTunnelBlock;
import dev.cozyhomestead.pet.hamster.HamsterTunnels;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.SellPrice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.PipeBlock;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Kittens and their family, tricks, collars, and hamster tunnels. */
final class PetFamilyTests extends TestBase {
	private static final Identifier RED = Identifier.withDefaultNamespace("red");
	private static final Identifier WHITE = Identifier.withDefaultNamespace("white");
	private static final Identifier CINNAMON = HomesteadConstants.id("cinnamon_roll");

	PetFamilyTests(TestSession session) {
		super(session);
	}

	/** Clicks a cat the way the game does: the mod's handler first, then vanilla. */
	private InteractionResult click(ServerPlayer player, Cat cat, ItemStack stack, boolean sneaking) {
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.setShiftKeyDown(sneaking);
		InteractionResult result = CatCareHelper.interact(cat, player, InteractionHand.MAIN_HAND);
		if (result == InteractionResult.PASS) {
			result = cat.mobInteract(player, InteractionHand.MAIN_HAND);
		}
		player.setShiftKeyDown(false);
		return result;
	}

	private void clearCats() {
		run(p -> cats(p).forEach(Entity::discard));
		ctx.waitTicks(3);
	}

	private static <T> boolean survivesSaving(Codec<T> codec, T value) {
		return codec.parse(JsonOps.INSTANCE, codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow()).getOrThrow().equals(value);
	}

	// Kittens

	void partKittens() {
		survival();
		genetics();
		cmd("tp @s 0.5 " + y + " 0.5 180 30");
		run(p -> {
			CatBreeds.apply(tameCat(p, -0.5, -2.5, "Ginger"), RED);
			CatBreeds.apply(tameCat(p, 1.5, -2.5, "Snow"), WHITE);
		});
		refusals();
		birth();
		growth();
		familyScreen();
		kittenFollowsMother();
	}

	private void genetics() {
		RandomSource random = RandomSource.create(42);
		List<Identifier> litter = IntStream.range(0, 4000).mapToObj(i -> CatGenetics.kittenBreed(WHITE, RED, random)).toList();
		long mixed = litter.stream().filter(CINNAMON::equals).count();
		check("red x white: about 1 in 5 cinnamon rolls, else a parent's coat: " + mixed + "/4000",
				mixed > 650 && mixed < 950 && Set.copyOf(litter).equals(Set.of(RED, WHITE, CINNAMON)));
		Identifier jellie = Identifier.withDefaultNamespace("jellie");
		check("unrelated pair only passes on its own coats", IntStream.range(0, 500)
				.mapToObj(i -> CatGenetics.kittenBreed(jellie, WHITE, random)).collect(Collectors.toSet()).equals(Set.of(jellie, WHITE)));
		Set<Identifier> reachable = CatBreeds.ALL.stream()
				.flatMap(a -> CatBreeds.ALL.stream().map(b -> Optional.ofNullable(CatGenetics.mixOf(a.id(), b.id()))))
				.flatMap(Optional::stream).collect(Collectors.toSet());
		check("all 5 cozy breeds can be bred: " + reachable, reachable.size() == 5
				&& CatBreeds.ALL.stream().map(CatBreeds.Breed::id).collect(Collectors.toSet()).containsAll(reachable));
	}

	private void refusals() {
		run(p -> CatHealth.makeSick(named(p, "Ginger"), CatAilment.COLD));
		check("sick cat refuses to breed, fish kept", on(p -> refuses(p, "Ginger")));
		run(p -> CatCareHelper.setState(named(p, "Ginger"), needs(30, 95, 95, 95, 95)));
		check("hungry cat refuses to breed", on(p -> refuses(p, "Ginger")));
		run(p -> CatCareHelper.setState(named(p, "Ginger"), needs(95, 20, 95, 95, 95)));
		check("unhappy cat refuses to breed", on(p -> refuses(p, "Ginger")));
		check("hurt cat is still healed with fish", on(p -> {
			Cat cat = named(p, "Ginger");
			cat.setHealth(3.0f);
			click(p, cat, new ItemStack(Items.COD, 2), false);
			return cat.getHealth() > 3.0f && p.getMainHandItem().getCount() == 1;
		}));
		check("cat that fell ill while in love does not mate", on(p -> {
			Cat ginger = named(p, "Ginger");
			Cat snow = named(p, "Snow");
			ginger.setInLoveTime(600);
			snow.setInLoveTime(600);
			CatCareHelper.setState(ginger, needs(95, 95, 95, 95, 95));
			boolean healthy = ginger.canMate(snow) && snow.canMate(ginger);
			CatCareHelper.setState(ginger, needs(95, 95, 95, 95, 95).withAilment(CatAilment.COLD));
			boolean sick = ginger.canMate(snow) || snow.canMate(ginger);
			ginger.resetLove();
			snow.resetLove();
			return healthy && !sick;
		}));
	}

	private boolean refuses(ServerPlayer player, String name) {
		Cat cat = named(player, name);
		boolean sitting = cat.isOrderedToSit();
		cat.setHealth(cat.getMaxHealth());
		click(player, cat, new ItemStack(Items.COD, 2), false);
		return !cat.isInLove() && player.getMainHandItem().getCount() == 2 && cat.isOrderedToSit() == sitting;
	}

	private void birth() {
		run(p -> {
			for (Cat cat : cats(p)) {
				CatCareHelper.setState(cat, needs(95, 95, 95, 95, 95));
				cat.setHealth(cat.getMaxHealth());
				click(p, cat, new ItemStack(Items.COD), false);
			}
		});
		check("healthy parents fall in love", on(p -> cats(p).stream().allMatch(Cat::isInLove)));
		check("kitten is born", waitUntil(60, 10, p -> cats(p).size() == 3));
		check("kitten belongs to the owner, with a day and good care", on(p -> {
			Cat kitten = kitten(p);
			CatCareState state = CatCareHelper.getState(kitten);
			return kitten.isOwnedBy(p) && kitten.isBaby() && PetBonds.adoptedDay(kitten) == PetBonds.today(p.level())
					&& state.hunger() >= 85 && state.happiness() >= 85 && state.affection() >= 40;
		}));
		check("coat comes from the parents and is collected", on(p -> {
			Identifier breed = CatBreeds.breedOf(kitten(p));
			return Set.of(RED, WHITE, CINNAMON).contains(breed) && p.getAttachedOrCreate(HomesteadAttachments.CAT_BREEDS).contains(breed);
		}));
		check("parents are remembered, kitten is generation 2", on(p -> {
			CatFamily family = CatFamily.of(kitten(p));
			Set<String> names = Set.of(family.mother().orElseThrow().cat().name(), family.father().orElseThrow().cat().name());
			Set<Identifier> breeds = Set.of(family.mother().get().cat().breed(), family.father().get().cat().breed());
			return family.generation() == 2 && names.equals(Set.of("Ginger", "Snow")) && breeds.equals(Set.of(RED, WHITE));
		}));
		check("both parents know their kitten", on(p -> List.of("Ginger", "Snow").stream().allMatch(name ->
				CatFamily.of(named(p, name)).children().stream().anyMatch(kin -> kin.id().equals(kitten(p).getUUID())))));
		check("family survives saving, empty data loads", on(p -> survivesSaving(CatFamily.CODEC, CatFamily.of(kitten(p)))
				&& CatFamily.CODEC.parse(JsonOps.INSTANCE, new com.google.gson.JsonObject()).getOrThrow().equals(CatFamily.DEFAULT)));
	}

	private Cat kitten(ServerPlayer player) {
		return cats(player).stream().filter(Cat::isBaby).findFirst().orElseThrow();
	}

	private void growth() {
		check("growth stages follow the age", on(p -> {
			Cat kitten = kitten(p);
			int[] ages = {-24000, -18000, -16000, -8000, -6000, -1};
			String stages = IntStream.of(ages).mapToObj(age -> {
				kitten.setAge(age);
				return KittenStage.of(kitten) + "/" + KittenStage.growthPercent(kitten);
			}).collect(Collectors.joining(" "));
			info(stages);
			return stages.equals("NEWBORN/0 NEWBORN/25 PLAYFUL_KITTEN/34 PLAYFUL_KITTEN/67 YOUNG_CAT/75 YOUNG_CAT/99")
					&& KittenStage.of(named(p, "Snow")) == KittenStage.ADULT;
		}));
		int cared = agedIn200Ticks(needs(95, 95, 95, 95, 95));
		int neglected = agedIn200Ticks(needs(20, 20, 20, 95, 95));
		check("cared-for kitten grows faster: " + cared + " against " + neglected, cared >= neglected + 80 && neglected >= 195);
	}

	private int agedIn200Ticks(CatCareState state) {
		run(p -> {
			CatCareHelper.setState(kitten(p), state);
			kitten(p).setAge(-20000);
		});
		ctx.waitTicks(200);
		return on(p -> kitten(p).getAge()) + 20000;
	}

	private void familyScreen() {
		run(p -> {
			Cat kitten = kitten(p);
			kitten.setCustomName(Component.literal("Biscuit"));
			CatCareHelper.setState(kitten, needs(90, 90, 90, 90, 90));
			kitten.setAge(-11000);
			// A second litter and grandparents, as if born earlier
			CatFamily.Kin gran = new CatFamily.Kin(UUID.randomUUID(), "Grandma Marmalade", RED);
			CatFamily.Kin grandpa = new CatFamily.Kin(UUID.randomUUID(), "", Identifier.withDefaultNamespace("persian"));
			CatFamily family = CatFamily.of(kitten);
			kitten.setAttached(HomesteadAttachments.CAT_FAMILY, new CatFamily(3,
					family.mother().map(parent -> new CatFamily.Parent(parent.cat(), Optional.of(gran), Optional.of(grandpa))),
					family.father(), List.of()));
			Cat mother = (Cat) p.level().getEntity(family.mother().orElseThrow().cat().id());
			for (String name : List.of("Mochi", "Pumpkin", "")) {
				mother.setAttached(HomesteadAttachments.CAT_FAMILY,
						CatFamily.of(mother).withChild(new CatFamily.Kin(UUID.randomUUID(), name, CINNAMON)));
			}
			click(p, kitten, new ItemStack(HomesteadItems.PET_JOURNAL), false);
		});
		ctx.waitForScreen(PetJournalScreen.class);
		shot("journal_kitten");
		ctx.clickScreenButton("screen.cozyhomestead.family.title");
		shotScreen(FamilyTreeScreen.class, "family_tree");
		run(p -> {
			Cat parent = cats(p).stream().filter(cat -> !CatFamily.of(cat).children().isEmpty()).findFirst().orElseThrow();
			click(p, parent, new ItemStack(HomesteadItems.PET_JOURNAL), false);
		});
		ctx.waitForScreen(PetJournalScreen.class);
		ctx.clickScreenButton("screen.cozyhomestead.family.title");
		shotScreen(FamilyTreeScreen.class, "family_tree_parent");
		cmd("clear @s");
	}

	private void kittenFollowsMother() {
		run(p -> {
			for (Cat cat : cats(p)) {
				if (!cat.isBaby()) {
					cat.teleportTo(7.5, y, 0.5);
					cat.setOrderedToSit(true);
				}
			}
			kitten(p).teleportTo(-3.5, y, 0.5);
		});
		check("kitten walks to its mother", waitUntil(40, 10, p -> kitten(p).getX() > 4.0));
	}

	// Tricks

	void partTricks() {
		survival();
		cmd("tp @s 0.5 " + y + " 0.5 180 35");
		run(p -> CatBreeds.apply(tameCat(p, 0.5, -1.6, "Trixie"), HomesteadConstants.id("maple_tortie")));
		check("no treat: hint only", on(p -> {
			ask(p);
			return CatTraining.of(cat(p)).equals(CatTraining.DEFAULT) && !cat(p).hasAttached(HomesteadAttachments.REQUESTED_TRICK);
		}));
		check("fish without sneaking still breeds", on(p -> {
			click(p, cat(p), new ItemStack(Items.COD), false);
			boolean inLove = cat(p).isInLove();
			cat(p).resetLove();
			return inLove && CatTraining.of(cat(p)).focus() == 0;
		}));
		check("sneak + treat: 3 rounds, sneak + cod: 1 more, items used", on(p -> {
			click(p, cat(p), new ItemStack(HomesteadItems.ARTISAN_PET_TREATS), true);
			boolean treatUsed = p.getMainHandItem().isEmpty();
			click(p, cat(p), new ItemStack(Items.COD), true);
			return treatUsed && p.getMainHandItem().isEmpty() && CatTraining.of(cat(p)).focus() == 4 && !cat(p).isInLove();
		}));
		check("four rounds teach the first trick", on(p -> {
			for (int i = 0; i < 4; i++) {
				ask(p);
			}
			CatTraining training = CatTraining.of(cat(p));
			return training.learned().equals(List.of(CatTrick.SIT_PRETTY)) && training.focus() == 0
					&& training.current() == CatTrick.SPIN;
		}));
		check("wand has a cooldown after a trick", on(p -> p.getCooldowns().isOnCooldown(new ItemStack(HomesteadItems.FEATHER_WAND))));
		run(p -> {
			click(p, cat(p), new ItemStack(HomesteadItems.ARTISAN_PET_TREATS), true);
			ask(p);
			click(p, cat(p), new ItemStack(HomesteadItems.PET_JOURNAL), false);
		});
		shotScreen(PetJournalScreen.class, "journal_tricks");
		check("training survives saving", on(p -> survivesSaving(CatTraining.CODEC, CatTraining.of(cat(p)))));
		run(p -> {
			CatTraining training = CatTraining.DEFAULT;
			for (CatTrick trick : CatTrick.values()) {
				training = training.practiced(trick, CatTraining.LEARNED);
			}
			cat(p).setAttached(HomesteadAttachments.CAT_TRAINING, training);
			CatCareHelper.setState(cat(p), new CatCareState(90, 50, 90, 50, 0, 0, 90, 90, CatAilment.NONE, false));
			cat(p).setOrderedToSit(true);
		});
		ctx.waitTicks(80);
		for (CatTrick trick : CatTrick.values()) {
			performs(trick);
		}
		check("tricks raise happiness and bond", on(p -> care(p).happiness() >= 78 && care(p).affection() == 58));
		check("trained cat with cod is bred as usual, even sneaking", on(p -> {
			cat(p).setAge(0);
			click(p, cat(p), new ItemStack(Items.COD), true);
			return cat(p).isInLove();
		}));
		check("sick cat does no tricks", on(p -> {
			cat(p).removeAttached(HomesteadAttachments.REQUESTED_TRICK);
			CatHealth.makeSick(cat(p), CatAilment.COLD);
			ask(p);
			return !cat(p).hasAttached(HomesteadAttachments.REQUESTED_TRICK);
		}));
		check("newborn is too little, older kitten learns", on(p -> {
			CatCareHelper.setState(cat(p), needs(90, 90, 90, 90, 90));
			cat(p).setAttached(HomesteadAttachments.CAT_TRAINING, CatTraining.DEFAULT);
			cat(p).setAge(-20000);
			click(p, cat(p), new ItemStack(HomesteadItems.ARTISAN_PET_TREATS), true);
			boolean refused = CatTraining.of(cat(p)).focus() == 0;
			cat(p).setAge(-3000);
			click(p, cat(p), new ItemStack(HomesteadItems.ARTISAN_PET_TREATS), true);
			return refused && CatTraining.of(cat(p)).focus() == 3;
		}));
		poseGallery();
	}

	/** Every trick from the side and from the front, seen from cat height. */
	private void poseGallery() {
		clearCats();
		cmd("clear @s");
		cmd("attribute @s minecraft:scale base set 0.4");
		cmd("tp @s 0.5 " + y + " 1.3 180 8");
		ctx.waitTicks(120);
		for (CatTrick trick : CatTrick.values()) {
			run(p -> {
				for (int i = 0; i < 2; i++) {
					Cat cat = tameCat(p, i == 0 ? -0.3 : 1.3, -0.7, "Model");
					cat.setCustomName(null);
					cat.setNoAi(true);
					float yaw = i == 0 ? -90.0f : 0.0f;
					cat.snapTo(cat.getX(), cat.getY(), cat.getZ(), yaw, 0.0f);
					cat.setYBodyRot(yaw);
					cat.setYHeadRot(yaw);
				}
			});
			ctx.waitTicks(5);
			run(p -> cats(p).forEach(cat -> cat.setAttached(HomesteadAttachments.CAT_ACTION, trick.action())));
			for (int i = 0; i < 4; i++) {
				ctx.waitTicks(trick.duration() / 5);
				ctx.takeScreenshot("pose_" + trick.getSerializedName() + "_" + i);
			}
			clearCats();
		}
	}

	/** Sneak + Feather Wand, without waiting for the item cooldown. */
	private void ask(ServerPlayer player) {
		ItemStack wand = new ItemStack(HomesteadItems.FEATHER_WAND);
		player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(wand));
		click(player, cat(player), wand, true);
	}

	private void performs(CatTrick trick) {
		run(this::ask);
		boolean started = waitUntil(20, 1, p -> action(p) == trick.action());
		ctx.waitTicks(trick.duration() * 2 / 5);
		CatAction seen = ctx.computeOnClient(client -> {
			for (Entity entity : client.level.entitiesForRendering()) {
				if (entity instanceof Cat cat) {
					return ((CatAction.Animated) cat).cozyhomestead$shownAction();
				}
			}
			return null;
		});
		ctx.takeScreenshot("trick_" + trick.getSerializedName());
		ctx.waitTicks(3);
		ctx.takeScreenshot("trick_" + trick.getSerializedName() + "_b");
		boolean done = waitUntil(20, 5, p -> action(p) == CatAction.NONE);
		ctx.waitTicks(10);
		check("cat performs " + trick + ", client shows " + seen + ", sits again",
				started && seen == trick.action() && done && on(p -> cat(p).isInSittingPose()));
	}

	private CatAction action(ServerPlayer player) {
		return cat(player).getAttachedOrElse(HomesteadAttachments.CAT_ACTION, CatAction.NONE);
	}

	// Collars

	void partCollars() {
		survival();
		cmd("tp @s 0.5 " + y + " 0.5 180 25");
		run(p -> {
			tameCat(p, -1.5, -2.5, "Plain").setOrderedToSit(true);
			tameCat(p, 1.5, -2.5, "Milo").setOrderedToSit(true);
			cats(p).forEach(cat -> cat.setCustomNameVisible(false));
		});
		useInAir();
		check("unnamed collar keeps the cat's name and shows it", on(p -> {
			Cat cat = named(p, "Milo");
			click(p, cat, new ItemStack(HomesteadItems.CAT_COLLAR), false);
			return CatCollars.isWorn(cat) && cat.isCustomNameVisible() && cat.getName().getString().equals("Milo") && p.getMainHandItem().isEmpty();
		}));
		check("engraved collar names the cat", on(p -> {
			Cat cat = named(p, "Plain");
			click(p, cat, engravedCollar(), false);
			return CatCollars.isWorn(cat) && cat.isCustomNameVisible() && cat.getName().getString().equals("Sir Fluff");
		}));
		check("second collar is refused and kept", on(p -> {
			click(p, named(p, "Milo"), new ItemStack(HomesteadItems.CAT_COLLAR), false);
			return p.getMainHandItem().is(HomesteadItems.CAT_COLLAR);
		}));
		check("dye still colors the collar", on(p -> {
			click(p, named(p, "Milo"), new ItemStack(Items.DYE.pick(DyeColor.LIGHT_BLUE)), false);
			return named(p, "Milo").getCollarColor() == DyeColor.LIGHT_BLUE;
		}));
		check("a stranger's cat is refused", on(p -> {
			Cat cat = named(p, "Milo");
			var owner = cat.getOwnerReference();
			cat.removeAttached(HomesteadAttachments.CAT_COLLAR);
			cat.setOwnerReference(net.minecraft.world.entity.EntityReference.of(UUID.randomUUID()));
			click(p, cat, new ItemStack(HomesteadItems.CAT_COLLAR), false);
			boolean refused = !CatCollars.isWorn(cat) && !p.getMainHandItem().isEmpty();
			cat.setOwnerReference(owner);
			click(p, cat, new ItemStack(HomesteadItems.CAT_COLLAR), false);
			return refused && CatCollars.isWorn(cat);
		}));
		ctx.waitTicks(5);
		cmd("clear @s");
		shot("collared_cats");
		check("list knows both cats and where they are", on(p -> tracked(p).size() == 2 && tracked(p).stream()
				.allMatch(entry -> entry.pos().pos().closerThan(p.blockPosition(), 8))));
		check("collar and list survive saving", on(p -> {
			var ops = p.registryAccess().createSerializationContext(JsonOps.INSTANCE);
			ItemStack collar = named(p, "Sir Fluff").getAttached(HomesteadAttachments.CAT_COLLAR);
			ItemStack loaded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, collar).getOrThrow()).getOrThrow();
			return ItemStack.matches(collar, loaded) && survivesSaving(CollaredCat.CODEC.listOf(), tracked(p));
		}));
		lastSeen();
		shears();
		tooManyCats();
	}

	private static ItemStack engravedCollar() {
		ItemStack collar = new ItemStack(HomesteadItems.CAT_COLLAR);
		collar.set(DataComponents.CUSTOM_NAME, Component.literal("Sir Fluff"));
		return collar;
	}

	private static List<CollaredCat> tracked(ServerPlayer player) {
		return player.getAttachedOrElse(HomesteadAttachments.COLLARED_CATS, List.of());
	}

	private void lastSeen() {
		UUID milo = on(p -> named(p, "Milo").getUUID());
		cmd("tp @s 800.5 " + y + " 0.5 180 25");
		boolean unloaded = waitUntil(60, 10, p -> p.level().getEntity(milo) == null);
		check("unloaded cat stays on the list where it was", unloaded && on(p -> tracked(p).size() == 2
				&& tracked(p).stream().allMatch(entry -> Math.abs(entry.pos().pos().getX()) < 8)));
		hold(new ItemStack(HomesteadItems.PET_JOURNAL));
		useInAir();
		shotScreen(CollaredCatsScreen.class, "find_cats_unloaded");
		cmd("tp @s 0.5 " + y + " 0.5 180 25");
		check("cats load again with their collars", waitUntil(60, 10, p -> cats(p).size() == 2 && cats(p).stream().allMatch(CatCollars::isWorn)));
		run(p -> click(p, named(p, "Milo"), new ItemStack(HomesteadItems.PET_JOURNAL), false));
		ctx.waitForScreen(PetJournalScreen.class);
		ctx.clickScreenButton("screen.cozyhomestead.find_cats.title");
		shotScreen(CollaredCatsScreen.class, "find_cats");
		cmd("clear @s");
	}

	private void shears() {
		check("shears without sneaking leave the collar on", on(p -> {
			click(p, named(p, "Sir Fluff"), new ItemStack(Items.SHEARS), false);
			return CatCollars.isWorn(named(p, "Sir Fluff"));
		}));
		check("sneak + shears gives the engraved collar back, cat keeps its name", on(p -> {
			Cat cat = named(p, "Sir Fluff");
			click(p, cat, new ItemStack(Items.SHEARS), true);
			boolean returned = p.getInventory().getNonEquipmentItems().stream().anyMatch(stack -> ItemStack.matches(stack, engravedCollar()));
			return returned && !CatCollars.isWorn(cat) && !cat.isCustomNameVisible() && tracked(p).size() == 1;
		}));
		check("a cat that dies while its owner is offline leaves the list at the next login", on(p -> {
			UUID stranger = UUID.randomUUID();
			Cat ghost = tameCat(p, 0.5, -3.5, "Ghost");
			click(p, ghost, new ItemStack(HomesteadItems.CAT_COLLAR), false);
			ghost.setOwnerReference(net.minecraft.world.entity.EntityReference.of(stranger));
			ghost.kill(p.level());
			var overworld = p.level().getServer().overworld();
			var lost = overworld.getAttached(HomesteadAttachments.CATS_LOST_WHILE_AWAY);
			boolean noted = lost.get(stranger).equals(List.of(ghost.getUUID())) && tracked(p).size() == 2;
			overworld.setAttached(HomesteadAttachments.CATS_LOST_WHILE_AWAY, java.util.Map.of(p.getUUID(), lost.get(stranger)));
			CatCollars.onJoin(p);
			return noted && tracked(p).size() == 1 && tracked(p).getFirst().cat().name().equals("Milo")
					&& overworld.getAttached(HomesteadAttachments.CATS_LOST_WHILE_AWAY).isEmpty();
		}));
		cmd("kill @e[type=item]");
		run(p -> named(p, "Milo").kill(p.level()));
		ctx.waitTicks(3);
		check("a cat that dies drops its collar and leaves the list", on(p -> tracked(p).isEmpty()
				&& !p.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(10),
						item -> item.getItem().is(HomesteadItems.CAT_COLLAR)).isEmpty()));
	}

	private void tooManyCats() {
		check("list is capped, the longest missing cat makes room", on(p -> {
			List<CollaredCat> full = IntStream.range(0, CatCollars.MAX_TRACKED).mapToObj(i -> new CollaredCat(
					new CatFamily.Kin(UUID.randomUUID(), "Old " + i, RED), net.minecraft.core.GlobalPos.of(p.level().dimension(), BlockPos.ZERO),
					1, i - 100000L)).toList();
			p.setAttached(HomesteadAttachments.COLLARED_CATS, full);
			click(p, named(p, "Sir Fluff"), new ItemStack(HomesteadItems.CAT_COLLAR), false);
			List<String> names = tracked(p).stream().map(entry -> entry.cat().name()).toList();
			return names.size() == CatCollars.MAX_TRACKED && names.contains("Sir Fluff") && !names.contains("Old 0") && names.contains("Old 1");
		}));
		hold(new ItemStack(HomesteadItems.PET_JOURNAL));
		run(p -> p.setShiftKeyDown(true));
		useInAir();
		run(p -> p.setShiftKeyDown(false));
		shotScreen(CollaredCatsScreen.class, "find_cats_pages");
	}

	// Hamster tunnels

	void partTunnels() {
		shopOffers();
		cmd("tp @s 0.5 " + (y + 1) + " 1.5 180 35");
		setblock(-3, -3, "cozyhomestead:hamster_cage");
		setblock(3, -3, "cozyhomestead:hamster_cage");
		for (int x = -2; x <= 2; x++) {
			setblock(x, -3, "cozyhomestead:hamster_tunnel");
		}
		check("tunnels join tunnels and cages", on(p -> IntStream.rangeClosed(-2, 2).allMatch(x ->
				connected(p, at(x, -3), PipeBlock.EAST) && connected(p, at(x, -3), PipeBlock.WEST) && !connected(p, at(x, -3), PipeBlock.UP))));
		run(p -> cage(p, -3, -3).setOccupant(new HamsterState("Pip", HamsterState.DEFAULT.variant(), 60, 50, 20, "", 3)));
		ctx.waitTicks(10);
		shot("tunnel");
		visits();
		blockedVisits();
		breaking();
		comfortAndNight();
		lengthAndShape();
		clearHamsters();
		naturalVisit();
	}

	private void shopOffers() {
		for (ItemLike item : List.of(HomesteadItems.CAT_COLLAR, HomesteadBlocks.HAMSTER_TUNNEL)) {
			NpcShop.Offer offer = NpcShop.ADOPTION.offers().stream().filter(o -> o.item().asItem() == item.asItem()).findFirst().orElseThrow();
			int resale = SellPrice.of(new ItemStack(item)).coinsFor(offer.count());
			check(item.asItem() + " costs " + offer.price() + ", sells for " + resale, resale < offer.price());
		}
	}

	private static boolean connected(ServerPlayer player, BlockPos pos, net.minecraft.world.level.block.state.properties.BooleanProperty side) {
		var state = player.level().getBlockState(pos);
		return state.getBlock() instanceof HamsterTunnelBlock && state.getValue(side);
	}

	private HamsterCageBlockEntity cage(ServerPlayer player, int x, int z) {
		return (HamsterCageBlockEntity) player.level().getBlockEntity(at(x, z));
	}

	/** Every hamster there is, in cages or walking around. */
	private int count(ServerPlayer player) {
		int caged = 0;
		for (BlockPos pos : BlockPos.betweenClosed(-10, y - 1, -20, 60, y + 6, 10)) {
			if (player.level().getBlockEntity(pos) instanceof HamsterCageBlockEntity cage && cage.isOccupied()) {
				caged++;
			}
		}
		return caged + hamsters(player).size();
	}

	private void clearHamsters() {
		run(p -> hamsters(p).forEach(Entity::discard));
		cmd("fill -10 " + y + " -10 55 " + (y + 4) + " -1 air");
		run(p -> hamsters(p).forEach(Entity::discard));
		ctx.waitTicks(3);
	}

	private void visits() {
		check("hamster moves over whole, a bit happier, exactly one", on(p -> {
			BlockPos target = HamsterTunnels.tryVisit(p.level(), cage(p, -3, -3));
			HamsterState pip = cage(p, 3, -3).getOccupant();
			return at(3, -3).equals(target) && !cage(p, -3, -3).isOccupied() && pip.customName().equals("Pip") && pip.happiness() == 58
					&& pip.hunger() == 60 && pip.adoptedDay() == 3 && count(p) == 1
					&& p.level().getBlockState(at(3, -3)).getValue(HamsterCageBlock.OCCUPIED)
					&& !p.level().getBlockState(at(-3, -3)).getValue(HamsterCageBlock.OCCUPIED);
		}));
		check("route leads from cage to cage, block by block", on(p -> {
			List<BlockPos> route = cage(p, 3, -3).getArrivalRoute();
			return route.size() == 7 && route.getFirst().equals(at(-3, -3)) && route.getLast().equals(at(3, -3))
					&& IntStream.range(1, 7).allMatch(i -> route.get(i).distManhattan(route.get(i - 1)) == 1);
		}));
		ctx.waitTicks(9);
		shot("tunnel_walking");
		ctx.waitTicks(25);
		check("walk ends", on(p -> cage(p, 3, -3).getArrivalRoute().isEmpty()));
		shot("tunnel_visited");
		check("100 visits back and forth, still exactly one", on(p -> {
			for (int i = 0; i < 100; i++) {
				HamsterTunnels.tryVisit(p.level(), cage(p, i % 2 == 0 ? 3 : -3, -3));
			}
			return count(p) == 1 && cage(p, 3, -3).isOccupied();
		}));
	}

	private void blockedVisits() {
		check("full cage is not entered", on(p -> {
			cage(p, -3, -3).setOccupant(HamsterState.DEFAULT);
			boolean stayed = HamsterTunnels.tryVisit(p.level(), cage(p, 3, -3)) == null && HamsterTunnels.tryVisit(p.level(), cage(p, -3, -3)) == null;
			boolean both = count(p) == 2 && cage(p, 3, -3).getOccupant().customName().equals("Pip");
			cage(p, -3, -3).removeOccupant();
			return stayed && both;
		}));
		check("cage filled by a player in the same tick is not entered", on(p -> {
			p.setItemInHand(InteractionHand.MAIN_HAND, pouch());
			p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND,
					new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at(-3, -3)), net.minecraft.core.Direction.UP, at(-3, -3), false));
			boolean stayed = HamsterTunnels.tryVisit(p.level(), cage(p, 3, -3)) == null;
			boolean both = count(p) == 2 && cage(p, -3, -3).getOccupant().customName().equals("Guest");
			cage(p, -3, -3).removeOccupant();
			return stayed && both;
		}));
		cmd("clear @s");
		setblock(0, -3, "air");
		check("broken tunnel: neighbors close, hamster stays", on(p -> !connected(p, at(1, -3), PipeBlock.WEST) && connected(p, at(1, -3), PipeBlock.EAST)
				&& HamsterTunnels.tryVisit(p.level(), cage(p, 3, -3)) == null && count(p) == 1));
	}

	private static ItemStack pouch() {
		ItemStack pouch = new ItemStack(HomesteadItems.CARRY_POUCH);
		pouch.set(dev.cozyhomestead.HomesteadComponents.HAMSTER_STATE, new HamsterState("Guest", HamsterState.DEFAULT.variant(), 50, 50, 50, "", 1));
		return pouch;
	}

	private void breaking() {
		setblock(0, -3, "cozyhomestead:hamster_tunnel");
		check("cage broken right after a visit frees exactly one hamster", on(p -> {
			BlockPos target = HamsterTunnels.tryVisit(p.level(), cage(p, 3, -3));
			p.level().destroyBlock(target, false);
			return target.equals(at(-3, -3)) && count(p) == 1 && hamsters(p).size() == 1 && !cage(p, 3, -3).isOccupied();
		}));
		ctx.waitTicks(3);
		clearHamsters();
	}

	private void comfortAndNight() {
		setblock(0, -3, "cozyhomestead:hamster_cage");
		setblock(1, -3, "cozyhomestead:hamster_tunnel");
		setblock(2, -3, "cozyhomestead:hamster_cage");
		setblock(1, -4, "cozyhomestead:hamster_tunnel");
		setblock(1, -5, "cozyhomestead:hamster_cage");
		run(p -> {
			cage(p, 1, -5).refillFood();
			cage(p, 1, -5).refillWater();
			cage(p, 1, -5).refillBedding();
			cage(p, 0, -3).setOccupant(HamsterState.DEFAULT);
		});
		check("the stocked cage wins over the nearer empty one", on(p -> at(1, -5).equals(HamsterTunnels.tryVisit(p.level(), cage(p, 0, -3)))));
		cmd("time set night");
		check("nobody goes visiting at night", on(p -> HamsterTunnels.tryVisit(p.level(), cage(p, 1, -5)) == null && count(p) == 1));
		run(p -> cage(p, 0, -3).admitForTheNight(new HamsterState("Sleeper", HamsterState.DEFAULT.variant(), 80, 80, 20, "", 1)));
		ctx.waitTicks(45);
		check("night guest stays in until morning", on(p -> cage(p, 0, -3).isOccupied() && hamsters(p).isEmpty()));
		cmd("time set day");
		check("night guest does not wander off through the tunnel", on(p -> HamsterTunnels.tryVisit(p.level(), cage(p, 0, -3)) == null));
		check("night guest goes home in the morning, resident stays", waitUntil(10, 10, p -> !cage(p, 0, -3).isOccupied()
				&& hamsters(p).size() == 1 && hamsters(p).getFirst().getName().getString().equals("Sleeper")) && on(p -> count(p) == 2));
		clearHamsters();
	}

	private void lengthAndShape() {
		setblock(-3, -3, "cozyhomestead:hamster_cage");
		cmd("fill -2 " + y + " -3 46 " + y + " -3 cozyhomestead:hamster_tunnel");
		setblock(46, -3, "cozyhomestead:hamster_cage");
		run(p -> cage(p, -3, -3).setOccupant(HamsterState.DEFAULT));
		check("48 tunnels are fine", on(p -> at(46, -3).equals(HamsterTunnels.tryVisit(p.level(), cage(p, -3, -3)))));
		setblock(46, -3, "cozyhomestead:hamster_tunnel");
		setblock(47, -3, "cozyhomestead:hamster_cage");
		run(p -> {
			hamsters(p).forEach(Entity::discard);
			cage(p, -3, -3).setOccupant(HamsterState.DEFAULT);
		});
		check("49 tunnels are too far", on(p -> HamsterTunnels.tryVisit(p.level(), cage(p, -3, -3)) == null));
		clearHamsters();
		// Up and over, next to a cage that also touches the first one
		setblock(-1, -3, "cozyhomestead:hamster_cage");
		cmd("setblock -1 " + (y + 1) + " -3 cozyhomestead:hamster_tunnel");
		cmd("setblock 0 " + (y + 1) + " -3 cozyhomestead:hamster_tunnel");
		setblock(0, -3, "cozyhomestead:hamster_cage");
		run(p -> cage(p, -1, -3).setOccupant(HamsterState.DEFAULT));
		ctx.waitTicks(3);
		check("tunnels work upwards too", on(p -> connected(p, at(0, -3).above(), PipeBlock.DOWN)
				&& at(0, -3).equals(HamsterTunnels.tryVisit(p.level(), cage(p, -1, -3)))));
		check("only tunnels on a cage get the longer arm", on(p -> p.level().getBlockState(at(0, -3).above()).getValue(HamsterTunnelBlock.ON_CAGE)));
		cmd("tp @s 0.5 " + y + " 1.5 180 0");
		shot("tunnel_up");
		run(p -> HamsterTunnels.tryVisit(p.level(), cage(p, 0, -3)));
		ctx.waitTicks(2);
		shot("tunnel_climbing");
		ctx.waitTicks(20);
		cmd("setblock 0 " + (y + 1) + " -3 air");
		cmd("setblock -1 " + (y + 1) + " -3 air");
	}

	private void naturalVisit() {
		cmd("tick rate 100");
		setblock(-1, -3, "cozyhomestead:hamster_cage");
		setblock(0, -3, "cozyhomestead:hamster_tunnel");
		setblock(1, -3, "cozyhomestead:hamster_cage");
		run(p -> {
			cage(p, -1, -3).refillFood();
			cage(p, -1, -3).setOccupant(HamsterState.DEFAULT);
		});
		check("hamster goes visiting by itself", waitUntil(300, 20, p -> cage(p, 1, -3).isOccupied()));
		check("still exactly one", on(p -> count(p) == 1));
	}
}
