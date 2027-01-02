package dev.cozyhomestead.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.HomesteadRecipes;
import dev.cozyhomestead.client.HomesteadGuideScreen;
import dev.cozyhomestead.cooking.SkilletRecipe;
import dev.cozyhomestead.cooking.SkilletRecipeInput;
import dev.cozyhomestead.home.CozyHome;
import dev.cozyhomestead.home.CozyLampBlock;
import dev.cozyhomestead.home.FurnitureBlock;
import dev.cozyhomestead.home.SeatEntity;
import dev.cozyhomestead.needs.PlayerNeeds;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatBowlBlockEntity;
import dev.cozyhomestead.pet.cat.CatCareState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Furniture, player needs, recipes, saved data and the Cozy Home aura. */
final class HomeTests extends TestBase {
	private static final List<String> DECOR =
			List.of("cozy_bookshelf", "potted_plant", "window_curtains", "wall_clock", "doormat");

	HomeTests(TestSession session) {
		super(session);
	}

	void partHome() {
		savedCatData();
		recipes();
		furnitureGallery();
		waterBowl();
		playerNeeds();
		seating();
		guideAndAdvancements();
	}

	private void savedCatData() {
		CatCareState old = CatCareState.CODEC.parse(JsonOps.INSTANCE,
				JsonParser.parseString("{\"hunger\":50,\"affection\":80}")).getOrThrow();
		check("old 0.2.0 cat data loads", old.hunger() == 50 && old.affection() == 80 && old.thirst() == 85
				&& !old.isSick() && !old.stray());
		CatCareState state = new CatCareState(1, 2, 3, 4, 5, 6, 7, 8, CatAilment.TUMMY_ACHE, true);
		check("cat state codec roundtrip", CatCareState.CODEC.parse(JsonOps.INSTANCE,
				CatCareState.CODEC.encodeStart(JsonOps.INSTANCE, state).getOrThrow()).getOrThrow().equals(state));
	}

	private void recipes() {
		int count = on(p -> (int) p.level().recipeAccess().getRecipes().stream()
				.filter(recipe -> recipe.value() instanceof SkilletRecipe).count());
		check("all 18 skillet and oven recipes load: " + count, count == 18);
		check("skillet stew recipe cooks", on(p -> {
			SkilletRecipeInput input = new SkilletRecipeInput(List.of(
					new ItemStack(HomesteadItems.TOMATO), new ItemStack(Items.POTATO), new ItemStack(Items.CARROT)), false);
			return p.level().recipeAccess().getRecipeFor(HomesteadRecipes.SKILLET_TYPE, input, p.level())
					.map(recipe -> recipe.value().assemble(input).is(HomesteadItems.HOMESTEAD_STEW)).orElse(false);
		}));
	}

	private void furnitureGallery() {
		placeFurniture();
		cmd("tp @s 0.5 " + (y + 1.5) + " 0.5 180 30");
		ctx.runOnClient(client -> client.player.getAbilities().flying = true);
		ctx.waitTicks(40);
		shot("furniture");
		for (int i = 0; i < FURNITURE.length; i++) {
			int index = i;
			check("placed " + FURNITURE[i], on(p -> p.level()
					.getBlockState(at(-5 + index % 6 * 2, index < 6 ? -4 : -7)).getBlock().toString().contains(FURNITURE[index])));
		}
		cmd("gamemode survival");
		cmd("clear @s");
		cmd("tp @s 0.5 " + y + " -2.5 180 20");
		cmd("effect give @s resistance infinite 4 true");
	}

	private void waterBowl() {
		cmd("clear @s");
		setblock(0, -3, "cozyhomestead:cat_bowl");
		cmd("give @s water_bucket");
		ctx.waitTicks(3);
		use(at(0, -3));
		check("water bucket fills bowl, bucket returned",
				on(p -> p.level().getBlockEntity(at(0, -3)) instanceof CatBowlBlockEntity bowl
						&& bowl.hasWater() && bowl.getServings() == 4 && p.getMainHandItem().is(Items.BUCKET)));
		setblock(0, -3, "air");
	}

	private void playerNeeds() {
		cmd("clear @s");
		cmd("effect clear @s");
		cmd("cozyhomestead debug set_needs 0");
		float health = on(p -> p.getHealth());
		ctx.waitTicks(100);
		check("empty needs: mild debuffs, no damage", on(p -> p.hasEffect(MobEffects.SLOWNESS)
				&& p.hasEffect(MobEffects.MINING_FATIGUE) && p.hasEffect(MobEffects.UNLUCK) && p.getHealth() >= health));
		cmd("cozyhomestead debug set_needs 70 15 45");
		ctx.waitTicks(3);
		check("needs synced to client", ctx.computeOnClient(
				client -> PlayerNeedsManager.get(client.player).equals(new PlayerNeeds(70, 15, 45))));
		shot("hud");
		cmd("cozyhomestead debug set_needs 10");
		run(p -> PotionContents.createItemStack(Items.POTION, Potions.WATER).finishUsingItem(p.level(), p));
		check("water bottle restores thirst", on(p -> PlayerNeedsManager.get(p).thirst() == 45));
		use(at(5, -4));
		check("sink drink", on(p -> PlayerNeedsManager.get(p).thirst() == 75));
		cmd("tp @s 0.5 " + y + " -5.5");
		use(at(-3, -7));
		ctx.waitTicks(30);
		run(Entity::stopRiding);
		ctx.waitTicks(3);
		check("toilet", on(p -> PlayerNeedsManager.get(p).bladder() == 100));
		use(at(-5, -7));
		check("bathtub", on(p -> PlayerNeedsManager.get(p).hygiene() == 100));
	}

	private void seating() {
		cmd("tp @s -3 " + y + " -2.5");
		use(at(-5, -4));
		ctx.waitTicks(5);
		check("sit on chair", on(p -> p.getVehicle() instanceof SeatEntity));
		shot("sitting");
		run(Entity::stopRiding);
		ctx.waitTicks(5);
		check("seat cleaned up, player not stuck", on(p -> p.level()
				.getEntitiesOfClass(SeatEntity.class, p.getBoundingBox().inflate(10)).isEmpty() && p.getY() >= y));
		use(at(3, -4));
		check("lamp toggles", on(p -> !p.level().getBlockState(at(3, -4)).getValue(CozyLampBlock.LIT)));
	}

	private void guideAndAdvancements() {
		for (int i = 0; i < 10; i++) {
			int tab = i;
			ctx.setScreen(() -> new HomesteadGuideScreen(tab));
			shot("guide" + tab);
		}
		closeScreen();
		cmd("cozyhomestead debug grant_advancements");
		check("all 20 advancements", on(p -> HomesteadAdvancements.ALL.stream().allMatch(id -> adv(p, id))
				&& HomesteadAdvancements.ALL.size() == 20));
		ctx.waitTicks(40);
	}

	void partLife() {
		cmd("fill -6 " + y + " -6 6 " + (y + 3) + " -6 oak_planks");
		cmd("setblock 0 " + (y + 1) + " -6 glass");
		setblock(-3, -5, "cozyhomestead:cozy_bookshelf[facing=south]");
		cmd("setblock 0 " + (y + 1) + " -5 cozyhomestead:window_curtains[facing=south]");
		cmd("setblock 2 " + (y + 1) + " -5 cozyhomestead:wall_clock[facing=south]");
		cmd("tp @s 0.5 " + y + " 0.5 180 10");
		survival();
		ctx.waitTicks(130);
		check("3 decor blocks: not cozy", on(p -> !CozyHome.isCozy(p)));
		setblock(3, -4, "cozyhomestead:potted_plant");
		setblock(0, -3, "cozyhomestead:doormat[facing=south]");
		ctx.waitTicks(130);
		check("4+ decor blocks in range: cozy, synced",
				on(CozyHome::isCozy) && ctx.computeOnClient(client -> CozyHome.isCozy(client.player)));
		shot("decor");
		cmd("tp @s 1.5 " + y + " -2.5 200 25");
		shot("decor_close");
		cmd("tp @s -1.2 " + y + " -2.2 150 15");
		shot("decor_close2");
		for (String name : DECOR) {
			ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(HomesteadConstants.id(name)));
			hold(stack);
			run(p -> p.getInventory().add(stack.copy()));
		}
		cmd("tp @s 0.5 " + y + " 0.5 180 10");
		shot("decor_items");
		for (Direction facing : Direction.Plane.HORIZONTAL) {
			var clock = HomesteadBlocks.WALL_CLOCK.defaultBlockState().setValue(FurnitureBlock.FACING, facing);
			AABB outline = on(p -> clock.getShape(p.level(), at(0, 0)).bounds());
			Vec3 offset = outline.getCenter().subtract(.5, .5, .5);
			check("clock outline sits behind facing " + facing,
					offset.x * facing.getStepX() + offset.z * facing.getStepZ() < -.3);
		}
		cozyAura();
	}

	/** Compares the thirst lost in the same number of ticks inside and outside the aura. */
	private void cozyAura() {
		cmd("tick rate 100");
		cmd("cozyhomestead debug set_needs 100");
		boolean buff = false;
		for (int i = 0; i < 29; i++) {
			ctx.waitTicks(50);
			buff |= on(p -> p.hasEffect(MobEffects.LUCK));
		}
		int cozyLoss = 100 - on(p -> PlayerNeedsManager.get(p).thirst());
		check("cozy buff pulse arrives", buff);
		cmd("tp @s 0.5 " + y + " 40.5");
		ctx.waitTicks(130);
		check("aura ends when leaving", on(p -> !CozyHome.isCozy(p)));
		cmd("cozyhomestead debug set_needs 100");
		ctx.waitTicks(1450);
		int loss = 100 - on(p -> PlayerNeedsManager.get(p).thirst());
		check("thirst lost: cozy " + cozyLoss + " < normal " + loss, cozyLoss < loss);
		cmd("tick rate 20");
	}
}
