package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.cooking.CozyMealItem;
import dev.cozyhomestead.cooking.FoodQuality;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
		if (walker instanceof ServerPlayer serverPlayer) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_GROOM_AND_WALK);
			if (getState(cat).affection() >= 75) {
				HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_COZY_BOND);
			}
		}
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

	public static boolean isFreshCookedFish(ItemStack stack) {
		return stack.is(Items.COOKED_COD)
				|| stack.is(Items.COOKED_SALMON)
				|| stack.is(HomesteadItems.HERB_BASTED_FISH);
	}

	/**
	 * Lightweight Cat Care bonus when hand-feeding a tamed cat fresh cooked fish or Herb-Basted Fish.
	 */
	public static InteractionResult tryFeedFreshCookedFish(Cat cat, Player player, ItemStack stack) {
		if (!cat.isTame() || !isFreshCookedFish(stack)) {
			return InteractionResult.PASS;
		}
		if (cat.level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		int hungerBonus = 34;
		int happinessBonus = 18;
		int affectionBonus = 9;
		if (stack.is(HomesteadItems.HERB_BASTED_FISH)) {
			FoodQuality quality = CozyMealItem.getQuality(stack);
			hungerBonus = 46;
			happinessBonus = switch (quality) {
				case ARTISANAL -> 34;
				case COZY -> 28;
				case NORMAL -> 24;
			};
			affectionBonus = switch (quality) {
				case ARTISANAL -> 18;
				case COZY -> 14;
				case NORMAL -> 12;
			};
		}

		CatCareState state = getState(cat);
		CatCareState updated = new CatCareState(
				state.hunger() + hungerBonus,
				state.happiness() + happinessBonus,
				state.cleanliness(),
				state.affection() + affectionBonus,
				state.walkCooldown(),
				state.walkTicks()
		);
		setState(cat, updated);
		cat.heal(4.0f);
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}

		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().eatSound().value(), 0.85f, 1.08f);
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().purrSound().value(), 0.8f, 1.05f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.65, cat.getZ(), 6, 0.28, 0.22, 0.28, 0.02);
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, cat.getX(), cat.getY() + 0.55, cat.getZ(), 4, 0.25, 0.18, 0.25, 0.02);
		}

		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.cat.fed_cooked_fish",
				cat.getDisplayName(),
				happinessBonus,
				affectionBonus
		));
		if (player instanceof ServerPlayer serverPlayer && updated.affection() >= 75) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_COZY_BOND);
		}
		return InteractionResult.SUCCESS;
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
		if (player instanceof ServerPlayer serverPlayer) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_GROOM_AND_WALK);
			if (updated.affection() >= 75) {
				HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_COZY_BOND);
			}
		}
	}
}
