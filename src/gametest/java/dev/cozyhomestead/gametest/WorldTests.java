package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatStrays;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.shop.NpcShop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** What happens without the player: job claims, stray cats, wild hamsters and plant patches. */
final class WorldTests extends TestBase {
	WorldTests(TestSession session) {
		super(session);
	}

	void partWorld() {
		cmd("tick rate 100");
		for (int i = 0; i < 3; i++) {
			NpcShop shop = NpcShop.values()[i];
			int x = 20 + i * 60; // far apart: the job site search radius is 48
			cmd("tp @s " + x + " " + y + " 6");
			ctx.waitTicks(40);
			setblock(x, 0, "cozyhomestead:" + SHOP_COUNTERS[i]);
			cmd("summon villager " + (x + 2) + " " + y + " 0");
			int polls = 0;
			boolean claimed = false;
			while (polls < 90 && !claimed) {
				claimed = waitUntil(1, 20, p -> !p.level()
						.getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(30), shop::isRunBy).isEmpty());
				polls++;
			}
			check("villager naturally claims " + SHOP_COUNTERS[i] + " after ~" + polls * 20 + " ticks", claimed);
		}
		cmd("kill @e[type=cat]");
		cmd("gamerule spawn_mobs true");
		cmd("fill -45 " + (y - 1) + " -45 45 " + (y - 1) + " -1 dirt_path");
		cmd("fill -45 " + (y - 1) + " 0 45 " + (y - 1) + " 45 dirt_path");
		cmd("tp @s 0.5 " + y + " 0.5");
		ctx.waitTicks(40);
		boolean spawned = false;
		for (int i = 0; i < 60 && !spawned; i++) {
			run(p -> skipToStraySpawn(p.level()));
			spawned = on(p -> p.level().getEntitiesOfClass(Cat.class, p.getBoundingBox().inflate(60),
					cat -> CatCareHelper.getState(cat).stray()).size() == 1);
		}
		check("stray spawns naturally near paths, capped at 1", spawned);
	}

	private static void skipToStraySpawn(ServerLevel level) {
		while (level.getGameTime() % 1200 != 0) {
			((ServerLevelData) level.getLevelData()).setGameTime(level.getGameTime() + 1);
		}
		CatStrays.tickSpawning(level);
	}

	private record WildCount(int lavender, int sunflowers, int hamsters) {
	}

	void partWild() {
		cmd("gamerule spawn_mobs true");
		cmd("gamemode spectator");
		Map<String, WildCount> found = new TreeMap<>();
		for (String biome : List.of("plains", "sunflower_plains", "meadow", "flower_forest")) {
			check(biome + " has hamsters and patches registered", on(p -> isRegistered(p, biome)));
			BlockPos center = on(p -> {
				var hit = p.level().findClosestBiome3d(
						holder -> holder.is(Identifier.withDefaultNamespace(biome)), p.blockPosition(), 6400, 64, 64);
				return hit == null ? null : hit.getFirst();
			});
			if (center == null) {
				info("no " + biome + " within 6400");
				continue;
			}
			cmd("tp @s " + center.getX() + " 140 " + center.getZ() + " 0 40");
			for (int i = 0; i < 12; i++) {
				ctx.waitTicks(40);
			}
			WildCount count = on(p -> count(p, center));
			info(biome + " lavender=" + count.lavender + " sunflower=" + count.sunflowers + " hamsters=" + count.hamsters);
			found.put(biome, count);
			shot("wild_" + biome);
		}
		check("lavender generates", found.values().stream().anyMatch(count -> count.lavender > 0));
		check("cozy sunflower generates", found.values().stream().anyMatch(count -> count.sunflowers > 0));
		check("hamsters spawn with chunks", found.values().stream().anyMatch(count -> count.hamsters > 0));
	}

	private static boolean isRegistered(ServerPlayer player, String name) {
		var biome = player.level().registryAccess().lookupOrThrow(Registries.BIOME)
				.getOrThrow(ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(name))).value();
		String features = biome.getGenerationSettings().features().toString();
		boolean hamsters = biome.getMobSettings().getMobs(MobCategory.CREATURE).unwrap().stream()
				.anyMatch(entry -> entry.value().type() == HomesteadEntities.HAMSTER);
		return hamsters
				&& (name.equals("sunflower_plains") || features.contains("lavender_patch"))
				&& (!name.contains("plains") || features.contains("cozy_sunflower_patch"));
	}

	private static WildCount count(ServerPlayer player, BlockPos center) {
		ServerLevel level = player.level();
		int lavender = 0;
		int sunflowers = 0;
		for (int chunkX = (center.getX() >> 4) - 6; chunkX <= (center.getX() >> 4) + 6; chunkX++) {
			for (int chunkZ = (center.getZ() >> 4) - 6; chunkZ <= (center.getZ() >> 4) + 6; chunkZ++) {
				if (!level.hasChunk(chunkX, chunkZ)) {
					continue;
				}
				for (int i = 0; i < 256; i++) {
					int x = chunkX * 16 + i % 16;
					int z = chunkZ * 16 + i / 16;
					int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
					var state = level.getBlockState(new BlockPos(x, top, z));
					if (state.is(HomesteadBlocks.LAVENDER)) {
						lavender++;
					}
					if (state.is(HomesteadBlocks.COZY_SUNFLOWER)) {
						sunflowers++;
					}
				}
			}
		}
		int hamsters = level.getEntitiesOfClass(HamsterEntity.class, player.getBoundingBox().inflate(200)).size();
		return new WildCount(lavender, sunflowers, hamsters);
	}
}
