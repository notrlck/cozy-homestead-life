package dev.cozyhomestead.pet.cat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Modular AI goals that let cats seek bowls when hungry, litter boxes when dirty,
 * and scratching posts / beds to restore happiness and reduce stray wandering.
 */
public final class CatCareGoals {
	private CatCareGoals() {
	}

	public static final class SeekCatBowlGoal extends Goal {
		private final Cat cat;
		private @Nullable BlockPos targetPos;
		private int cooldownTicks;

		public SeekCatBowlGoal(Cat cat) {
			this.cat = cat;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (cat.isOrderedToSit() || cat.isLeashed()) {
				return false;
			}
			if (cooldownTicks > 0) {
				cooldownTicks--;
				return false;
			}
			if (!CatCareHelper.getState(cat).isHungry()) {
				return false;
			}
			targetPos = findNearestBowl(cat.level(), cat.blockPosition(), 12);
			return targetPos != null;
		}

		@Override
		public boolean canContinueToUse() {
			return targetPos != null
					&& !cat.isOrderedToSit()
					&& cat.level().getBlockEntity(targetPos) instanceof CatBowlBlockEntity bowl
					&& !bowl.isEmpty()
					&& cat.blockPosition().distSqr(targetPos) <= 16 * 16;
		}

		@Override
		public void start() {
			if (targetPos != null) {
				cat.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5, 1.05);
			}
		}

		@Override
		public void tick() {
			if (targetPos == null) {
				return;
			}
			cat.getLookControl().setLookAt(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5);
			if (cat.blockPosition().distSqr(targetPos) <= 2.25) {
				cat.getNavigation().stop();
				if (cat.level().getBlockEntity(targetPos) instanceof CatBowlBlockEntity bowl) {
					CatBowlBlock.FoodType food = bowl.consumeServing();
					CatCareHelper.onFedFromBowl(cat, food);
				}
				targetPos = null;
				cooldownTicks = 120;
			} else if (cat.getNavigation().isDone()) {
				cat.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5, 1.05);
			}
		}

		@Override
		public void stop() {
			targetPos = null;
			cooldownTicks = 80;
		}

		private static @Nullable BlockPos findNearestBowl(Level level, BlockPos origin, int radius) {
			BlockPos closest = null;
			double bestDistSq = Double.MAX_VALUE;
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
				if (level.getBlockEntity(pos) instanceof CatBowlBlockEntity bowl && !bowl.isEmpty()) {
					double distSq = origin.distSqr(pos);
					if (distSq < bestDistSq) {
						bestDistSq = distSq;
						closest = pos.immutable();
					}
				}
			}
			return closest;
		}
	}

	public static final class SeekLitterBoxGoal extends Goal {
		private final Cat cat;
		private @Nullable BlockPos targetPos;
		private int cooldownTicks;

		public SeekLitterBoxGoal(Cat cat) {
			this.cat = cat;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (cat.isOrderedToSit() || cat.isLeashed()) {
				return false;
			}
			if (cooldownTicks > 0) {
				cooldownTicks--;
				return false;
			}
			if (!CatCareHelper.getState(cat).needsLitter()) {
				return false;
			}
			targetPos = findNearestLitterBox(cat.level(), cat.blockPosition(), 12);
			return targetPos != null;
		}

		@Override
		public boolean canContinueToUse() {
			return targetPos != null
					&& !cat.isOrderedToSit()
					&& cat.level().getBlockEntity(targetPos) instanceof LitterBoxBlockEntity box
					&& box.isUsableByCat();
		}

		@Override
		public void start() {
			if (targetPos != null) {
				cat.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5, 1.0);
			}
		}

		@Override
		public void tick() {
			if (targetPos == null) {
				return;
			}
			if (cat.blockPosition().distSqr(targetPos) <= 2.25) {
				cat.getNavigation().stop();
				if (cat.level().getBlockEntity(targetPos) instanceof LitterBoxBlockEntity box && box.recordCatUse()) {
					CatCareHelper.onUsedLitterBox(cat);
				}
				targetPos = null;
				cooldownTicks = 200;
			} else if (cat.getNavigation().isDone()) {
				cat.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5, 1.0);
			}
		}

		@Override
		public void stop() {
			targetPos = null;
			cooldownTicks = 120;
		}

		private static @Nullable BlockPos findNearestLitterBox(Level level, BlockPos origin, int radius) {
			BlockPos closest = null;
			double bestDistSq = Double.MAX_VALUE;
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
				if (level.getBlockEntity(pos) instanceof LitterBoxBlockEntity box && box.isUsableByCat()) {
					double distSq = origin.distSqr(pos);
					if (distSq < bestDistSq) {
						bestDistSq = distSq;
						closest = pos.immutable();
					}
				}
			}
			return closest;
		}
	}

	public static final class SeekCatFurnitureGoal extends Goal {
		private final Cat cat;
		private @Nullable BlockPos targetPos;
		private boolean isScratchingPost;
		private int useTicks;
		private int cooldownTicks;

		public SeekCatFurnitureGoal(Cat cat) {
			this.cat = cat;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (cat.isOrderedToSit() || cat.isLeashed()) {
				return false;
			}
			if (cooldownTicks > 0) {
				cooldownTicks--;
				return false;
			}
			if (!CatCareHelper.getState(cat).wantsFurniture() && cat.getRandom().nextInt(60) != 0) {
				return false;
			}
			targetPos = findNearestFurniture(cat.level(), cat.blockPosition(), 14);
			if (targetPos != null && cat.level().getBlockState(targetPos).getBlock() instanceof CatFurnitureBlock furniture) {
				isScratchingPost = furniture.isScratchingPost();
				return true;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return targetPos != null
					&& !cat.isOrderedToSit()
					&& useTicks < 60
					&& cat.level().getBlockState(targetPos).getBlock() instanceof CatFurnitureBlock;
		}

		@Override
		public void start() {
			useTicks = 0;
			if (targetPos != null) {
				cat.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5, 0.95);
			}
		}

		@Override
		public void tick() {
			if (targetPos == null) {
				return;
			}
			cat.getLookControl().setLookAt(targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5);
			if (cat.blockPosition().distSqr(targetPos) <= 2.5) {
				cat.getNavigation().stop();
				useTicks++;
				if (useTicks == 60) {
					CatCareHelper.onUsedFurniture(cat, isScratchingPost);
				}
			} else if (cat.getNavigation().isDone()) {
				cat.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5, 0.95);
			}
		}

		@Override
		public void stop() {
			targetPos = null;
			useTicks = 0;
			cooldownTicks = 240;
		}

		private static @Nullable BlockPos findNearestFurniture(Level level, BlockPos origin, int radius) {
			BlockPos closest = null;
			double bestDistSq = Double.MAX_VALUE;
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
				BlockState state = level.getBlockState(pos);
				if (state.getBlock() instanceof CatFurnitureBlock) {
					double distSq = origin.distSqr(pos);
					if (distSq < bestDistSq) {
						bestDistSq = distSq;
						closest = pos.immutable();
					}
				}
			}
			return closest;
		}
	}
}
