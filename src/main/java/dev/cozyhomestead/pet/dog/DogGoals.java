package dev.cozyhomestead.pet.dog;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.pet.cat.CatBedBlock;
import dev.cozyhomestead.pet.cat.CatBeds;
import dev.cozyhomestead.pet.cat.CatBowlBlockEntity;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

/** What dogs do on their own: eat, drink, sleep in a Pet Bed, and fetch. */
public final class DogGoals {
	private DogGoals() {
	}

	private abstract static class UseBlockGoal extends MoveToBlockGoal {
		private static final int RANGE = 12;
		protected final Wolf dog;
		protected int ticksThere;

		private UseBlockGoal(Wolf dog) {
			super(dog, 1.0, RANGE, 2);
			this.dog = dog;
		}

		protected abstract boolean wantsTo();

		private boolean isFree() {
			return dog.isTame() && !dog.isOrderedToSit() && !dog.isLeashed() && dog.getTarget() == null;
		}

		@Override
		public boolean canUse() {
			return isFree() && wantsTo() && super.canUse();
		}

		@Override
		public boolean canContinueToUse() {
			return isFree() && wantsTo() && super.canContinueToUse();
		}

		@Override
		protected int nextStartTick(PathfinderMob mob) {
			return reducedTickDelay(60 + mob.getRandom().nextInt(60));
		}

		@Override
		public void start() {
			super.start();
			ticksThere = 0;
		}

		/** Dogs walk up to the block itself; it is low enough to step on. */
		@Override
		protected BlockPos getMoveToTarget() {
			return blockPos;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			super.tick();
			if (isReachedTarget()) {
				ticksThere++;
			}
		}
	}

	/** Eats or drinks from a Pet Bowl, or drinks at a Pet Water Fountain. */
	public static final class EatAndDrinkGoal extends UseBlockGoal {
		private static final int MEAL_TICKS = 40;

		public EatAndDrinkGoal(Wolf dog) {
			super(dog);
		}

		@Override
		protected boolean wantsTo() {
			DogCareState state = DogCare.get(dog);
			return ticksThere < MEAL_TICKS && (state.isHungry() || state.isThirsty());
		}

		@Override
		public boolean canUse() {
			ticksThere = 0;
			return super.canUse();
		}

		@Override
		protected boolean isValidTarget(LevelReader level, BlockPos pos) {
			DogCareState state = DogCare.get(dog);
			if (level.getBlockEntity(pos) instanceof CatBowlBlockEntity bowl) {
				return state.isHungry() && bowl.hasFood() || state.isThirsty() && bowl.hasWater();
			}
			return state.isThirsty() && level.getBlockState(pos).is(HomesteadBlocks.CAT_WATER_FOUNTAIN);
		}

		@Override
		public double acceptedDistance() {
			return 1.7;
		}

		@Override
		public void tick() {
			super.tick();
			dog.getLookControl().setLookAt(Vec3.atCenterOf(blockPos));
			if (ticksThere != MEAL_TICKS) {
				return;
			}
			if (dog.level().getBlockEntity(blockPos) instanceof CatBowlBlockEntity bowl && bowl.hasFood()) {
				DogCare.onFedFromBowl(dog, bowl.consumeServing());
			} else {
				if (dog.level().getBlockEntity(blockPos) instanceof CatBowlBlockEntity bowl) {
					bowl.consumeServing();
				}
				DogCare.onDrank(dog);
			}
		}
	}

	/** Spends the night in a Pet Bed that no cat has claimed. */
	public static final class SleepInBedGoal extends UseBlockGoal {
		private static final double OWNER_RANGE = 16.0;
		private static final int RESTED_TICKS = 200;

		public SleepInBedGoal(Wolf dog) {
			super(dog);
		}

		@Override
		protected boolean wantsTo() {
			LivingEntity owner = dog.getOwner();
			return HamsterEntity.isBedtime(dog.level()) && (owner == null || owner.distanceToSqr(dog) < OWNER_RANGE * OWNER_RANGE);
		}

		@Override
		public boolean canContinueToUse() {
			// Unlike the base goal, stay all night
			return wantsTo() && !dog.isOrderedToSit() && dog.getTarget() == null && isValidTarget(dog.level(), blockPos)
					&& (isReachedTarget() || tryTicks <= 1200);
		}

		@Override
		protected boolean isValidTarget(LevelReader level, BlockPos pos) {
			return level.getBlockState(pos).getBlock() instanceof CatBedBlock
					&& CatBeds.occupant(dog.level(), pos) == null
					&& dog.level().getEntitiesOfClass(TamableAnimal.class, new AABB(pos), other -> other != dog).isEmpty();
		}

		@Override
		public double acceptedDistance() {
			return 0.9;
		}

		@Override
		public void tick() {
			super.tick();
			if (isReachedTarget()) {
				dog.getNavigation().stop();
				dog.setInSittingPose(true);
				if (ticksThere == RESTED_TICKS) {
					DogCare.onRested(dog);
				}
			}
		}

		@Override
		public void stop() {
			super.stop();
			dog.setInSittingPose(dog.isOrderedToSit());
		}
	}

	/** Runs after a thrown Fetch Ball and brings it back to the owner. */
	public static final class FetchGoal extends Goal {
		private static final double BALL_RANGE = 24.0;
		/** A ball lying this close to the owner has been dropped or already brought back. */
		private static final double HANDED_OVER = 3.0;
		private static final int GIVE_UP_TICKS = 400;
		private static final double SPEED = 1.3;

		private final Wolf dog;
		private @Nullable ItemEntity ball;
		private boolean carrying;
		private int ticks;

		public FetchGoal(Wolf dog) {
			this.dog = dog;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		private @Nullable Player owner() {
			return dog.getOwner() instanceof Player player && !player.isSpectator() && player.level() == dog.level() ? player : null;
		}

		@Override
		public boolean canUse() {
			Player owner = owner();
			if (owner == null || dog.isOrderedToSit() || dog.isLeashed() || dog.getTarget() != null || dog.getRandom().nextInt(3) != 0) {
				return false;
			}
			ball = dog.level().getEntitiesOfClass(ItemEntity.class, dog.getBoundingBox().inflate(BALL_RANGE),
							item -> item.getItem().is(HomesteadItems.FETCH_BALL) && !item.isNoGravity()
									&& (item.onGround() || item.isInWater())
									&& item.distanceToSqr(owner) > HANDED_OVER * HANDED_OVER).stream()
					.min(Comparator.comparingDouble(dog::distanceToSqr)).orElse(null);
			return ball != null;
		}

		@Override
		public boolean canContinueToUse() {
			// Without gravity and not carried by this dog means another dog was faster
			return ball != null && ball.isAlive() && owner() != null && !dog.isOrderedToSit() && ticks < GIVE_UP_TICKS
					&& (carrying || !ball.isNoGravity());
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			ticks = 0;
			carrying = false;
		}

		@Override
		public void tick() {
			Player owner = owner();
			if (ball == null || owner == null) {
				return;
			}
			ticks++;
			dog.getLookControl().setLookAt(carrying ? owner : ball);
			if (ticks % 5 == 1) {
				dog.getNavigation().moveTo(carrying ? owner : ball, SPEED);
			}
			if (!carrying) {
				if (dog.distanceToSqr(ball) < 2.5) {
					carrying = true;
					ball.setNoGravity(true);
					dog.getNavigation().moveTo(owner, SPEED);
				}
				return;
			}
			if (dog.distanceToSqr(owner) < 5.0) {
				ItemEntity returned = ball;
				release();
				// A little toss, so that it lands within the owner's reach
				returned.setDeltaMovement(owner.position().subtract(returned.position()).multiply(0.15, 0.0, 0.15).add(0.0, 0.15, 0.0));
				if (owner instanceof ServerPlayer player) {
					DogCare.onFetched(dog, player);
					HomesteadAdvancements.grant(player, HomesteadAdvancements.DOG_FIRST_FETCH);
				}
				return;
			}
			Vec3 mouth = dog.position().add(Vec3.directionFromRotation(0.0f, dog.getYHeadRot()).scale(0.75))
					.add(0.0, dog.getBbHeight() * 0.45, 0.0);
			ball.setPos(mouth);
			ball.setDeltaMovement(Vec3.ZERO);
			ball.setPickUpDelay(10);
			ball.needsSync = true;
		}

		private void release() {
			if (carrying && ball != null) {
				ball.setNoGravity(false);
				ball.setNoPickUpDelay();
			}
			ball = null;
			carrying = false;
		}

		@Override
		public void stop() {
			release();
			dog.getNavigation().stop();
		}
	}
}
