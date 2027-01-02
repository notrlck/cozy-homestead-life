package dev.cozyhomestead.pet.hamster;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.HomesteadTags;
import dev.cozyhomestead.pet.PetBonds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Tameable Hamster entity with coat variants, hunger, happiness, and enclosure bond.
 */
public class HamsterEntity extends TamableAnimal {
	private static final EntityDataAccessor<Integer> DATA_VARIANT =
			SynchedEntityData.defineId(HamsterEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_HUNGER =
			SynchedEntityData.defineId(HamsterEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_HAPPINESS =
			SynchedEntityData.defineId(HamsterEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_ENCLOSURE_BOND =
			SynchedEntityData.defineId(HamsterEntity.class, EntityDataSerializers.INT);

	private static final EntityDataAccessor<Boolean> DATA_RUNNING =
			SynchedEntityData.defineId(HamsterEntity.class, EntityDataSerializers.BOOLEAN);

	public HamsterEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
		super(entityType, level);
		if (!level.isClientSide()) {
			this.setVariant(HamsterVariant.random(this.random));
		}
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.30);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_VARIANT, HamsterVariant.GOLDEN.id());
		builder.define(DATA_HUNGER, 85);
		builder.define(DATA_HAPPINESS, 80);
		builder.define(DATA_ENCLOSURE_BOND, 20);
		builder.define(DATA_RUNNING, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.35));
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, this::isFood, false));
		this.goalSelector.addGoal(3, new SleepInCageGoal(this));
		this.goalSelector.addGoal(4, new SeekHamsterWheelGoal(this));
		this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.05, 6.0f, 2.0f));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide()) {
			PetBonds.tick(this);
		}
		if (!level().isClientSide() && this.isAlive() && this.tickCount > 0 && this.tickCount % 700 == 0) {
			setHunger(getHunger() - 1);
			if (getHunger() < 35) {
				setHappiness(getHappiness() - 2);
			} else {
				setHappiness(getHappiness() - 1);
			}
		}
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(HomesteadTags.Items.HAMSTER_FOOD)
				|| stack.is(HomesteadItems.HAMSTER_SEED_MIX)
				|| stack.is(HomesteadItems.VEGGIE_TREATS)
				|| stack.is(HomesteadItems.ARTISAN_PET_TREATS);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		// Carry Pouch and Pet Journal handle interaction themselves via Item.interactLivingEntity
		if (stack.is(HomesteadItems.CARRY_POUCH) || stack.is(HomesteadItems.PET_JOURNAL)) {
			return InteractionResult.PASS;
		}

		if (isFood(stack)) {
			if (!level().isClientSide()) {
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				if (!isTame()) {
					if (this.random.nextInt(2) == 0) {
						this.tame(player);
						this.navigation.stop();
						this.level().broadcastEntityEvent(this, (byte) 7);
						player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster.tamed"));
						if (player instanceof ServerPlayer serverPlayer) {
							HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.HAMSTER_FIRST_TAME);
						}
					} else {
						this.level().broadcastEntityEvent(this, (byte) 6);
					}
				} else {
					boolean veggie = stack.is(HomesteadItems.VEGGIE_TREATS) || stack.is(HomesteadItems.ARTISAN_PET_TREATS);
					setHunger(getHunger() + (veggie ? 30 : 22));
					setHappiness(getHappiness() + (veggie ? 18 : 10));
					setEnclosureBond(getEnclosureBond() + (veggie ? 6 : 3));
					this.heal(2.0f);
					if (level() instanceof ServerLevel serverLevel) {
						serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + 0.35, getZ(), 4, 0.2, 0.15, 0.2, 0.02);
					}
					playSound(SoundEvents.GENERIC_EAT.value(), 0.5f, 1.5f);
				}
			}
			return InteractionResult.SUCCESS;
		}

		if (isTame() && isOwnedBy(player) && stack.isEmpty()) {
			if (!level().isClientSide()) {
				setOrderedToSit(!isOrderedToSit());
				this.jumping = false;
				this.navigation.stop();
				player.sendOverlayMessage(Component.translatable(
						isOrderedToSit() ? "message.cozyhomestead.hamster.sit" : "message.cozyhomestead.hamster.follow",
						getDisplayName()
				));
			}
			return InteractionResult.SUCCESS;
		}

		return super.mobInteract(player, hand);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		HamsterEntity baby = HomesteadEntities.HAMSTER.create(level, EntitySpawnReason.BREEDING);
		if (baby != null) {
			HamsterVariant chosen = (partner instanceof HamsterEntity other && this.random.nextBoolean())
					? other.getVariant()
					: this.getVariant();
			baby.setVariant(chosen);
			if (this.isTame() && this.getOwnerReference() != null) {
				baby.setOwnerReference(this.getOwnerReference());
				baby.setTame(true, true);
			}
		}
		return baby;
	}

	public HamsterVariant getVariant() {
		return HamsterVariant.byId(this.entityData.get(DATA_VARIANT));
	}

	public void setVariant(HamsterVariant variant) {
		this.entityData.set(DATA_VARIANT, variant.id());
	}

	public int getHunger() {
		return this.entityData.get(DATA_HUNGER);
	}

	public void setHunger(int hunger) {
		this.entityData.set(DATA_HUNGER, Mth.clamp(hunger, 0, 100));
	}

	public int getHappiness() {
		return this.entityData.get(DATA_HAPPINESS);
	}

	public void setHappiness(int happiness) {
		this.entityData.set(DATA_HAPPINESS, Mth.clamp(happiness, 0, 100));
	}

	public int getEnclosureBond() {
		return this.entityData.get(DATA_ENCLOSURE_BOND);
	}

	public void setEnclosureBond(int bond) {
		this.entityData.set(DATA_ENCLOSURE_BOND, Mth.clamp(bond, 0, 100));
	}

	/** Whether the hamster is currently running inside a wheel. */
	public boolean isRunningInWheel() {
		return this.entityData.get(DATA_RUNNING);
	}

	/** Hamsters turn in for the night, in their cage or wherever they were told to stay. */
	public static boolean isBedtime(Level level) {
		long timeOfDay = Math.floorMod(level.getDefaultClockTime(), 24000L);
		return timeOfDay >= 12500L && timeOfDay < 23500L;
	}

	/** Recreates a stored hamster in the world. */
	public static @Nullable HamsterEntity release(ServerLevel level, HamsterState state, Vec3 position) {
		HamsterEntity hamster = HomesteadEntities.HAMSTER.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
		if (hamster != null) {
			hamster.setPos(position);
			hamster.applyState(state);
			level.addFreshEntity(hamster);
		}
		return hamster;
	}

	public void recordWheelExercise() {
		setHappiness(getHappiness() + 14);
		setEnclosureBond(getEnclosureBond() + 4);
		setHunger(getHunger() - 2);
		if (level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.35, getZ(), 3, 0.2, 0.15, 0.2, 0.02);
		}
	}

	public HamsterState toState() {
		String name = hasCustomName() && getCustomName() != null ? getCustomName().getString() : "";
		String ownerStr = "";
		EntityReference<?> ref = getOwnerReference();
		if (ref != null) {
			ownerStr = ref.getUUID().toString();
		}
		return new HamsterState(name, getVariant(), getHunger(), getHappiness(), getEnclosureBond(), ownerStr, PetBonds.adoptedDay(this));
	}

	public void applyState(HamsterState state) {
		setVariant(state.variant());
		setHunger(state.hunger());
		setHappiness(state.happiness());
		setEnclosureBond(state.enclosureBond());
		if (state.adoptedDay() != PetBonds.UNKNOWN_DAY) {
			setAttached(HomesteadAttachments.ADOPTED_DAY, state.adoptedDay());
		}
		if (!state.customName().isEmpty()) {
			setCustomName(Component.literal(state.customName()));
		}
		if (!state.ownerUuid().isEmpty()) {
			try {
				UUID uuid = UUID.fromString(state.ownerUuid());
				setOwnerReference(EntityReference.of(uuid));
				setTame(true, false);
			} catch (IllegalArgumentException ignored) {
			}
		}
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("hamster_variant", getVariant().getSerializedName());
		output.putInt("hunger", getHunger());
		output.putInt("happiness", getHappiness());
		output.putInt("enclosure_bond", getEnclosureBond());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		String variantName = input.getStringOr("hamster_variant", "golden");
		for (HamsterVariant variant : HamsterVariant.values()) {
			if (variant.getSerializedName().equals(variantName)) {
				setVariant(variant);
				break;
			}
		}
		setHunger(input.getIntOr("hunger", 85));
		setHappiness(input.getIntOr("happiness", 80));
		setEnclosureBond(input.getIntOr("enclosure_bond", 20));
	}

	/** At night, a tame hamster climbs into a free cage with bedding. The cage lets it out again in the morning. */
	private static final class SleepInCageGoal extends Goal {
		private static final int SCAN_INTERVAL = 60;
		private static final int RANGE = 12;

		private final HamsterEntity hamster;
		private @Nullable BlockPos cagePos;
		private int cooldownTicks;
		private int walkTicks;

		private SleepInCageGoal(HamsterEntity hamster) {
			this.hamster = hamster;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (cooldownTicks > 0) {
				cooldownTicks--;
				return false;
			}
			cooldownTicks = SCAN_INTERVAL;
			if (!hamster.isTame() || hamster.isBaby() || hamster.isLeashed() || hamster.isOrderedToSit() || !isBedtime(hamster.level())) {
				return false;
			}
			cagePos = BlockPos.findClosestMatch(hamster.blockPosition(), RANGE, 2, this::isFreeCage).orElse(null);
			return cagePos != null;
		}

		@Override
		public boolean canContinueToUse() {
			return cagePos != null && walkTicks < 400 && !hamster.isOrderedToSit() && isFreeCage(cagePos);
		}

		@Override
		public void start() {
			walkTicks = 0;
			walkToCage();
		}

		@Override
		public void tick() {
			if (cagePos == null) {
				return;
			}
			walkTicks++;
			if (hamster.blockPosition().distSqr(cagePos) <= 2.25) {
				if (hamster.level().getBlockEntity(cagePos) instanceof HamsterCageBlockEntity cage) {
					cage.admitForTheNight(hamster.toState());
					hamster.playSound(SoundEvents.WOOL_PLACE, 0.5f, 1.3f);
					hamster.discard();
				}
				cagePos = null;
			} else if (hamster.getNavigation().isDone()) {
				walkToCage();
			}
		}

		@Override
		public void stop() {
			cagePos = null;
			cooldownTicks = SCAN_INTERVAL;
		}

		private void walkToCage() {
			if (cagePos != null) {
				hamster.getNavigation().moveTo(cagePos.getX() + 0.5, cagePos.getY() + 0.2, cagePos.getZ() + 0.5, 1.0);
			}
		}

		private boolean isFreeCage(BlockPos pos) {
			return hamster.level().getBlockEntity(pos) instanceof HamsterCageBlockEntity cage && !cage.isOccupied() && cage.getBeddingLevel() > 0;
		}
	}

	private static final class SeekHamsterWheelGoal extends Goal {
		private final HamsterEntity hamster;
		private @Nullable BlockPos wheelPos;
		private int exerciseTicks;
		private int cooldownTicks;
		private @Nullable Vec3 entryPoint;

		private SeekHamsterWheelGoal(HamsterEntity hamster) {
			this.hamster = hamster;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (hamster.isOrderedToSit()) {
				return false;
			}
			if (cooldownTicks > 0) {
				cooldownTicks--;
				return false;
			}
			if (hamster.getHappiness() > 92 && hamster.getRandom().nextInt(40) != 0) {
				return false;
			}
			wheelPos = findNearestWheel(hamster.level(), hamster.blockPosition(), 10);
			return wheelPos != null;
		}

		@Override
		public boolean canContinueToUse() {
			return wheelPos != null
					&& !hamster.isOrderedToSit()
					&& exerciseTicks < 80
					&& hamster.level().getBlockEntity(wheelPos) instanceof HamsterWheelBlockEntity;
		}

		@Override
		public void start() {
			exerciseTicks = 0;
			if (wheelPos != null) {
				hamster.getNavigation().moveTo(wheelPos.getX() + 0.5, wheelPos.getY() + 0.2, wheelPos.getZ() + 0.5, 1.0);
			}
		}

		@Override
		public void tick() {
			if (wheelPos == null) {
				return;
			}
			if (entryPoint != null || hamster.blockPosition().distSqr(wheelPos) <= 2.25) {
				hamster.getNavigation().stop();
				runInside(wheelPos);
				exerciseTicks++;
				if (hamster.level().getBlockEntity(wheelPos) instanceof HamsterWheelBlockEntity wheel) {
					wheel.activateSpin(25);
				}
				if (exerciseTicks == 80) {
					hamster.recordWheelExercise();
				}
			} else if (hamster.getNavigation().isDone()) {
				hamster.getNavigation().moveTo(wheelPos.getX() + 0.5, wheelPos.getY() + 0.2, wheelPos.getZ() + 0.5, 1.0);
			}
		}

		@Override
		public void stop() {
			if (entryPoint != null) {
				hamster.setPos(entryPoint);
				entryPoint = null;
			}
			hamster.entityData.set(DATA_RUNNING, false);
			wheelPos = null;
			exerciseTicks = 0;
			cooldownTicks = 200;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		/** Holds the hamster at the bottom of the wheel, facing along its turning direction. */
		private void runInside(BlockPos pos) {
			if (entryPoint == null) {
				entryPoint = hamster.position();
			}
			hamster.setPos(pos.getX() + 0.53, pos.getY() + 0.07, pos.getZ() + 0.5);
			hamster.setDeltaMovement(Vec3.ZERO);
			hamster.setYRot(0.0f);
			hamster.setYBodyRot(0.0f);
			hamster.setYHeadRot(0.0f);
			hamster.entityData.set(DATA_RUNNING, true);
		}

		private static @Nullable BlockPos findNearestWheel(Level level, BlockPos origin, int radius) {
			BlockPos closest = null;
			double bestDistSq = Double.MAX_VALUE;
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -2, -radius), origin.offset(radius, 2, radius))) {
				if (level.getBlockEntity(pos) instanceof HamsterWheelBlockEntity) {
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
