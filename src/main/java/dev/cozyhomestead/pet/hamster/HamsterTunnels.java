package dev.cozyhomestead.pet.hamster;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Lets caged hamsters visit other cages through Hamster Tunnels. A visit is one step on the server thread, so the
 * hamster is always in exactly one cage and there is nothing to lose when a tunnel breaks. Clients only draw the walk.
 */
public final class HamsterTunnels {
	public static final int MAX_TUNNELS = 48;
	private static final int VISIT_HAPPINESS = 8;

	private HamsterTunnels() {
	}

	/** Moves the occupant of the cage to the best free cage it can reach. Returns that cage's position. */
	public static @Nullable BlockPos tryVisit(ServerLevel level, HamsterCageBlockEntity cage) {
		if (!cage.isOccupied() || cage.isNightGuest() || HamsterEntity.isBedtime(level)) {
			return null;
		}
		List<BlockPos> route = findRoute(level, cage);
		if (route.isEmpty() || !(level.getBlockEntity(route.getLast()) instanceof HamsterCageBlockEntity target)
				|| !cage.moveOccupantTo(target, VISIT_HAPPINESS, route)) {
			return null;
		}
		scurry(level, cage.getBlockPos());
		scurry(level, target.getBlockPos());
		return target.getBlockPos();
	}

	private static void scurry(ServerLevel level, BlockPos pos) {
		level.playSound(null, pos, SoundEvents.WOOL_STEP, SoundSource.BLOCKS, 0.6f, 1.7f);
	}

	/**
	 * Breadth-first through the tubes, so equally comfortable cages are visited nearest first. Returns every block from
	 * the first cage to the chosen one, or an empty list.
	 */
	private static List<BlockPos> findRoute(ServerLevel level, HamsterCageBlockEntity start) {
		Map<BlockPos, BlockPos> cameFrom = new HashMap<>();
		Queue<BlockPos> tunnels = new ArrayDeque<>();
		HamsterCageBlockEntity best = null;
		int visited = 0;
		BlockPos current = start.getBlockPos();
		while (current != null) {
			for (Direction direction : Direction.values()) {
				BlockPos next = current.relative(direction);
				// Never loads a chunk just to look for a cage
				if (!level.isLoaded(next)) {
					continue;
				}
				if (level.getBlockState(next).getBlock() instanceof HamsterTunnelBlock) {
					if (cameFrom.putIfAbsent(next, current) == null) {
						tunnels.add(next);
					}
				} else if (visited > 0 && level.getBlockEntity(next) instanceof HamsterCageBlockEntity cage
						&& !cage.isOccupied() && (best == null || cage.comfort() > best.comfort())) {
					best = cage;
					cameFrom.putIfAbsent(next, current);
				}
			}
			current = visited++ < MAX_TUNNELS ? tunnels.poll() : null;
		}
		if (best == null) {
			return List.of();
		}
		LinkedList<BlockPos> route = new LinkedList<>();
		for (BlockPos pos = best.getBlockPos(); pos != null; pos = cameFrom.get(pos)) {
			route.addFirst(pos);
		}
		return List.copyOf(route);
	}
}
