package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.LongFunction;
import java.util.stream.Stream;

/**
 * Gives every newly generated vanilla village one staffed house per {@link NpcShop}. Weighted template pool entries
 * could leave a village without them, so they are offered first at each house plot until each has been placed once.
 * The few layouts too cramped for all of them are re-rolled at the same spot.
 * Abandoned (zombie) villages use other pools and are left alone.
 */
public final class VillageShopHouses {

	/**
	 * House variants per shop, largest first, by vanilla house pool, e.g. {@code minecraft:village/plains/houses}.
	 * Desert plots are often too tight for the big buildings, so those shops have a compact variant there.
	 */
	private static final Map<Identifier, List<List<StructurePoolElement>>> HOUSES = Map.of(
			pool("plains"), List.of(shop("plains/cottage"), shop("plains/store"), shop("plains/adoption"), shop("plains/vet")),
			pool("desert"), List.of(
					shop("desert/cottage"),
					shop("desert/store"),
					shop("desert/adoption", "desert/adoption_compact"),
					shop("desert/vet", "desert/vet_compact")),
			pool("savanna"), List.of(shop("savanna/cottage"), shop("savanna/store"), shop("savanna/adoption"), shop("savanna/vet")),
			pool("snowy"), List.of(shop("snowy/cottage"), shop("snowy/store"), shop("snowy/adoption"), shop("snowy/vet")),
			pool("taiga"), List.of(shop("taiga/cottage"), shop("taiga/store"), shop("taiga/adoption"), shop("taiga/vet")));

	private static final Set<ResourceKey<Structure>> VILLAGES = Set.of(
			BuiltinStructures.VILLAGE_PLAINS, BuiltinStructures.VILLAGE_DESERT, BuiltinStructures.VILLAGE_SAVANNA,
			BuiltinStructures.VILLAGE_SNOWY, BuiltinStructures.VILLAGE_TAIGA);
	private static final List<MemoryModuleType<GlobalPos>> CLAIMS =
			List.of(MemoryModuleType.HOME, MemoryModuleType.JOB_SITE, MemoryModuleType.POTENTIAL_JOB_SITE);
	private static final int MAX_REROLLS = 40;
	private static final long REROLL_SEED_STEP = 0x9E3779B97F4A7C15L;

	private VillageShopHouses() {
	}

	private static Identifier pool(String style) {
		return Identifier.withDefaultNamespace("village/" + style + "/houses");
	}

	private static List<StructurePoolElement> shop(String... variants) {
		return Stream.of(variants)
				.map(path -> (StructurePoolElement) StructurePoolElement.single(HomesteadConstants.id("village/" + path).toString())
						.apply(StructureTemplatePool.Projection.RIGID))
				.toList();
	}

	/** Returns {@code candidates} with the shop houses this village still lacks moved to the front. */
	public static List<StructurePoolElement> offerFirst(
			Optional<ResourceKey<StructureTemplatePool>> pool, List<?> placedPieces, List<StructurePoolElement> candidates) {
		List<List<StructurePoolElement>> shops = pool.map(key -> HOUSES.get(key.identifier())).orElse(null);
		if (shops == null) {
			return candidates;
		}
		Set<StructurePoolElement> placed = elements(placedPieces);
		List<StructurePoolElement> result = new ArrayList<>();
		for (List<StructurePoolElement> variants : shops) {
			if (Collections.disjoint(variants, placed)) {
				result.addAll(variants);
			}
		}
		result.addAll(candidates);
		return result;
	}

	/**
	 * Generates a structure, retrying with derived seeds while it is a living village that lacks a shop house.
	 * At the rare spot where no attempt fits them all, the best attempt is kept: one with the cottage, then most shops.
	 */
	public static StructureStart rerollUntilComplete(Holder<Structure> structure, long seed, LongFunction<StructureStart> generate) {
		StructureStart first = generate.apply(seed);
		if (!isVillage(structure) || !first.isValid() || isAbandoned(first) || isComplete(first)) {
			return first;
		}
		StructureStart best = first;
		for (int i = 1; i <= MAX_REROLLS; i++) {
			StructureStart next = generate.apply(seed + i * REROLL_SEED_STEP);
			if (!next.isValid() || isAbandoned(next)) {
				continue;
			}
			if (isComplete(next)) {
				return next;
			}
			if (completeness(next) > completeness(best)) {
				best = next;
			}
		}
		return best;
	}

	/** Ranks incomplete layouts: the cottage counts more than all shops together. */
	private static int completeness(StructureStart start) {
		Set<StructurePoolElement> placed = elements(start.getPieces());
		int shops = (int) HOUSES.values().stream().flatMap(List::stream)
				.filter(variants -> !Collections.disjoint(variants, placed)).count();
		return shops + (start.getPieces().stream().anyMatch(VillageShopHouses::isCottagePiece) ? 10 : 0);
	}

	/** True for the five vanilla villages that get our houses. */
	public static boolean isVillage(Holder<Structure> structure) {
		return VILLAGES.stream().anyMatch(structure::is);
	}

	private static boolean isComplete(StructureStart start) {
		Set<StructurePoolElement> placed = elements(start.getPieces());
		return HOUSES.values().stream().anyMatch(shops ->
				shops.stream().noneMatch(variants -> Collections.disjoint(variants, placed)));
	}

	private static boolean isAbandoned(StructureStart start) {
		return elements(start.getPieces()).stream().anyMatch(element ->
				element instanceof SinglePoolElement single && single.getTemplateLocation().getPath().contains("/zombie/"));
	}

	/** True if {@code piece} is one of our Starter Cottage structure pieces. */
	public static boolean isCottagePiece(Object piece) {
		return piece instanceof PoolElementStructurePiece poolPiece
				&& poolPiece.getElement() instanceof SinglePoolElement single
				&& HomesteadConstants.MOD_ID.equals(single.getTemplateLocation().getNamespace())
				&& single.getTemplateLocation().getPath().endsWith("/cottage");
	}

	/** True if {@code pos} lies inside (or on the doorway of) any generated player Starter Cottage. */
	public static boolean isInPlayerCottage(ServerLevel level, BlockPos pos) {
		return findCottagePieceAt(level, pos) != null;
	}

	/** Keeps villagers from claiming beds inside or wandering into a player's Starter Cottage. */
	public static void keepVillagerOutOfCottage(Villager villager, ServerLevel level) {
		if ((villager.tickCount + villager.getId()) % 20 != 0) {
			return;
		}
		for (MemoryModuleType<GlobalPos> claim : CLAIMS) {
			Optional<GlobalPos> claimed = villager.getBrain().getMemory(claim);
			if (claimed.isPresent()
					&& claimed.get().dimension().equals(level.dimension())
					&& isInPlayerCottage(level, claimed.get().pos())) {
				villager.releasePoi(claim);
				villager.getBrain().eraseMemory(claim);
			}
		}
		PoolElementStructurePiece cottage = findCottagePieceAt(level, villager.blockPosition());
		if (cottage != null && isIndoors(cottage, villager.blockPosition())) {
			BlockPos outside = findFreeSpotOutside(villager, level, cottage);
			if (outside == null) {
				return;
			}
			if (villager.isSleeping()) {
				villager.stopSleeping();
			}
			villager.getNavigation().stop();
			villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
			villager.teleportTo(outside.getX() + 0.5, outside.getY(), outside.getZ() + 0.5);
		}
	}

	/** True between the walls and in the doorway, but not beside the house or on its porch. */
	private static boolean isIndoors(PoolElementStructurePiece cottage, BlockPos pos) {
		// The template has an empty row on every side, and the porch is the last row before it
		BoundingBox building = cottage.getBoundingBox().inflatedBy(-1);
		Direction front = cottage.getRotation().rotate(Direction.SOUTH);
		BlockPos column = pos.atY(building.getCenter().getY());
		return cottage.getBoundingBox().isInside(pos)
				&& building.isInside(column) && building.isInside(column.relative(front));
	}

	/** The open-air spot closest to the front door where the villager fits and has ground below, or null. */
	private static @Nullable BlockPos findFreeSpotOutside(Villager villager, ServerLevel level, PoolElementStructurePiece cottage) {
		Direction front = cottage.getRotation().rotate(Direction.SOUTH);
		BlockPos doorstep = cottage.getBoundingBox().getCenter().relative(front, 6).atY(villager.blockPosition().getY());
		return BlockPos.findClosestMatch(doorstep, 6, 3, pos -> {
			AABB standing = villager.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(pos));
			return level.canSeeSky(pos)
					&& findCottagePieceAt(level, pos) == null
					&& level.noCollision(villager, standing)
					&& !level.noCollision(villager, standing.move(0, -0.2, 0))
					&& !level.containsAnyLiquid(standing);
		}).orElse(null);
	}

	private static @Nullable PoolElementStructurePiece findCottagePieceAt(ServerLevel level, BlockPos pos) {
		StructureStart start = level.structureManager().getStructureWithPieceAt(pos, StructureTags.VILLAGE);
		if (!start.isValid()) {
			return null;
		}
		for (StructurePiece piece : start.getPieces()) {
			if (isCottagePiece(piece)
					&& piece instanceof PoolElementStructurePiece poolPiece
					&& poolPiece.getBoundingBox().inflatedBy(1).isInside(pos)) {
				return poolPiece;
			}
		}
		return null;
	}

	private static Set<StructurePoolElement> elements(List<?> pieces) {
		Set<StructurePoolElement> elements = new HashSet<>();
		for (Object piece : pieces) {
			if (piece instanceof PoolElementStructurePiece poolPiece) {
				elements.add(poolPiece.getElement());
			}
		}
		return elements;
	}
}
