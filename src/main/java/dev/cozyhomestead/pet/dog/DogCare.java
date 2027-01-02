package dev.cozyhomestead.pet.dog;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.Petting;
import dev.cozyhomestead.pet.cat.CatBowlBlock;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Needs and care of dogs, which are tamed vanilla wolves. Wild wolves have no needs. */
public final class DogCare {
	public static final int DECAY_INTERVAL = 600;
	private static final int WELL_FED = 90;
	private static final int WALK_CHECK_INTERVAL = 20;
	/** In units of {@code moveDist}, which counts 0.6 per block walked: 20 blocks. */
	private static final float WALK_REWARD_DISTANCE = 12.0f;

	private DogCare() {
	}

	public static DogCareState get(Wolf dog) {
		return dog.getAttachedOrCreate(HomesteadAttachments.DOG_CARE);
	}

	public static void set(Wolf dog, DogCareState state) {
		dog.setAttached(HomesteadAttachments.DOG_CARE, state);
	}

	public static void tick(Wolf dog) {
		if (!(dog.level() instanceof ServerLevel level) || !dog.isTame() || !dog.isAlive()) {
			return;
		}
		PetBonds.tick(dog);
		if (Petting.hasJustEnded(dog)) {
			dog.setIsInterested(false);
		}
		if (dog.tickCount > 0 && dog.tickCount % DECAY_INTERVAL == 0) {
			DogCareState state = get(dog);
			boolean unhappy = Math.min(Math.min(state.hunger(), state.thirst()), state.cleanliness()) < 35;
			boolean hot = dog.tickCount % (DECAY_INTERVAL * 2) == 0 && Seasons.is(level, Season.SUMMER);
			set(dog, state.adjust(-1, hot ? -2 : -1, unhappy ? -2 : -1, -1, 0));
		}
		if (dog.tickCount % WALK_CHECK_INTERVAL == 0) {
			trackWalk(dog);
		}
	}

	/** Rewards distance covered on a lead. {@code moveDist} restarts at 0 when a dog is loaded, and so does the walk. */
	private static void trackWalk(Wolf dog) {
		if (!(dog.getLeashHolder() instanceof Player walker)) {
			dog.removeAttached(HomesteadAttachments.DOG_WALK_START);
			return;
		}
		Float start = dog.getAttached(HomesteadAttachments.DOG_WALK_START);
		if (start == null || start > dog.moveDist) {
			dog.setAttached(HomesteadAttachments.DOG_WALK_START, dog.moveDist);
		} else if (dog.moveDist - start >= WALK_REWARD_DISTANCE) {
			dog.setAttached(HomesteadAttachments.DOG_WALK_START, dog.moveDist);
			onWalked(dog, walker);
		}
	}

	/** Runs before {@code Wolf#mobInteract}, which would spend every click by the owner on sit/stand. */
	public static InteractionResult interact(Wolf dog, Player player, InteractionHand hand) {
		if (!dog.isTame()) {
			return InteractionResult.PASS;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(HomesteadItems.CAT_BRUSH) || stack.is(HomesteadItems.PET_JOURNAL)) {
			return stack.interactLivingEntity(player, dog, hand);
		}
		boolean treat = stack.is(HomesteadItems.ARTISAN_PET_TREATS);
		boolean petFood = treat || stack.is(HomesteadItems.DRY_KIBBLE) || stack.is(HomesteadItems.WET_CAT_FOOD);
		// A dog that is full gets its meat the vanilla way, which is how dogs fall in love
		if (!petFood && !dog.isFood(stack) || !treat && get(dog).hunger() >= WELL_FED) {
			return InteractionResult.PASS;
		}
		if (!dog.level().isClientSide()) {
			set(dog, get(dog).adjust(30, 0, treat ? 20 : 8, 0, treat ? 8 : 3));
			dog.heal(4.0f);
			stack.consume(1, player);
			dog.playSound(SoundEvents.GENERIC_EAT.value(), 0.7f, 1.0f);
			particles(dog, ParticleTypes.HEART, 4);
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.dog.fed", dog.getDisplayName()));
		}
		return InteractionResult.SUCCESS;
	}

	public static void onBrushed(Wolf dog, Player player) {
		DogCareState updated = get(dog).adjust(0, 0, 14, 20, 7);
		set(dog, updated);
		particles(dog, ParticleTypes.HEART, 5);
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.cat.brushed", dog.getDisplayName(), updated.cleanliness(), updated.affection()));
	}

	static void onFedFromBowl(Wolf dog, CatBowlBlock.FoodType food) {
		set(dog, get(dog).adjust(food.hungerGain(), food.thirstGain(), food.happinessGain(), 0, food.affectionGain()));
		dog.heal(2.0f);
		dog.playSound(SoundEvents.GENERIC_EAT.value(), 0.7f, 1.0f);
		particles(dog, ParticleTypes.HEART, 3);
	}

	static void onDrank(Wolf dog) {
		set(dog, get(dog).adjust(0, 50, 4, 0, 0));
		dog.playSound(SoundEvents.GENERIC_DRINK.value(), 0.5f, 1.2f);
		particles(dog, ParticleTypes.SPLASH, 8);
	}

	static void onFetched(Wolf dog, Player player) {
		DogCareState updated = get(dog).adjust(-1, -2, 12, 0, 3);
		set(dog, updated);
		particles(dog, ParticleTypes.HEART, 4);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.dog.fetched", dog.getDisplayName(), updated.happiness()));
	}

	static void onRested(Wolf dog) {
		set(dog, get(dog).adjust(0, 0, 10, 0, 1));
	}

	private static void onWalked(Wolf dog, Player walker) {
		DogCareState updated = get(dog).adjust(0, -1, 8, 0, 3);
		set(dog, updated);
		particles(dog, ParticleTypes.HAPPY_VILLAGER, 5);
		walker.sendOverlayMessage(Component.translatable("message.cozyhomestead.dog.walked", dog.getDisplayName(), updated.happiness()));
	}

	private static void particles(Wolf dog, ParticleOptions particle, int count) {
		if (dog.level() instanceof ServerLevel level) {
			level.sendParticles(particle, dog.getX(), dog.getY() + 0.9, dog.getZ(), count, 0.3, 0.2, 0.3, 0.02);
		}
	}
}
