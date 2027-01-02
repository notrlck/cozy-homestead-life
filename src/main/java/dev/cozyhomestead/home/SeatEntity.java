package dev.cozyhomestead.home;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.needs.PlayerNeeds;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Invisible helper the player rides while sitting on a {@link FurnitureBlock}. It is kept out of chunk saves here
 * rather than with {@code EntityType.Builder#noSave()}, because vanilla refuses to ride entity types marked that way.
 * Sitting on a {@link HomesteadBlocks#TOILET} relieves the player's Bathroom need after a short moment.
 */
public class SeatEntity extends Entity {
	private static final int TOILET_RELIEF_TICKS = 20;
	private int sitTicks;
	private boolean toiletRelieved;

	public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	static void sit(ServerLevel level, BlockPos pos, double height, Player player) {
		if (!level.getEntitiesOfClass(SeatEntity.class, new AABB(pos)).isEmpty()) {
			return;
		}
		SeatEntity seat = new SeatEntity(HomesteadEntities.SEAT, level);
		seat.snapTo(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5);
		level.addFreshEntity(seat);
		if (!player.startRiding(seat)) {
			seat.discard();
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (level() instanceof ServerLevel serverLevel) {
			BlockPos pos = blockPosition();
			if (getPassengers().isEmpty() || !(serverLevel.getBlockState(pos).getBlock() instanceof FurnitureBlock)) {
				ejectPassengers();
				discard();
				return;
			}
			if (!toiletRelieved
					&& serverLevel.getBlockState(pos).is(HomesteadBlocks.TOILET)
					&& getFirstPassenger() instanceof Player player) {
				sitTicks++;
				if (sitTicks >= TOILET_RELIEF_TICKS) {
					toiletRelieved = true;
					PlayerNeedsManager.adjust(player, 0, PlayerNeeds.MAX, -2);
					serverLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.6f, 1.2f);
					serverLevel.sendParticles(ParticleTypes.SPLASH,
							pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 10, 0.2, 0.1, 0.2, 0.02);
					player.sendOverlayMessage(Component.translatable("message.cozyhomestead.toilet.used"));
				}
			}
		}
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		return position().add(0.0, 0.05, 0.0);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
