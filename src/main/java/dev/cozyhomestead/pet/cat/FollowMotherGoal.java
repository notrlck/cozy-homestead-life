package dev.cozyhomestead.pet.cat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.feline.Cat;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Optional;

/** Vanilla cats have no parent goal. A kitten trots after its happy mother, or its father if she is not around. */
public final class FollowMotherGoal extends Goal {
	private static final int SCAN_INTERVAL = 20;
	private static final int REPATH_INTERVAL = 10;
	private static final double NEAR_SQR = 9.0;
	private static final double FAR_SQR = 256.0;
	private static final int HAPPY = 50;

	private final Cat kitten;
	private @Nullable Cat parent;
	private int cooldownTicks;
	private int repathTicks;

	public FollowMotherGoal(Cat kitten) {
		this.kitten = kitten;
		this.setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		if (!kitten.isBaby() || cooldownTicks-- > 0) {
			return false;
		}
		cooldownTicks = SCAN_INTERVAL;
		if (kitten.isOrderedToSit() || kitten.isLeashed()) {
			return false;
		}
		CatFamily family = CatFamily.of(kitten);
		parent = find(family.mother());
		if (parent == null) {
			parent = find(family.father());
		}
		return parent != null && kitten.distanceToSqr(parent) > NEAR_SQR;
	}

	private @Nullable Cat find(Optional<CatFamily.Parent> recorded) {
		return recorded.isPresent() && kitten.level() instanceof ServerLevel level
				&& level.getEntity(recorded.get().cat().id()) instanceof Cat cat && isWorthFollowing(cat) ? cat : null;
	}

	private boolean isWorthFollowing(Cat cat) {
		return cat.isAlive() && cat.level() == kitten.level() && kitten.distanceToSqr(cat) <= FAR_SQR
				&& CatCareHelper.getState(cat).happiness() >= HAPPY;
	}

	@Override
	public boolean canContinueToUse() {
		return parent != null && kitten.isBaby() && !kitten.isOrderedToSit() && !kitten.isLeashed()
				&& isWorthFollowing(parent) && kitten.distanceToSqr(parent) > NEAR_SQR;
	}

	@Override
	public void start() {
		repathTicks = 0;
	}

	@Override
	public void tick() {
		if (parent != null && --repathTicks <= 0) {
			repathTicks = adjustedTickDelay(REPATH_INTERVAL);
			kitten.getNavigation().moveTo(parent, 1.1);
		}
	}

	@Override
	public void stop() {
		parent = null;
		kitten.getNavigation().stop();
	}
}
