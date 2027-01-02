package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Runs the parts named in the system property {@code smoke.part} (comma separated), each in its own world.
 * Without the property it runs every part that needs no extra mods.
 */
public class GameTestRunner implements FabricClientGameTest {
	private enum World { FLAT, NORMAL }

	private record Part(World world, boolean needsExtras, Consumer<TestSession> body) {
	}

	private static final Map<String, Part> PARTS = new LinkedHashMap<>();

	static {
		part("partShop", s -> new ShopTests(s).partShop());
		part("partTrade", s -> new ShopTests(s).partTrade());
		part("partEcon", s -> new EconomyTests(s).partEcon());
		part("partCats", s -> new CatTests(s).partCats());
		part("partCatAnim", s -> new CatTests(s).partCatAnim());
		part("partPets", s -> new PetBondTests(s).partPets());
		part("partBeds", s -> new PetBondTests(s).partBeds());
		part("partRain", s -> new PetBondTests(s).partRain());
		part("partDogs", s -> new DogTests(s).partDogs());
		part("partHamster", s -> new HamsterTests(s).partHamster());
		part("partKittens", s -> new PetFamilyTests(s).partKittens());
		part("partTricks", s -> new PetFamilyTests(s).partTricks());
		part("partCollars", s -> new PetFamilyTests(s).partCollars());
		part("partTunnels", s -> new PetFamilyTests(s).partTunnels());
		part("partHome", s -> new HomeTests(s).partHome());
		part("partLife", s -> new HomeTests(s).partLife());
		part("partVillage", s -> new VillageTests(s).partVillage());
		part("partCottage", s -> new VillageTests(s).partCottage());
		part("partStats", s -> new VillageTests(s).partStats(80));
		part("partSeasons", s -> new VillageLifeTests(s).partSeasons());
		part("partSales", s -> new VillageLifeTests(s).partSales());
		part("partFriends", s -> new VillageLifeTests(s).partFriends());
		part("partDecor", s -> new VillageLifeTests(s).partDecor());
		part("partWorld", s -> new WorldTests(s).partWorld());
		PARTS.put("partSites", new Part(World.NORMAL, false, s -> new VillageTests(s).partSites()));
		PARTS.put("partWild", new Part(World.NORMAL, false, s -> new WorldTests(s).partWild()));
		// Extra mods or resource packs, see scripts/run-gametests.sh
		PARTS.put("partTerrain", new Part(World.NORMAL, true, s -> new VillageTests(s).partStats(25)));
		PARTS.put("partCatAnimEmf", new Part(World.FLAT, true, s -> new CatTests(s).partCatAnim()));
	}

	private static void part(String name, Consumer<TestSession> body) {
		PARTS.put(name, new Part(World.FLAT, false, body));
	}

	@Override
	public void runTest(ClientGameTestContext game) {
		TestSession session = new TestSession(game);
		for (String name : selectedParts()) {
			System.out.println("SMOKE PART " + name);
			Part part = PARTS.get(name);
			if (part == null) {
				session.check("unknown part " + name + ", known: " + PARTS.keySet(), false);
				continue;
			}
			try (TestSingleplayerContext world = game.worldBuilder()
					.setUseConsistentSettings(part.world() == World.FLAT)
					.adjustSettings(settings -> {
						String seed = System.getProperty("smoke.seed", "");
						if (!seed.isEmpty()) {
							settings.setSeed(seed);
						}
					}).create()) {
				session.world = world;
				prepareWorld(session);
				part.body().accept(session);
			} catch (Throwable t) {
				t.printStackTrace();
				session.check("no exception: " + t, false);
			}
		}
		System.out.println("SMOKE TOTAL pass=" + session.passed + " fail=" + session.failed);
		if (session.failed > 0) {
			throw new AssertionError(session.failed + " in-game checks failed");
		}
	}

	private static List<String> selectedParts() {
		String selected = System.getProperty("smoke.part", "");
		if (!selected.isBlank()) {
			return List.of(selected.trim().split("\\s*,\\s*"));
		}
		return PARTS.entrySet().stream().filter(e -> !e.getValue().needsExtras()).map(Map.Entry::getKey).toList();
	}

	private static void prepareWorld(TestSession session) {
		session.game.waitTicks(60);
		session.y = session.world.getServer().computeOnServer(
				server -> server.getPlayerList().getPlayers().get(0).blockPosition().getY());
		new TestBase(session) {
			void prepare() {
				cmd("gamerule send_command_feedback false");
				cmd("time set day");
				cmd("gamerule advance_time false");
				cmd("gamerule spawn_mobs false");
				cmd("weather clear");
				cmd("gamemode creative");
				cmd("tp @s 0.5 " + y + " 0.5 180 20");
				cmd("kill @e[type=!player]");
				if (on(p -> p.level().getServer().overworld()
						.getAttached(HomesteadAttachments.STARTER_COTTAGE_SPAWN) == null)) {
					check("a world without a cottage still hands out the Field Guide",
							on(p -> p.getInventory().countItem(HomesteadItems.HOMESTEAD_GUIDE) == 1));
				}
				cmd("clear @s");
			}
		}.prepare();
	}
}
