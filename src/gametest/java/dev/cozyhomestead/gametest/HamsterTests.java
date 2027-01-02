package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadComponents;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.pet.hamster.HamsterCageBlockEntity;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The hamster cage, the carry pouch, the day and night routine and the wheel. */
final class HamsterTests extends TestBase {
	/** The cage first, the wheel later. */
	private final BlockPos home = at(0, -3);

	HamsterTests(TestSession session) {
		super(session);
	}

	void partHamster() {
		survival();
		cmd("clear @s");
		cmd("tp @s 0.5 " + y + " -1.2 180 45");
		setblock(0, -3, "cozyhomestead:hamster_cage");
		cmd("summon cozyhomestead:hamster 2.5 " + y + " -2.5");
		ctx.waitTicks(4);
		cageSupplies();
		pouch();
		dayAndNight();
		wheel();
	}

	private HamsterCageBlockEntity cage(ServerPlayer player) {
		return (HamsterCageBlockEntity) player.level().getBlockEntity(home);
	}

	private HamsterEntity hamster(ServerPlayer player) {
		return hamsters(player).get(0);
	}

	private boolean isOwnNugget(ServerPlayer player) {
		return hamsters(player).size() == 1 && hamster(player).isOwnedBy(player)
				&& hamster(player).getName().getString().equals("Nugget");
	}

	private void cageSupplies() {
		check("new cage is empty",
				on(p -> cage(p).getBeddingLevel() == 0 && cage(p).getWaterLevel() == 0 && cage(p).getFoodLevel() == 0));
		hold(new ItemStack(HomesteadItems.HAMSTER_BEDDING, 9));
		for (int i = 0; i < 6; i++) {
			use(home);
		}
		ctx.waitTicks(3);
		int left = on(p -> p.getMainHandItem().getCount());
		int level = on(p -> cage(p).getBeddingLevel());
		check("bedding fills cage: level " + level + ", left " + left, level == 4 && left < 9 && left >= 5);
		shot("bedding_full");
		hold(new ItemStack(Items.WATER_BUCKET));
		use(home);
		hold(new ItemStack(HomesteadItems.HAMSTER_SEED_MIX, 9));
		for (int i = 0; i < 4; i++) {
			use(home);
		}
		check("water and food fill", on(p -> cage(p).getWaterLevel() > 0 && cage(p).getFoodLevel() > 0));
	}

	private void scoopUp() {
		run(p -> p.interactOn(hamster(p), InteractionHand.MAIN_HAND, Vec3.ZERO));
	}

	private void pouch() {
		run(p -> {
			HamsterEntity hamster = hamster(p);
			hamster.tame(p);
			hamster.setCustomName(Component.literal("Nugget"));
			hamster.setOrderedToSit(false);
			hamster.setNoAi(true);
		});
		hold(new ItemStack(HomesteadItems.CARRY_POUCH));
		scoopUp();
		ctx.waitTicks(3);
		check("scooped into pouch",
				on(p -> hamsters(p).isEmpty() && p.getMainHandItem().has(HomesteadComponents.HAMSTER_STATE)));
		useInAir();
		ctx.waitTicks(3);
		check("pouch in air releases",
				on(p -> isOwnNugget(p) && !p.getMainHandItem().has(HomesteadComponents.HAMSTER_STATE)));
		scoopUp();
		use(home);
		ctx.waitTicks(3);
		check("pouch puts hamster in cage", on(p -> hamsters(p).isEmpty() && cage(p).isOccupied()));
	}

	private void dayAndNight() {
		cmd("clear @s");
		cmd("tp @s 0.5 " + y + " -1.45 180 60");
		for (int i = 0; i < 5; i++) {
			ctx.waitTicks(80);
			shot("cage_day" + i);
		}
		cmd("time set midnight");
		ctx.waitTicks(30);
		cmd("effect give @s night_vision infinite 0 true");
		ctx.waitTicks(10);
		shot("cage_night");
		check("pet placed by hand stays in cage", on(p -> cage(p).isOccupied()));
		cmd("time set day");
		ctx.waitTicks(40);
		check("hand-placed hamster still in cage by day", on(p -> cage(p).isOccupied()));
		sneakUse(home);
		ctx.waitTicks(3);
		check("sneak + empty hand lets it out", on(p -> hamsters(p).size() == 1 && !cage(p).isOccupied()));
		cmd("time set midnight");
		run(p -> {
			hamster(p).setNoAi(false);
			hamster(p).setOrderedToSit(false);
			hamster(p).teleportTo(3.5, y, -2.5);
		});
		check("goes to cage by itself at night", waitUntil(60, 10, p -> cage(p).isOccupied() && hamsters(p).isEmpty()));
		cmd("time set day");
		check("comes out in the morning with name and owner",
				waitUntil(10, 10, p -> !cage(p).isOccupied() && isOwnNugget(p)));
		cmd("time set midnight");
		boolean inside = waitUntil(60, 10, p -> cage(p).isOccupied());
		run(p -> p.gameMode.destroyBlock(home));
		ctx.waitTicks(4);
		check("breaking occupied cage keeps one hamster",
				inside && on(p -> hamsters(p).size() == 1 && p.level().getBlockState(home).isAir()));
		cmd("time set midnight");
		run(p -> {
			hamster(p).setOrderedToSit(true);
			hamster(p).teleportTo(0.5, y, -2.6);
		});
		ctx.waitTicks(15);
		shot("ham_sleep_outside");
		cmd("time set day");
		ctx.waitTicks(10);
		shot("ham_sit");
	}

	private boolean isInsideWheel(ServerPlayer player) {
		return new AABB(home).contains(hamster(player).position());
	}

	private void wheel() {
		run(p -> {
			hamster(p).setOrderedToSit(false);
			hamster(p).teleportTo(3.5, y, -4.5);
		});
		setblock(0, -3, "cozyhomestead:hamster_wheel");
		cmd("tp @s 1.9 " + y + " -1.3 140 40");
		boolean runs = waitUntil(150, 5, p -> hamster(p).isRunningInWheel());
		ctx.waitTicks(8);
		boolean inside = on(this::isInsideWheel);
		shot("wheel_run");
		ctx.waitTicks(3);
		shot("wheel_run2");
		check("runs inside wheel", runs && inside);
		boolean leaves = waitUntil(40, 5, p -> !hamster(p).isRunningInWheel());
		ctx.waitTicks(3);
		check("leaves wheel", leaves && on(p -> !isInsideWheel(p) && !hamster(p).isInWall()));
		hold(new ItemStack(HomesteadBlocks.HAMSTER_WHEEL));
		shot("wheel_item");
	}
}
