package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

/**
 * Modular AI goals that let cats walk to bowls, water, litter boxes, and furniture and visibly use them.
 */
public final class CatCareGoals {
	private CatCareGoals() {
	}

	/** Walks to a block, takes position at it, performs a timed {@link CatAction}, then applies the result. */
	private abstract static class UseBlockGoal extends Goal {
		/** Area scans are costly, so a cat that found nothing waits before looking again. */
		private static final int FAILED_SCAN_COOLDOWN = 60;
		private static final int GIVE_UP_TICKS = 400;
		private static final double REACH_SQR = 2.25;
		/** Stand distance for actions performed on top of the block. */
		protected static final double ON_TOP = 0.0;

		protected final Cat cat;
		protected @Nullable BlockPos target;
		private final int range;
		private final int restTicks;
		private int walkTicks;
		private int useTicks;
		private int cooldownTicks;

		protected UseBlockGoal(Cat cat, int range, int restTicks) {
			this.cat = cat;
			this.range = range;
			this.restTicks = restTicks;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		protected abstract boolean wantsToUse();

		protected abstract boolean isUsable(BlockPos pos);

		protected abstract int duration();

		protected abstract CatAction actionAt(int tick);

		protected abstract double standDistance();

		protected abstract void finish(BlockPos pos);

		/** Sounds and particles while using the block. */
		protected void effects(BlockPos pos, int tick) {
		}

		protected @Nullable BlockPos findTarget() {
			return BlockPos.findClosestMatch(cat.blockPosition(), range, 3, this::isUsable).orElse(null);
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
			if (!wantsToUse()) {
				return false;
			}
			target = findTarget();
			if (target == null) {
				cooldownTicks = FAILED_SCAN_COOLDOWN;
			}
			return target != null;
		}

		@Override
		public boolean canContinueToUse() {
			return target != null && !cat.isOrderedToSit() && !cat.isLeashed() && walkTicks < GIVE_UP_TICKS && isUsable(target);
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			walkTicks = 0;
			useTicks = 0;
			walkToTarget();
		}

		@Override
		public void tick() {
			if (target == null) {
				return;
			}
			if (useTicks == 0 && cat.blockPosition().distSqr(target) > REACH_SQR) {
				walkTicks++;
				cat.getLookControl().setLookAt(Vec3.atCenterOf(target));
				if (cat.getNavigation().isDone()) {
					walkToTarget();
				}
				return;
			}
			cat.getNavigation().stop();
			CatAction action = actionAt(useTicks);
			takePosition(target, action);
			cat.setAttached(HomesteadAttachments.CAT_ACTION, action);
			useTicks++;
			effects(target, useTicks);
			if (useTicks >= duration()) {
				finish(target);
				target = null;
			}
		}

		@Override
		public void stop() {
			target = null;
			cooldownTicks = restTicks;
			cat.setAttached(HomesteadAttachments.CAT_ACTION, CatAction.NONE);
		}

		private void walkToTarget() {
			if (target != null) {
				cat.getNavigation().moveTo(target.getX() + 0.5, target.getY() + 0.2, target.getZ() + 0.5, 1.0);
			}
		}

		/** Eases the cat onto the block, or to a fixed distance facing it. */
		private void takePosition(BlockPos pos, CatAction action) {
			Vec3 center = Vec3.atBottomCenterOf(pos);
			Vec3 offset = cat.position().subtract(center).multiply(1.0, 0.0, 1.0);
			Vec3 away = offset.lengthSqr() < 1.0e-4 ? new Vec3(0.0, 0.0, 1.0) : offset.normalize();
			if (standDistance() == ON_TOP) {
				double top = cat.level().getBlockState(pos).getCollisionShape(cat.level(), pos).max(Direction.Axis.Y);
				glideTo(new Vec3(center.x, pos.getY() + Math.max(0.0, top), center.z));
				return;
			}
			if (action != CatAction.PLAY) {
				Vec3 spot = center.add(away.scale(standDistance()));
				glideTo(new Vec3(spot.x, cat.getY(), spot.z));
			}
			float yaw = (float) (Mth.atan2(-away.z, -away.x) * Mth.RAD_TO_DEG) - 90.0f;
			cat.setYRot(yaw);
			cat.setYBodyRot(yaw);
			cat.setYHeadRot(yaw);
		}

		private void glideTo(Vec3 spot) {
			cat.setPos(cat.position().lerp(spot, 0.3));
			cat.setDeltaMovement(Vec3.ZERO);
		}

		protected void playSound(SoundEvent sound, float volume, float pitch) {
			cat.playSound(sound, volume, pitch + cat.getRandom().nextFloat() * 0.2f);
		}

		protected void crumbs(BlockPos pos, Block block, double height) {
			if (cat.level() instanceof ServerLevel level) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState()),
						pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5, 4, 0.2, 0.05, 0.2, 0.05);
			}
		}
	}

	public static final class SeekWaterGoal extends UseBlockGoal {
		public SeekWaterGoal(Cat cat) {
			super(cat, 12, 80);
		}

		@Override
		protected boolean wantsToUse() {
			return CatCareHelper.getState(cat).isThirsty();
		}

		@Override
		protected boolean isUsable(BlockPos pos) {
			return cat.level().getBlockState(pos).is(HomesteadBlocks.CAT_WATER_FOUNTAIN)
					|| (cat.level().getBlockEntity(pos) instanceof CatBowlBlockEntity bowl && bowl.hasWater());
		}

		@Override
		protected int duration() {
			return 50;
		}

		@Override
		protected CatAction actionAt(int tick) {
			return CatAction.DRINK;
		}

		@Override
		protected double standDistance() {
			return 0.75;
		}

		@Override
		protected void effects(BlockPos pos, int tick) {
			if (tick % 12 == 0) {
				playSound(SoundEvents.GENERIC_DRINK.value(), 0.25f, 1.5f);
				if (cat.level() instanceof ServerLevel level) {
					level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5, 3, 0.1, 0.02, 0.1, 0.0);
				}
			}
		}

		@Override
		protected void finish(BlockPos pos) {
			if (cat.level().getBlockEntity(pos) instanceof CatBowlBlockEntity bowl) {
				bowl.consumeServing();
			}
			CatCareHelper.onDrank(cat);
		}
	}

	public static final class SeekCatBowlGoal extends UseBlockGoal {
		public SeekCatBowlGoal(Cat cat) {
			super(cat, 12, 120);
		}

		@Override
		protected boolean wantsToUse() {
			return CatCareHelper.getState(cat).isHungry();
		}

		@Override
		protected boolean isUsable(BlockPos pos) {
			return cat.level().getBlockEntity(pos) instanceof CatBowlBlockEntity bowl && bowl.hasFood();
		}

		@Override
		protected int duration() {
			return 60;
		}

		@Override
		protected CatAction actionAt(int tick) {
			return CatAction.EAT;
		}

		@Override
		protected double standDistance() {
			return 0.7;
		}

		@Override
		protected void effects(BlockPos pos, int tick) {
			if (tick % 10 == 0) {
				playSound(SoundEvents.GENERIC_EAT.value(), 0.3f, 1.4f);
			}
		}

		@Override
		protected void finish(BlockPos pos) {
			if (cat.level().getBlockEntity(pos) instanceof CatBowlBlockEntity bowl) {
				CatCareHelper.onFedFromBowl(cat, bowl.consumeServing());
			}
		}
	}

	/** Dig a hole, do the business, bury it. */
	public static final class SeekLitterBoxGoal extends UseBlockGoal {
		private static final int DIG_TICKS = 35;
		private static final int POOP_TICKS = 45;
		private static final int BURY_TICKS = 30;

		public SeekLitterBoxGoal(Cat cat) {
			super(cat, 12, 200);
		}

		@Override
		protected boolean wantsToUse() {
			return CatCareHelper.getState(cat).needsLitter();
		}

		@Override
		protected boolean isUsable(BlockPos pos) {
			return cat.level().getBlockEntity(pos) instanceof LitterBoxBlockEntity box && box.isUsableByCat();
		}

		@Override
		protected int duration() {
			return DIG_TICKS + POOP_TICKS + BURY_TICKS;
		}

		@Override
		protected CatAction actionAt(int tick) {
			return tick >= DIG_TICKS && tick < DIG_TICKS + POOP_TICKS ? CatAction.POOP : CatAction.DIG;
		}

		@Override
		protected double standDistance() {
			return ON_TOP;
		}

		@Override
		protected void effects(BlockPos pos, int tick) {
			if (actionAt(tick) == CatAction.DIG && tick % 6 == 0) {
				crumbs(pos, Blocks.SAND, 0.4);
				playSound(SoundEvents.SAND_HIT, 0.5f, 1.1f);
			}
		}

		@Override
		protected void finish(BlockPos pos) {
			if (cat.level().getBlockEntity(pos) instanceof LitterBoxBlockEntity box && box.recordCatUse()) {
				CatCareHelper.onUsedLitterBox(cat);
			}
		}
	}

	public static final class SeekCatFurnitureGoal extends UseBlockGoal {
		private static final int RANGE = 14;
		private static final int OWN_BED_RANGE = 20;
		/** How much likelier a bed is than a post or toy in winter. */
		private static final int WINTER_BED_WEIGHT = 4;

		private CatFurnitureBlock.Kind kind = CatFurnitureBlock.Kind.BED;

		public SeekCatFurnitureGoal(Cat cat) {
			super(cat, RANGE, 240);
		}

		@Override
		protected boolean wantsToUse() {
			boolean sleepy = HamsterEntity.isBedtime(cat.level()) && ownBedInRange() != null;
			return CatCareHelper.getState(cat).wantsFurniture() || cat.getRandom().nextInt(sleepy ? 10 : 60) == 0;
		}

		@Override
		protected boolean isUsable(BlockPos pos) {
			return cat.level().getBlockState(pos).getBlock() instanceof CatFurnitureBlock;
		}

		private @Nullable BlockPos ownBedInRange() {
			BlockPos bed = CatBeds.ownBed(cat);
			return bed != null && bed.closerThan(cat.blockPosition(), OWN_BED_RANGE) ? bed : null;
		}

		/**
		 * Picks a random piece in range, so cats alternate between beds, posts, and toys.
		 * A cat with its own bed ignores the others, and nobody takes a bed reserved for another cat.
		 */
		@Override
		protected @Nullable BlockPos findTarget() {
			BlockPos ownBed = ownBedInRange();
			if (ownBed != null && (HamsterEntity.isBedtime(cat.level()) || cat.getRandom().nextBoolean())) {
				kind = CatFurnitureBlock.Kind.BED;
				return ownBed;
			}
			Set<BlockPos> reserved = CatBeds.bedsOfOtherCats(cat);
			BlockPos chosen = null;
			int found = 0;
			boolean winter = Seasons.is(cat.level(), Season.WINTER);
			BlockPos origin = cat.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-RANGE, -3, -RANGE), origin.offset(RANGE, 3, RANGE))) {
				if (cat.level().getBlockState(pos).getBlock() instanceof CatFurnitureBlock furniture) {
					if (furniture.kind() == CatFurnitureBlock.Kind.BED && (ownBed != null || reserved.contains(pos))) {
						continue;
					}
					int weight = winter && furniture.kind() == CatFurnitureBlock.Kind.BED ? WINTER_BED_WEIGHT : 1;
					found += weight;
					if (cat.getRandom().nextInt(found) < weight) {
						chosen = pos.immutable();
						kind = furniture.kind();
					}
				}
			}
			return chosen;
		}

		@Override
		protected int duration() {
			return kind == CatFurnitureBlock.Kind.BED ? 300 : 80;
		}

		@Override
		protected CatAction actionAt(int tick) {
			return switch (kind) {
				case SCRATCHING_POST -> CatAction.SCRATCH;
				case TOY -> CatAction.PLAY;
				case BED -> CatAction.NONE;
			};
		}

		@Override
		protected double standDistance() {
			return kind == CatFurnitureBlock.Kind.BED ? ON_TOP : 0.8;
		}

		@Override
		protected void effects(BlockPos pos, int tick) {
			switch (kind) {
				case BED -> cat.setLying(true); // vanilla curled-up pose
				case TOY -> {
					if (tick % 20 == 0) {
						CatCareHelper.pounce(cat, Vec3.atBottomCenterOf(pos));
					}
				}
				case SCRATCHING_POST -> {
					if (tick % 8 == 0) {
						crumbs(pos, Blocks.HAY_BLOCK, 0.7);
						playSound(SoundEvents.WOOL_HIT, 0.5f, 1.3f);
					}
				}
			}
		}

		@Override
		protected void finish(BlockPos pos) {
			CatCareHelper.onUsedFurniture(cat, kind);
		}

		@Override
		public void stop() {
			super.stop();
			cat.setLying(false);
		}
	}

	private static boolean isSheltered(Cat cat, BlockPos pos) {
		return !cat.level().canSeeSky(pos);
	}

	/** An owner who walks away in the rain is still followed; nobody gets left behind. */
	private static boolean mayStayBehind(Cat cat) {
		return !cat.isOrderedToSit() && !cat.isLeashed()
				&& (!cat.isTame() || cat.getOwner() == null || cat.distanceToSqr(cat.getOwner()) < 100.0);
	}

	/** Runs for the nearest roof, or a leafy tree, when caught in the rain. */
	public static final class SeekShelterGoal extends Goal {
		private static final int RANGE = 10;
		private static final int SCAN_INTERVAL = 100;
		private static final int GIVE_UP_TICKS = 300;

		private final Cat cat;
		private @Nullable BlockPos shelter;
		private int cooldownTicks;
		private int walkTicks;

		public SeekShelterGoal(Cat cat) {
			this.cat = cat;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (cooldownTicks > 0) {
				cooldownTicks--;
				return false;
			}
			if (!cat.level().isRainingAt(cat.blockPosition()) || !mayStayBehind(cat)) {
				return false;
			}
			cooldownTicks = SCAN_INTERVAL;
			shelter = BlockPos.findClosestMatch(cat.blockPosition(), RANGE, 3, this::isDrySpot).map(BlockPos::immutable).orElse(null);
			return shelter != null;
		}

		private boolean isDrySpot(BlockPos pos) {
			return isSheltered(cat, pos)
					&& cat.level().getFluidState(pos).isEmpty()
					&& cat.level().getBlockState(pos).getCollisionShape(cat.level(), pos).isEmpty()
					&& cat.level().getBlockState(pos.below()).isFaceSturdy(cat.level(), pos.below(), Direction.UP);
		}

		@Override
		public void start() {
			walkTicks = 0;
			// Exact path: the default tolerance of one block would leave the cat standing just outside the roof
			cat.getNavigation().moveTo(cat.getNavigation().createPath(shelter, 0), 1.25);
		}

		@Override
		public boolean canContinueToUse() {
			return ++walkTicks < GIVE_UP_TICKS && !cat.getNavigation().isDone() && mayStayBehind(cat);
		}

		@Override
		public void stop() {
			cat.getNavigation().stop();
			cooldownTicks = SCAN_INTERVAL;
		}
	}

	/** Keeps a dry cat from wandering back out while it rains. Bowls, beds, and following still come first. */
	public static final class StayDryGoal extends Goal {
		private final Cat cat;

		public StayDryGoal(Cat cat) {
			this.cat = cat;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return cat.level().isRaining() && !cat.isInLove() && isSheltered(cat, cat.blockPosition()) && mayStayBehind(cat);
		}

		@Override
		public void start() {
			cat.getNavigation().stop();
		}
	}
}
