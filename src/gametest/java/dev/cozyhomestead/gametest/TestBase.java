package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/** Helpers shared by all test files. */
abstract class TestBase {
	static final String[] FURNITURE = {
			"cozy_chair", "dining_table", "cozy_sofa", "cozy_rug", "cozy_lamp", "kitchen_sink",
			"bathtub", "toilet", "cat_water_fountain", "store_counter", "adoption_counter", "vet_counter"
	};
	static final String[] SHOP_JOBS = {"shopkeeper", "cat_breeder", "veterinarian"};
	static final String[] SHOP_COUNTERS = {"store_counter", "adoption_counter", "vet_counter"};

	protected final TestSession session;
	protected final ClientGameTestContext ctx;
	protected final int y;

	TestBase(TestSession session) {
		this.session = session;
		this.ctx = session.game;
		this.y = session.y;
	}

	protected void check(String name, boolean ok) {
		session.check(name, ok);
	}

	protected void info(String text) {
		System.out.println("SMOKE INFO " + text);
	}

	/** Computes a value on the server thread. */
	protected <T> T on(Function<ServerPlayer, T> function) {
		return session.world.getServer().computeOnServer(
				server -> function.apply(server.getPlayerList().getPlayers().get(0)));
	}

	/** Runs something on the server thread. */
	protected void run(Consumer<ServerPlayer> action) {
		on(player -> {
			action.accept(player);
			return 0;
		});
	}

	/** Runs a command as the player with owner permissions. {@code clear @s} empties the wallet too. */
	protected void cmd(String command) {
		run(player -> {
			if (command.equals("clear @s")) {
				player.setAttached(HomesteadAttachments.WALLET, 0);
			}
			runCommand(player, command);
		});
	}

	protected static void runCommand(ServerPlayer player, String command) {
		player.level().getServer().getCommands().performPrefixedCommand(
				player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.OWNER), command);
	}

	/** Polls the server every {@code interval} ticks until {@code condition} holds, at most {@code tries} times. */
	protected boolean waitUntil(int tries, int interval, Predicate<ServerPlayer> condition) {
		for (int i = 0; i < tries; i++) {
			ctx.waitTicks(interval);
			if (on(condition::test)) {
				return true;
			}
		}
		return false;
	}

	protected void shot(String name) {
		ctx.waitTicks(4);
		ctx.takeScreenshot(name);
	}

	/** Waits for a screen, takes a screenshot and closes it. */
	protected void shotScreen(Class<? extends Screen> screen, String name) {
		ctx.waitForScreen(screen);
		shot(name);
		closeScreen();
	}

	protected void closeScreen() {
		ctx.setScreen(() -> null);
	}

	/** Sends packets to the server in the same client tick and waits until they were handled. */
	protected void send(int ticks, CustomPacketPayload... payloads) {
		ctx.runOnClient(client -> {
			for (CustomPacketPayload payload : payloads) {
				ClientPlayNetworking.send(payload);
			}
		});
		ctx.waitTicks(ticks);
	}

	protected boolean adv(ServerPlayer player, Identifier id) {
		var advancement = player.level().getServer().getAdvancements().get(id);
		return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
	}

	protected BlockPos at(int x, int z) {
		return new BlockPos(x, y, z);
	}

	/** Uses the main hand item on the top of a block. */
	protected void use(BlockPos pos) {
		run(player -> player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
	}

	protected void sneakUse(BlockPos pos) {
		run(player -> player.setShiftKeyDown(true));
		use(pos);
		run(player -> player.setShiftKeyDown(false));
	}

	/** Uses the main hand item in the air. */
	protected void useInAir() {
		run(player -> player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND));
	}

	protected void hold(ItemStack stack) {
		run(player -> player.setItemInHand(InteractionHand.MAIN_HAND, stack));
	}

	protected void setblock(int x, int z, String block) {
		cmd("setblock " + x + " " + y + " " + z + " " + block);
	}

	protected void survival() {
		cmd("gamemode survival");
		cmd("effect give @s resistance infinite 4 true");
	}

	/** Two rows with every piece of {@link #FURNITURE}, the counters at z = -7. */
	protected void placeFurniture() {
		for (int i = 0; i < FURNITURE.length; i++) {
			setblock(-5 + i % 6 * 2, i < 6 ? -4 : -7, "cozyhomestead:" + FURNITURE[i] + "[facing=south]");
		}
	}

	protected void summonShopVillager(int shop, String position, String extra) {
		cmd("summon villager " + position + " {NoAI:1b," + extra + "VillagerData:{profession:\"cozyhomestead:"
				+ SHOP_JOBS[shop] + "\",level:1,type:\"minecraft:plains\"}}");
	}

	/** The furniture rows with a villager behind each counter. */
	protected void placeShops() {
		placeFurniture();
		for (int i = 0; i < 3; i++) {
			summonShopVillager(i, (1 + 2 * i) + " " + y + " -8.5", "Rotation:[0f,0f],");
		}
		ctx.waitTicks(10);
		shot("villagers");
		cmd("gamemode survival");
		cmd("clear @s");
		cmd("tp @s 0.5 " + y + " -2.5 180 20");
		cmd("effect give @s resistance infinite 4 true");
	}

	protected List<Cat> cats(ServerPlayer player) {
		return player.level().getEntitiesOfClass(Cat.class, player.getBoundingBox().inflate(40));
	}

	protected Cat cat(ServerPlayer player) {
		return cats(player).get(0);
	}

	protected CatCareState care(ServerPlayer player) {
		return CatCareHelper.getState(cat(player));
	}

	protected Cat named(ServerPlayer player, String name) {
		return cats(player).stream().filter(cat -> cat.getName().getString().equals(name)).findFirst().orElseThrow();
	}

	protected Cat tameCat(ServerPlayer player, double x, double z, String name) {
		Cat cat = EntityTypes.CAT.create(player.level(), EntitySpawnReason.COMMAND);
		cat.setPos(x, y, z);
		cat.tame(player);
		cat.setCustomName(Component.literal(name));
		player.level().addFreshEntity(cat);
		CatCareHelper.setState(cat, new CatCareState(95, 95, 95, 90, 0, 0, 95, 95, CatAilment.NONE, false));
		return cat;
	}

	protected CatCareState needs(int hunger, int happiness, int cleanliness, int thirst, int bladder) {
		return new CatCareState(hunger, happiness, cleanliness, 50, 0, 0, thirst, bladder, CatAilment.NONE, false);
	}

	protected List<HamsterEntity> hamsters(ServerPlayer player) {
		return player.level().getEntitiesOfClass(HamsterEntity.class, player.getBoundingBox().inflate(40));
	}
}
