package dev.cozyhomestead.gametest;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.home.FurnitureBlock;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.VillageShopHouses;
import dev.cozyhomestead.village.VillageTerrain;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The shop houses of generated villages and the villagers who work there. */
final class VillageTests extends TestBase {
	private static final List<String> STYLES = List.of("plains", "desert", "savanna", "snowy", "taiga");

	VillageTests(TestSession session) {
		super(session);
	}

	/**
	 * Generates many village layouts per style without placing them and looks for missing or doubled houses.
	 * Every village needs the cottage. At a rare cramped spot one shop house may be missing, see SMOKE MISS in the log.
	 */
	void partStats(int layouts) {
		info("optimizer=" + FabricLoader.getInstance().isModLoaded("structure_layout_optimizer"));
		for (String style : STYLES) {
			LayoutStats stats = on(p -> layoutStats(p, style, layouts));
			check("village_" + style + ": " + stats.complete + "/" + stats.valid + " have all shops and the cottage, cottages=" + stats.cottages + ", missing=" + stats.missingHouses
							+ ", dup=" + stats.duplicates
							+ ", with compact=" + stats.compact + ", abandoned skipped=" + stats.abandoned,
					stats.valid > 0 && stats.cottages == stats.valid && stats.missingHouses <= 1 && stats.duplicates == 0);
		}
	}

	/** Surveys every place around spawn where the seed puts a village, and looks at the village the player starts in. */
	void partSites() {
		List<VillageTerrain.Site> sites = on(p -> sites(p.level()));
		List<Integer> reliefs = sites.stream().map(VillageTerrain.Site::relief).sorted().toList();
		info("seed=" + on(p -> p.level().getSeed()) + " sites=" + sites.size() + " reliefs=" + reliefs);
		info("wet=" + sites.stream().map(VillageTerrain.Site::wetSamples).sorted().toList());
		long kept = sites.stream().filter(VillageTerrain.Site::isWalkable).count();
		check("a fair share of villages remains: " + kept + "/" + sites.size(), kept * 4 >= sites.size());
		long started = System.nanoTime();
		BlockPos nearest = on(p -> p.level().findNearestMapStructure(StructureTags.VILLAGE, p.blockPosition(), 100, false));
		info("search took " + (System.nanoTime() - started) / 1_000_000 + " ms, found " + nearest);
		check("the nearest village stands on walkable ground",
				on(p -> survey(p.level(), ChunkPos.containing(nearest))).isWalkable());
		BlockPos spawn = on(p -> p.level().getServer().overworld().getAttached(HomesteadAttachments.STARTER_COTTAGE_SPAWN).pos());
		check("players still start in a village cottage at " + spawn, on(p -> VillageShopHouses.isInPlayerCottage(p.level(), spawn)));
		info("starter village " + on(p -> survey(p.level(), ChunkPos.containing(spawn))));
		cmd("gamemode spectator");
		cmd("tp @s " + spawn.getX() + " " + (spawn.getY() + 45) + " " + (spawn.getZ() + 60) + " 180 40");
		ctx.waitTicks(400);
		shot("starter_village");
		cmd("tp @s " + spawn.getX() + " " + (spawn.getY() + 45) + " " + (spawn.getZ() - 60) + " 0 40");
		ctx.waitTicks(200);
		shot("starter_village_back");
	}

	private static List<VillageTerrain.Site> sites(ServerLevel level) {
		var placement = (RandomSpreadStructurePlacement) level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET)
				.getOrThrow(BuiltinStructureSets.VILLAGES).value().placement();
		var chunks = level.getChunkSource();
		List<VillageTerrain.Site> sites = new ArrayList<>();
		for (int x = -8; x <= 8; x++) {
			for (int z = -8; z <= 8; z++) {
				ChunkPos chunk = placement.getPotentialStructureChunk(level.getSeed(), x * placement.spacing(), z * placement.spacing());
				int height = chunks.getGenerator().getFirstFreeHeight(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(),
						Heightmap.Types.WORLD_SURFACE_WG, level, chunks.randomState());
				var biome = chunks.getGenerator().getBiomeSource().getNoiseBiome(chunk.getMiddleBlockX() >> 2, height >> 2,
						chunk.getMiddleBlockZ() >> 2, chunks.randomState().sampler());
				if (STYLES.stream().anyMatch(style -> village(level, style).value().biomes().contains(biome))) {
					sites.add(survey(level, chunk));
				}
			}
		}
		return sites;
	}

	private static VillageTerrain.Site survey(ServerLevel level, ChunkPos chunk) {
		var chunks = level.getChunkSource();
		return VillageTerrain.survey(chunks.getGenerator(), chunks.randomState(), level, chunk);
	}

	private static final class LayoutStats {
		int valid;
		int complete;
		int cottages;
		int missingHouses;
		int duplicates;
		int compact;
		int abandoned;
	}

	private static Holder<Structure> village(ServerLevel level, String style) {
		return level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(
				ResourceKey.create(Registries.STRUCTURE, Identifier.withDefaultNamespace("village_" + style)));
	}

	private static StructureStart generate(ServerLevel level, String style, long seed, ChunkPos chunk) {
		var chunks = level.getChunkSource();
		Holder<Structure> village = village(level, style);
		return village.value().generate(village, level.dimension(), level.registryAccess(), chunks.getGenerator(),
				chunks.getGenerator().getBiomeSource(), chunks.randomState(), level.getStructureManager(),
				seed, chunk, 0, level, biome -> true);
	}

	private LayoutStats layoutStats(ServerPlayer player, String style, int layouts) {
		LayoutStats stats = new LayoutStats();
		var level = player.level();
		for (int i = 0; i < layouts; i++) {
			StructureStart start = generate(level, style, level.getSeed() + i * 7919L, new ChunkPos(i * 37 - 500, i * 53 - 700));
			if (!start.isValid()) {
				continue;
			}
			String pieces = start.getPieces().toString();
			if (pieces.contains("zombie/")) {
				stats.abandoned++;
				continue;
			}
			stats.valid++;
			if (pieces.contains("_compact")) {
				stats.compact++;
			}
			int houses = pieces.split("cozyhomestead:village/" + style + "/", -1).length - 1;
			if (houses > 4) {
				stats.duplicates++;
			}
			if (pieces.contains(style + "/cottage")) {
				stats.cottages++;
			}
			List<String> missing = Stream.of("cottage", "store", "adoption", "vet")
					.filter(house -> !pieces.contains(style + "/" + house)).toList();
			stats.missingHouses += missing.size();
			if (missing.isEmpty()) {
				stats.complete++;
			} else {
				System.out.println("SMOKE MISS " + style + " layout=" + i + " pieces=" + start.getPieces().size() + " missing=" + missing);
			}
		}
		return stats;
	}

	/** Places one village per style and waits whether the three shop villagers keep their job. */
	void partVillage() {
		for (int i = 0; i < STYLES.size(); i++) {
			String style = STYLES.get(i);
			int x = 400 * (i + 1);
			Map<UUID, NpcShop> staff = placeVillage(style, x);
			check(style + " shop villagers have trade experience, or vanilla resets their job",
					on(p -> staff.keySet().stream().allMatch(id -> ((Villager) p.level().getEntity(id)).getVillagerXp() > 0)));
			ctx.waitTicks(40);
			Map<String, BlockPos> counters = on(p -> counters(p, x));
			check(style + " placed counters " + counters.keySet(), counters.size() == 3);
			photographHouses(style, counters, i == 0, i < 2);
			ctx.waitTicks(200);
			run(p -> villagers(p, x).forEach(villager -> info(style + " "
					+ villager.getVillagerData().profession().getRegisteredName() + " " + villager.blockPosition())));
			check(style + " shop villagers keep job", on(p -> employedShops(p, x)).size() == 3);
			// The villagers themselves, not others who took over the counter after they lost it.
			check(style + " original staff keeps its jobs " + staff.values(), staff.size() == 3 && on(p -> staff.entrySet()
					.stream().allMatch(entry -> p.level().getEntity(entry.getKey()) instanceof Villager villager
							&& villager.isAlive() && NpcShop.of(villager) == entry.getValue())));
		}
	}

	/** Places a village and returns its shop villagers as they were before their first tick. */
	private Map<UUID, NpcShop> placeVillage(String style, int x) {
		cmd("gamemode spectator");
		cmd("tp @s " + x + " " + (y + 30) + " 0");
		ctx.waitTicks(60);
		// The place command refuses to work while a chunk below the village is missing
		check(style + " village area is loaded", waitUntil(60, 20, p -> ChunkPos.rangeClosed(new ChunkPos(x >> 4, 0), 7)
				.allMatch(chunk -> p.level().isLoaded(chunk.getWorldPosition()))));
		return on(p -> {
			runCommand(p, "place structure minecraft:village_" + style + " " + x + " " + y + " 0");
			return villagers(p, x).stream().filter(villager -> NpcShop.of(villager) != null)
					.collect(Collectors.toMap(Villager::getUUID, NpcShop::of));
		});
	}

	/** A villager in a Starter Cottage is moved outside, and never into the blocks in front of the door. */
	void partCottage() {
		for (int i = 0; i < STYLES.size(); i++) {
			String style = STYLES.get(i);
			int x = 400 * (i + 1);
			placeVillage(style, x);
			BoundingBox cottage = on(p -> registerVillage(p.level(), style, new ChunkPos(x >> 4, 0)));
			BlockPos inside = cottage.getCenter().atY(y);
			cottageRooms(style, new ChunkPos(x >> 4, 0), i < 2);
			UUID id = on(p -> {
				PoolElementStructurePiece piece = cottagePiece(p.level(), style, new ChunkPos(x >> 4, 0));
				Direction front = piece.getRotation().rotate(Direction.SOUTH);
				BlockPos doorstep = inside.relative(front, 6);
				BlockPos.betweenClosed(doorstep.offset(-1, -1, -1), doorstep.offset(1, 3, 1)).forEach(pos -> {
					if (!cottage.isInside(pos)) {
						p.level().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
					}
				});
				Villager villager = EntityTypes.VILLAGER.create(p.level(), EntitySpawnReason.COMMAND);
				villager.setPos(Vec3.atBottomCenterOf(inside));
				p.level().addFreshEntity(villager);
				return villager.getUUID();
			});
			boolean left = waitUntil(8, 5, p -> !cottage.isInside(p.level().getEntity(id).blockPosition()));
			check(style + " villager leaves the cottage, not into a wall", left && on(p -> {
				Villager villager = (Villager) p.level().getEntity(id);
				info(style + " cottage " + cottage + " villager now at " + villager.position());
				return !villager.isInWall() && p.level().noCollision(villager)
						&& p.level().canSeeSky(villager.blockPosition());
			}));
			routesAroundCottage(style, cottage, id, new ChunkPos(x >> 4, 0));
		}
	}

	/** World position of a block in the cottage template. */
	private static BlockPos inCottage(PoolElementStructurePiece cottage, int x, int y, int z) {
		return cottage.getPosition().offset(new BlockPos(x, y, z).rotate(cottage.getRotation()));
	}

	/** The stairs lead to the upper floor, and every room has what it is for. */
	private void cottageRooms(String style, ChunkPos chunk, boolean photos) {
		check(style + " cottage stairs lead up to the landing", on(p -> {
			PoolElementStructurePiece cottage = cottagePiece(p.level(), style, chunk);
			Zombie walker = EntityTypes.ZOMBIE.create(p.level(), EntitySpawnReason.COMMAND);
			walker.setPos(Vec3.atBottomCenterOf(inCottage(cottage, 5, 1, 7)));
			walker.setOnGround(true);
			Path path = walker.getNavigation().createPath(inCottage(cottage, 6, 5, 4), 0);
			return path != null && path.canReach();
		}));
		Map<String, int[]> rooms = new LinkedHashMap<>();
		rooms.put("cozy_sofa", new int[] {2, 1, 6});
		rooms.put("cozy_stove", new int[] {4, 1, 2});
		rooms.put("bathtub", new int[] {8, 1, 2});
		rooms.put("_bed", new int[] {2, 5, 2});
		rooms.put("cat_bed", new int[] {2, 5, 7});
		check(style + " cottage has its five rooms", on(p -> {
			PoolElementStructurePiece cottage = cottagePiece(p.level(), style, chunk);
			return rooms.entrySet().stream().allMatch(room -> p.level().getBlockState(
					inCottage(cottage, room.getValue()[0], room.getValue()[1], room.getValue()[2])).toString().contains(room.getKey()));
		}));
		photo(style, chunk, "front", new int[] {0, 5, 19}, new int[] {5, 5, 9});
		if (photos) {
			photo(style, chunk, "back", new int[] {13, 6, -7}, new int[] {5, 5, 1});
			photo(style, chunk, "living", new int[] {7, 1, 8}, new int[] {2, 1, 6});
			photo(style, chunk, "stairs", new int[] {3, 1, 8}, new int[] {8, 2, 5});
			photo(style, chunk, "kitchen", new int[] {5, 1, 4}, new int[] {3, 1, 2});
			photo(style, chunk, "bathroom", new int[] {7, 1, 4}, new int[] {8, 1, 2});
			photo(style, chunk, "landing", new int[] {6, 5, 2}, new int[] {7, 5, 8});
			photo(style, chunk, "bedroom", new int[] {4, 5, 5}, new int[] {2, 5, 2});
			photo(style, chunk, "pet_room", new int[] {4, 6, 7}, new int[] {2, 5, 8});
		}
	}

	private void photo(String style, ChunkPos chunk, String room, int[] from, int[] to) {
		BlockPos eye = on(p -> inCottage(cottagePiece(p.level(), style, chunk), from[0], from[1], from[2]));
		BlockPos target = on(p -> inCottage(cottagePiece(p.level(), style, chunk), to[0], to[1], to[2]));
		cmd("tp @s " + (eye.getX() + .5) + " " + eye.getY() + " " + (eye.getZ() + .5) + " facing "
				+ (target.getX() + .5) + " " + (target.getY() + .6) + " " + (target.getZ() + .5));
		ctx.waitTicks(15);
		shot(style + "_cottage_" + room);
	}

	/** Villagers beside the cottage stay where they are, and no route leads through its door, open or closed. */
	private void routesAroundCottage(String style, BoundingBox cottage, UUID id, ChunkPos chunk) {
		BlockPos door = on(p -> BlockPos.betweenClosedStream(cottage)
				.filter(pos -> p.level().getBlockState(pos).getBlock() instanceof DoorBlock
						&& pos.equals(inCottage(cottagePiece(p.level(), style, chunk), 5, 1, 9)))
				.map(BlockPos::immutable).findFirst().orElseThrow());
		Direction front = on(p -> cottagePiece(p.level(), style, chunk).getRotation().rotate(Direction.SOUTH));
		BlockPos porch = door.relative(front);
		BlockPos bedroom = cottage.getCenter().atY(door.getY());
		run(p -> {
			for (BlockPos pos : BlockPos.betweenClosed(porch.relative(front).offset(-1, 0, -1), porch.relative(front).offset(1, 2, 1))) {
				if (!cottage.isInside(pos)) {
					p.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
				}
			}
			Villager villager = (Villager) p.level().getEntity(id);
			villager.setNoAi(true);
			villager.setPos(Vec3.atBottomCenterOf(porch));
			villager.setOnGround(true);
		});
		check(style + " villager on the porch is left alone", on(p -> {
			Villager villager = (Villager) p.level().getEntity(id);
			villager.tickCount = 20 - villager.getId() % 20;
			VillageShopHouses.keepVillagerOutOfCottage(villager, p.level());
			return villager.blockPosition().equals(porch);
		}));
		for (boolean open : new boolean[] {false, true}) {
			check(style + " no route through the " + (open ? "open" : "closed") + " cottage door", on(p -> {
				BlockState state = p.level().getBlockState(door);
				((DoorBlock) state.getBlock()).setOpen(null, p.level(), state, door, open);
				Villager villager = (Villager) p.level().getEntity(id);
				villager.setOnGround(true);
				Path path = villager.getNavigation().createPath(bedroom, 1);
				return path != null && !path.canReach();
			}));
		}
	}

	private static PoolElementStructurePiece cottagePiece(ServerLevel level, String style, ChunkPos chunk) {
		return generate(level, style, level.getSeed(), chunk).getPieces().stream()
				.filter(VillageShopHouses::isCottagePiece).map(PoolElementStructurePiece.class::cast).findFirst().orElseThrow();
	}

	/** Unlike worldgen, the place command does not save which structure is where. Returns the cottage. */
	private static BoundingBox registerVillage(ServerLevel level, String style, ChunkPos chunk) {
		Structure village = village(level, style).value();
		StructureStart start = generate(level, style, level.getSeed(), chunk);
		SectionPos section = SectionPos.bottomOf(level.getChunk(chunk.x(), chunk.z()));
		level.structureManager().setStartForStructure(section, village, start, level.getChunk(chunk.x(), chunk.z()));
		BoundingBox box = start.getBoundingBox();
		for (int chunkX = box.minX() >> 4; chunkX <= box.maxX() >> 4; chunkX++) {
			for (int chunkZ = box.minZ() >> 4; chunkZ <= box.maxZ() >> 4; chunkZ++) {
				level.structureManager().addReferenceForStructure(
						section, village, chunk.pack(), level.getChunk(chunkX, chunkZ));
			}
		}
		return cottagePiece(level, style, chunk).getBoundingBox();
	}

	private Map<String, BlockPos> counters(ServerPlayer player, int centerX) {
		Map<String, BlockPos> counters = new TreeMap<>();
		for (BlockPos pos : BlockPos.betweenClosed(centerX - 110, y - 3, -110, centerX + 110, y + 8, 110)) {
			String name = player.level().getBlockState(pos).getBlock().toString();
			if (name.contains("cozyhomestead:") && name.contains("_counter")) {
				counters.put(name.replaceAll(".*:|}", ""), pos.immutable());
			}
		}
		return counters;
	}

	private List<Villager> villagers(ServerPlayer player, int centerX) {
		return player.level().getEntitiesOfClass(Villager.class,
				new AABB(centerX - 130, y - 10, -130, centerX + 130, y + 30, 130));
	}

	private Set<NpcShop> employedShops(ServerPlayer player, int centerX) {
		return villagers(player, centerX).stream().map(NpcShop::of).filter(shop -> shop != null).collect(Collectors.toSet());
	}

	private void photographHouses(String style, Map<String, BlockPos> counters, boolean withStore, boolean withInside) {
		counters.forEach((name, counter) -> {
			boolean store = name.startsWith("store");
			Direction front = on(p -> p.level().getBlockState(counter).getValue(FurnitureBlock.FACING));
			if (!store || withStore) {
				BlockPos eye = counter.relative(front, 17).relative(front.getClockWise(), 7);
				cmd("tp @s " + eye.getX() + " " + (counter.getY() + 5) + " " + eye.getZ() + " facing "
						+ counter.getX() + " " + (counter.getY() + 3) + " " + counter.getZ());
				ctx.waitTicks(20);
				shot(style + "_" + name);
			}
			if (!store && withInside) {
				BlockPos eye = counter.relative(front, 5).relative(front.getClockWise(), 3);
				cmd("tp @s " + (eye.getX() + .5) + " " + (counter.getY() + 1.2) + " " + (eye.getZ() + .5) + " facing "
						+ (counter.getX() + .5) + " " + (counter.getY() + .8) + " " + (counter.getZ() + .5));
				ctx.waitTicks(10);
				shot(style + "_inside_" + name);
			}
		});
	}
}
