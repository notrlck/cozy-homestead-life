package dev.cozyhomestead.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.client.PetJournalScreen;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatBeds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatGifts;
import dev.cozyhomestead.pet.cat.CatHealth;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.pet.hamster.HamsterState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;

/** Days together, gifts, assigned beds and shelter from rain. */
final class PetBondTests extends TestBase {
	PetBondTests(TestSession session) {
		super(session);
	}

	private void twoSittingCats() {
		run(p -> {
			tameCat(p, 2.5, 12.5, "Aaa").setOrderedToSit(true);
			tameCat(p, 3.5, 12.5, "Bbb").setOrderedToSit(true);
		});
		ctx.waitTicks(5);
	}

	void partPets() {
		survival();
		cmd("tp @s 0.5 " + y + " 10.5 0 20");
		daysTogether();
		gifts();
	}

	private void daysTogether() {
		cmd("time set 50000");
		ctx.waitTicks(5);
		twoSittingCats();
		check("adopted day recorded: 3", on(p -> PetBonds.adoptedDay(named(p, "Aaa")) == 3));
		cmd("time set 122000");
		ctx.waitTicks(3);
		check("3 days together, synced", on(p -> PetBonds.daysTogether(named(p, "Aaa")) == 3)
				&& ctx.computeOnClient(client -> {
					for (Entity entity : client.level.entitiesForRendering()) {
						if (entity instanceof Cat cat && PetBonds.daysTogether(cat) == 3) {
							return true;
						}
					}
					return false;
				}));
		cmd("time set 120000");
		hold(new ItemStack(HomesteadItems.PET_JOURNAL));
		run(p -> p.getMainHandItem().interactLivingEntity(p, named(p, "Aaa"), InteractionHand.MAIN_HAND));
		shotScreen(PetJournalScreen.class, "journal_cat");
		hold(ItemStack.EMPTY);
		run(p -> {
			named(p, "Aaa").setNoAi(true);
			named(p, "Aaa").teleportTo(0.5, y, 12.6);
		});
		cmd("tp @s 0.5 " + y + " 10.9 0 36");
		ctx.waitTicks(5);
		ctx.getInput().holdKey(options -> options.keyShift);
		ctx.waitTicks(8);
		shot("hud_cat");
		ctx.getInput().releaseKey(options -> options.keyShift);
		ctx.waitTicks(3);
		run(p -> {
			HamsterEntity hamster = HomesteadEntities.HAMSTER.create(p.level(), EntitySpawnReason.COMMAND);
			hamster.setPos(5.5, y, 12.5);
			hamster.tame(p);
			p.level().addFreshEntity(hamster);
		});
		ctx.waitTicks(3);
		check("hamster day survives pouch snapshot", on(p -> {
			HamsterEntity hamster = hamsters(p).get(0);
			HamsterState state = hamster.toState();
			HamsterState loaded = HamsterState.CODEC.parse(JsonOps.INSTANCE,
					HamsterState.CODEC.encodeStart(JsonOps.INSTANCE, state).getOrThrow()).getOrThrow();
			hamster.discard();
			HamsterEntity released = HamsterEntity.release(p.level(), loaded.withStats(50, 50, 50), p.position());
			return state.adoptedDay() == 6 && PetBonds.adoptedDay(released) == 6;
		}));
		check("old hamster data loads", HamsterState.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"hunger\":50}"))
				.getOrThrow().adoptedDay() == -1);
	}

	private List<ItemEntity> drops(ServerPlayer player) {
		return player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(20));
	}

	private void gifts() {
		Set<String> kinds = new TreeSet<>();
		run(p -> {
			for (int i = 0; i < 60; i++) {
				CatGifts.bringGift(named(p, "Aaa"), p.level(), p);
			}
			drops(p).forEach(drop -> {
				kinds.add(drop.getItem().getItem().toString().replaceAll(".*:", ""));
				drop.discard();
			});
		});
		check("gift kinds " + kinds, kinds.size() >= 7);
		run(p -> named(p, "Aaa").removeAttached(HomesteadAttachments.LAST_GIFT_DAY));
		cmd("clear @s");
		cmd("gamerule random_tick_speed 0");
		cmd("tick rate 1000");
		List<CatCareState> states = List.of(
				new CatCareState(95, 60, 95, 90, 0, 0, 95, 95, CatAilment.NONE, false),
				new CatCareState(95, 95, 95, 90, 0, 0, 95, 95, CatAilment.COLD, false),
				new CatCareState(95, 95, 95, 90, 0, 0, 95, 95, CatAilment.NONE, false));
		int[] gifts = on(p -> {
			Cat cat = named(p, "Aaa");
			cat.teleportTo(0.5, y, 12.6);
			int[] counts = new int[states.size()];
			for (int i = 0; i < counts.length; i++) {
				for (int roll = 0; roll < 400; roll++) {
					int before = drops(p).size();
					invokePrivate(CatGifts.class, "tryBringGift", cat, p.level(), states.get(i));
					counts[i] += drops(p).size() - before;
				}
			}
			return counts;
		});
		check("gifts in 400 rolls: unhappy " + gifts[0] + ", sick " + gifts[1] + ", happy " + gifts[2] + " (one a day)",
				gifts[0] == 0 && gifts[1] == 0 && gifts[2] == 1);
		ctx.waitTicks(40);
		int picked = on(p -> p.getInventory().getNonEquipmentItems().stream().mapToInt(ItemStack::getCount).sum());
		check("gift reaches the owner", picked > 0);
		cmd("tick rate 20");
	}

	/** Calls a private static roll that normally happens about once a minute. */
	private static Object invokePrivate(Class<?> owner, String name, Cat cat, ServerLevel level, CatCareState state) {
		try {
			Method method = owner.getDeclaredMethod(name, Cat.class, ServerLevel.class, CatCareState.class);
			method.setAccessible(true);
			return method.invoke(null, cat, level, state);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	void partBeds() {
		survival();
		cmd("tp @s 0.5 " + y + " 10.5 0 20");
		twoSittingCats();
		setblock(0, 15, "cozyhomestead:cat_bed");
		setblock(4, 15, "cozyhomestead:cat_bed");
		cmd("clear @s");
		sneakUse(at(0, 15));
		Function<ServerPlayer, String> owner = p -> {
			Cat cat = CatBeds.occupant(p.level(), at(0, 15));
			return cat == null ? "none" : cat.getName().getString();
		};
		String first = on(owner);
		hold(new ItemStack(HomesteadItems.PET_JOURNAL));
		use(at(0, 15));
		String second = on(owner);
		use(at(0, 15));
		String third = on(owner);
		use(at(0, 15));
		String fourth = on(owner);
		check("bed cycles through cats: " + first + "," + second + "," + third + "," + fourth,
				!first.equals(second) && Set.of("Aaa", "Bbb").containsAll(List.of(first, second))
						&& third.equals("none") && fourth.equals(first));
		closeScreen();
		cmd("time set midnight");
		cmd("clear @s");
		cmd("tick rate 100");
		run(p -> {
			cats(p).forEach(cat -> cat.setOrderedToSit(false));
			p.teleportTo(1.5, y, 12.5);
		});
		check("assigned cat sleeps in its own bed", waitUntil(90, 20,
				p -> named(p, first).isLying() && named(p, first).blockPosition().distSqr(at(0, 15)) <= 1));
		boolean stolen = waitUntil(40, 20,
				p -> named(p, second).isLying() && named(p, second).blockPosition().distSqr(at(0, 15)) < 1);
		check("other cat never takes it", !stolen);
		setblock(0, 15, "air");
		ctx.waitTicks(60);
		check("removed bed is forgotten", on(p -> CatBeds.occupant(p.level(), at(0, 15)) == null));
	}

	private boolean underRoof(ServerPlayer player) {
		return !player.level().canSeeSky(named(player, "Aaa").blockPosition());
	}

	void partRain() {
		survival();
		cmd("tp @s 0.5 " + y + " 2.5 180 20");
		cmd("fill -7 " + (y + 3) + " -7 -3 " + (y + 3) + " -3 oak_planks");
		run(p -> tameCat(p, 0.5, -1.5, "Aaa"));
		cmd("weather thunder");
		cmd("tick rate 60");
		ctx.waitTicks(150);
		check("cat runs under the roof in rain", waitUntil(40, 10, this::underRoof));
		shot("shelter");
		int dry = 0;
		for (int i = 0; i < 40; i++) {
			ctx.waitTicks(10);
			if (on(this::underRoof)) {
				dry++;
			}
		}
		check("stays sheltered " + dry + "/40", dry >= 36);
		cmd("tp @s 0.5 " + y + " 22.5");
		check("still follows an owner who leaves", waitUntil(60, 10, p -> named(p, "Aaa").distanceTo(p) < 11));
		int[] colds = on(p -> {
			Cat cat = named(p, "Aaa");
			cat.setNoAi(true);
			cat.setPos(0.5, y, 20.5);
			int outside = countColds(cat, p.level());
			cat.setPos(-4.5, y, -4.5);
			return new int[]{outside, countColds(cat, p.level())};
		});
		check("colds in 4000 rolls: storm outside " + colds[0] + ", under roof " + colds[1], colds[0] > 150 && colds[1] == 0);
	}

	private static int countColds(Cat cat, ServerLevel level) {
		int colds = 0;
		for (int i = 0; i < 4000; i++) {
			CatCareState healthy = CatCareHelper.getState(cat).withAilment(CatAilment.NONE);
			if (invokePrivate(CatHealth.class, "rollAilment", cat, level, healthy) == CatAilment.COLD) {
				colds++;
			}
		}
		return colds;
	}
}
