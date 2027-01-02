package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.cooking.CozyMealItem;
import dev.cozyhomestead.cooking.FoodQuality;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class CatCareHelper {
	public static final int CARE_DECAY_INTERVAL = 600;
	private static final int WALK_REWARD_INTERVAL = 100;
	private static final int WALK_SESSION_CAP = 400;
	private static final int WALK_COOLDOWN_TICKS = 2400;
	private static final int BREED_RECORD_INTERVAL = 200;

	private CatCareHelper() {
	}

	public static CatCareState getState(Cat cat) {
		return cat.getAttachedOrCreate(HomesteadAttachments.CAT_CARE);
	}

	public static void setState(Cat cat, CatCareState state) {
		cat.setAttached(HomesteadAttachments.CAT_CARE, state);
	}

	/** Cats get thirsty half again as fast in summer. */
	private static int thirstLoss(Cat cat) {
		boolean extra = cat.tickCount % (CARE_DECAY_INTERVAL * 2) == 0 && Seasons.is(cat.level(), Season.SUMMER);
		return extra ? -2 : -1;
	}

	public static void tickCatCare(Cat cat) {
		if (!(cat.level() instanceof ServerLevel serverLevel) || !cat.isAlive()) {
			return;
		}

		PetBonds.tick(cat);
		CatCareState state = getState(cat);
		boolean changed = false;

		// Periodic realistic needs decay
		if (cat.tickCount > 0 && cat.tickCount % CARE_DECAY_INTERVAL == 0) {
			boolean unhappy = state.hunger() < 35 || state.cleanliness() < 35 || state.thirst() < 35 || state.isSick();
			// Kittens have small tummies and get hungry half as fast
			int appetite = cat.isBaby() && cat.tickCount % (CARE_DECAY_INTERVAL * 2) != 0 ? 0 : -1;
			state = state.adjust(appetite, unhappy ? -2 : -1, -1, 0).adjustWater(thirstLoss(cat), -2);
			if (cat.isTame()) {
				if (state.bladder() == 0) {
					// No litter box in reach: a small, recoverable accident instead of a lasting penalty
					state = state.adjust(0, -5, -15, 0).adjustWater(0, CatCareState.MAX_STAT);
				}
				CatAilment ailment = CatHealth.rollAilment(cat, serverLevel, state);
				if (ailment != state.ailment()) {
					state = state.withAilment(ailment);
					CatHealth.announce(cat, ailment);
				}
				CatGifts.tryBringGift(cat, serverLevel, state);
			}
			changed = true;
		}

		CatHealth.tickSymptoms(cat, serverLevel, state.ailment());
		CatBreeding.tickGrowth(cat, state);
		CatCollars.tick(cat);
		if (cat.tickCount % BREED_RECORD_INTERVAL == 0 && cat.getOwner() instanceof ServerPlayer owner) {
			CatBreeds.collect(owner, cat);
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
					state = state.adjust(0, 6, 0, 4).withWalkProgress(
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
		setState(cat, state
				.adjust(foodType.hungerGain(), foodType.happinessGain(), 0, foodType.affectionGain())
				.adjustWater(foodType.thirstGain(), -8));
		cat.heal(2.0f);
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().eatSound().value(), 0.7f, 1.0f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.5, cat.getZ(), 3, 0.2, 0.15, 0.2, 0.02);
		}
	}

	public static void onDrank(Cat cat) {
		setState(cat, getState(cat).adjust(0, 4, 0, 0).adjustWater(50, -12));
		cat.playSound(SoundEvents.GENERIC_DRINK.value(), 0.5f, 1.5f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.SPLASH, cat.getX(), cat.getY() + 0.4, cat.getZ(), 8, 0.2, 0.1, 0.2, 0.02);
		}
	}

	public static void onUsedLitterBox(Cat cat) {
		CatCareState state = getState(cat);
		setState(cat, state.adjust(0, 8, 35, 1).adjustWater(0, CatCareState.MAX_STAT));
		cat.playSound(SoundEvents.SAND_STEP, 0.6f, 1.2f);
	}

	public static void onUsedFurniture(Cat cat, CatFurnitureBlock.Kind kind) {
		setState(cat, getState(cat).adjust(0, kind.happiness(), kind.cleanliness(), 3));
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
	 * Single entry point for items used directly on a cat: care tools, medicine, stray rescue feeding, then fresh fish.
	 * It runs before {@code Cat#mobInteract}, which would otherwise spend every click by the owner on sit/stand.
	 */
	public static InteractionResult interact(Cat cat, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(HomesteadItems.CAT_BRUSH) || stack.is(HomesteadItems.CAT_HARNESS)
				|| stack.is(HomesteadItems.PET_JOURNAL) || stack.is(HomesteadItems.FEATHER_WAND)
				|| stack.is(HomesteadItems.CAT_COLLAR)) {
			return stack.interactLivingEntity(player, cat, hand);
		}
		if (stack.getItem() instanceof CatMedicineItem medicine) {
			return medicine.treat(cat, player, stack);
		}
		InteractionResult strayResult = CatStrays.tryFeed(cat, player, stack);
		if (strayResult != InteractionResult.PASS) {
			return strayResult;
		}
		InteractionResult collarResult = CatCollars.tryTakeOff(cat, player, stack);
		if (collarResult != InteractionResult.PASS) {
			return collarResult;
		}
		InteractionResult treatResult = CatTricks.tryTreat(cat, player, stack);
		if (treatResult != InteractionResult.PASS) {
			return treatResult;
		}
		InteractionResult breedingResult = CatBreeding.tryRefuse(cat, player, stack);
		return breedingResult != InteractionResult.PASS ? breedingResult : tryFeedFreshCookedFish(cat, player, stack);
	}

	/**
	 * Lightweight Cat Care bonus when hand-feeding a tamed cat fresh cooked fish or Herb-Basted Fish.
	 */
	private static InteractionResult tryFeedFreshCookedFish(Cat cat, Player player, ItemStack stack) {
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
		CatCareState updated = state.adjust(hungerBonus, happinessBonus, 0, affectionBonus);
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

	public static void onPlayedWithWand(Cat cat, Player player) {
		CatCareState updated = getState(cat).adjust(0, 16, 0, 4);
		setState(cat, updated);
		if (!cat.isOrderedToSit()) {
			pounce(cat, player.position());
		}
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value(), 0.8f, 1.25f);
		if (cat.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, cat.getX(), cat.getY() + 0.6, cat.getZ(), 5, 0.3, 0.2, 0.3, 0.02);
		}
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.cat.played", cat.getDisplayName(), updated.happiness(), updated.affection()));
	}

	/** A small hop towards something fun. */
	static void pounce(Cat cat, Vec3 target) {
		if (cat.onGround()) {
			Vec3 direction = target.subtract(cat.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.18);
			cat.setDeltaMovement(direction.x, 0.32, direction.z);
		}
	}

	public static void onBrushed(Cat cat, Player player) {
		CatCareState state = getState(cat);
		CatCareState updated = state.adjust(0, 14, 20, 7);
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
