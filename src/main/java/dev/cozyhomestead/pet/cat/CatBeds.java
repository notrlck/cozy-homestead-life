package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Gives each cat its own bed. The assignment is stored on the cat. */
public final class CatBeds {
	private static final double ASSIGN_RANGE = 16.0;
	/** Cats this close to a bed are checked for an assignment to it. */
	private static final double LOOKUP_RANGE = 48.0;

	private CatBeds() {
	}

	/** Passes the bed on to the player's next nearby cat, then back to "any cat". */
	public static void assignNext(ServerLevel level, BlockPos bed, Player player) {
		List<Cat> cats = level.getEntitiesOfClass(Cat.class, new AABB(bed).inflate(ASSIGN_RANGE), cat -> cat.isOwnedBy(player));
		if (cats.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_bed.no_cats"));
			return;
		}
		cats.sort(Comparator.comparing(Cat::getUUID));
		Cat current = occupant(level, bed);
		int next = cats.indexOf(current) + 1;
		for (Cat cat : catsAssignedTo(level, bed)) {
			cat.removeAttached(HomesteadAttachments.CAT_BED);
		}
		if (next >= cats.size()) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_bed.unassigned"));
			return;
		}
		Cat chosen = cats.get(next);
		chosen.setAttached(HomesteadAttachments.CAT_BED, GlobalPos.of(level.dimension(), bed.immutable()));
		level.sendParticles(ParticleTypes.HEART, chosen.getX(), chosen.getY() + 0.6, chosen.getZ(), 5, 0.25, 0.2, 0.25, 0.02);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_bed.assigned",
				chosen.getDisplayName(), Component.translatable(CatBreeds.translationKey(chosen))));
	}

	public static @Nullable Cat occupant(Level level, BlockPos bed) {
		List<Cat> cats = catsAssignedTo(level, bed);
		return cats.isEmpty() ? null : cats.getFirst();
	}

	private static List<Cat> catsAssignedTo(Level level, BlockPos bed) {
		return level.getEntitiesOfClass(Cat.class, new AABB(bed).inflate(LOOKUP_RANGE), cat -> bed.equals(ownBed(cat)));
	}

	/** The cat's own bed in this dimension. Forgets a bed that has been removed. */
	static @Nullable BlockPos ownBed(Cat cat) {
		GlobalPos assigned = cat.getAttached(HomesteadAttachments.CAT_BED);
		if (assigned == null || !assigned.dimension().equals(cat.level().dimension())) {
			return null;
		}
		BlockPos pos = assigned.pos();
		if (cat.level().isLoaded(pos) && !isBed(cat.level(), pos)) {
			cat.removeAttached(HomesteadAttachments.CAT_BED);
			return null;
		}
		return pos;
	}

	static Set<BlockPos> bedsOfOtherCats(Cat cat) {
		return cat.level().getEntitiesOfClass(Cat.class, cat.getBoundingBox().inflate(LOOKUP_RANGE), other -> other != cat).stream()
				.map(CatBeds::ownBed)
				.filter(pos -> pos != null)
				.collect(Collectors.toSet());
	}

	private static boolean isBed(Level level, BlockPos pos) {
		return level.getBlockState(pos).getBlock() instanceof CatFurnitureBlock furniture
				&& furniture.kind() == CatFurnitureBlock.Kind.BED;
	}
}
