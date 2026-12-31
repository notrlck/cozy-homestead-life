package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class CatCareHelper {
	private static final int CARE_DECAY_INTERVAL = 600;
	private static final int WALK_REWARD_INTERVAL = 100;
	private static final int WALK_SESSION_CAP = 400;
	private static final int WALK_COOLDOWN_TICKS = 2400;

	private CatCareHelper() {
	}

	public static CatCareState getState(Cat cat) {
		return cat.getAttachedOrCreate(HomesteadAttachments.CAT_CARE);
	}

	public static void setState(Cat cat, CatCareState state) {
		cat.setAttached(HomesteadAttachments.CAT_CARE, state);
	}

	public static void tickCatCare(Cat cat) {
		if (!(cat.level() instanceof ServerLevel serverLevel) || !cat.isAlive()) {
			return;
		}

		CatCareState state = getState(cat);
		boolean changed = false;

		// Periodic realistic needs decay
		if (cat.tickCount > 0 && cat.tickCount % CARE_DECAY_INTERVAL == 0) {
			int hungerDelta = -1;
			int cleanlinessDelta = -1;
			int happinessDelta = (state.hunger() < 35 || state.cleanliness() < 35) ? -2 : -1;
			state = new CatCareState(
					state.hunger() + hungerDelta,
					state.happiness() + happinessDelta,
					state.cleanliness() + cleanlinessDelta,
					state.affection(),
					state.walkCooldown(),
					state.walkTicks()
			);
			changed = true;
		}

		// Tick down walk cooldown
		if (state.walkCooldown() > 0) {
			state = state.withWalkProgress(state.walkCooldown() - 1, state.walkTicks());
			changed = true;
		}

		// Leash / harness walk enrichment: walking builds affection and grants a brief cozy buff nearby
		if (cat.isLeashed() && cat.getLeashHolder() instanceof Player walker && state.walkCooldown() == 0) {
			double horizontalSpeedSq = cat.getDeltaMovement().horizontalDistanceSqr();
			if (horizontalSpeedSq > 0.0015) {
				int nextWalkTicks = state.walkTicks() + 1;
				if (nextWalkTicks % WALK_REWARD_INTERVAL == 0) {
					state = new CatCareState(
							state.hunger(),
							state.happiness() + 6,
							state.cleanliness(),
							state.affection() + 4,
							nextWalkTicks >= WALK_SESSION_CAP ? WALK_COOLDOWN_TICKS : 0,
							nextWalkTicks >= WALK_SESSION_CAP ? 0 : nextWalkTicks
					);
					grantCozyWalkBuff(serverLevel, cat, walker);
				} else {
					state = state.withWalkProgress(0, nextWalkTicks);
				}
				changed = true;
			}
		}

		if (changed) {
			setState(cat, state);
		}
	}

	private static void grantCozyWalkBuff(ServerLevel level, Cat cat, Player walker) {
		level.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.6, cat.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
		AABB area = cat.getBoundingBox().inflate(6.0);
		List<Player> nearbyPlayers = level.getEntitiesOfClass(Player.class, area);
		for (Player player : nearbyPlayers) {
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 12, 0, true, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.LUCK, 20 * 25, 0, true, false, true));
		}
		walker.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.cozy_walk", cat.getDisplayName()));
	}

	public static void onFedFromBowl(Cat cat, CatBowlBlock.FoodType foodType) {
		if (foodType == CatBowlBlock.FoodType.EMPTY) {
			return;
		}
		CatCareState state = getState(cat);
		setState(cat, new CatCareState(
				state.hunger() + foodType.hungerGain(),
				state.happiness() + foodType.happinessGain(),
				state.cleanliness(),
				state.affection() + foodType.affectionGain(),
				state.walkCooldown(),
				state.walkTicks()
		));
		cat.heal(2.0f);
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().eatSound().value(), 0.7f, 1.0f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.5, cat.getZ(), 3, 0.2, 0.15, 0.2, 0.02);
		}
	}

	public static void onUsedLitterBox(Cat cat) {
		CatCareState state = getState(cat);
		setState(cat, new CatCareState(
				state.hunger(),
				state.happiness() + 8,
				state.cleanliness() + 35,
				state.affection() + 1,
				state.walkCooldown(),
				state.walkTicks()
		));
		cat.playSound(SoundEvents.SAND_STEP, 0.6f, 1.2f);
	}

	public static void onUsedFurniture(Cat cat, boolean scratchingPost) {
		CatCareState state = getState(cat);
		setState(cat, new CatCareState(
				state.hunger(),
				state.happiness() + (scratchingPost ? 18 : 22),
				state.cleanliness() + (scratchingPost ? 4 : 0),
				state.affection() + 3,
				state.walkCooldown(),
				state.walkTicks()
		));
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().purrSound().value(), 0.8f, 1.0f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, cat.getX(), cat.getY() + 0.5, cat.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
		}
	}

	public static void onBrushed(Cat cat, Player player) {
		CatCareState state = getState(cat);
		CatCareState updated = new CatCareState(
				state.hunger(),
				state.happiness() + 14,
				state.cleanliness() + 20,
				state.affection() + 7,
				state.walkCooldown(),
				state.walkTicks()
		);
		setState(cat, updated);
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().purrSound().value(), 0.9f, 1.05f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.6, cat.getZ(), 5, 0.3, 0.2, 0.3, 0.02);
		}
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.cat.brushed",
				cat.getDisplayName(),
				updated.cleanliness(),
				updated.affection()
		));
	}
}
