package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.pet.PetBonds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Breeding on top of vanilla: who may become a parent, and what a newborn kitten inherits. */
public final class CatBreeding {
	private static final int MIN_HUNGER = 50;
	private static final int MIN_HAPPINESS = 50;
	private static final int WELL_CARED_THRESHOLD = 60;
	private static final int GROWTH_INTERVAL = 20;
	/** Extra age per interval, so well-cared kittens grow up in two thirds of the time. */
	private static final int GROWTH_BONUS = 10;

	private CatBreeding() {
	}

	/** Translation key of the reason this cat cannot have kittens now, or null if it is healthy, fed, and happy. */
	private static @Nullable String refusal(CatCareState state) {
		if (state.isSick()) {
			return "message.cozyhomestead.cat.breed_sick";
		}
		if (state.hunger() < MIN_HUNGER) {
			return "message.cozyhomestead.cat.breed_hungry";
		}
		return state.happiness() < MIN_HAPPINESS ? "message.cozyhomestead.cat.breed_unhappy" : null;
	}

	public static boolean isReady(Cat cat) {
		return refusal(CatCareHelper.getState(cat)) == null;
	}

	/** Stops the breeding treat before it is used up. Healing and growing with the same food still work. */
	static InteractionResult tryRefuse(Cat cat, Player player, ItemStack stack) {
		if (!cat.isFood(stack) || !cat.isOwnedBy(player) || cat.isBaby() || cat.getHealth() < cat.getMaxHealth()) {
			return InteractionResult.PASS;
		}
		String reason = refusal(CatCareHelper.getState(cat));
		if (reason == null) {
			return InteractionResult.PASS;
		}
		// The client does not know the breeding cooldown, so it always lets the server decide
		if (!cat.level().isClientSide()) {
			if (cat.getAge() != 0 || !cat.canFallInLove()) {
				return InteractionResult.PASS;
			}
			player.sendOverlayMessage(Component.translatable(reason, cat.getDisplayName()));
		}
		return InteractionResult.SUCCESS;
	}

	/** Called while vanilla finishes a birth, just before the kitten joins the world. */
	public static void onBirth(Cat mother, Cat father, Cat kitten) {
		Identifier motherBreed = CatBreeds.breedOf(mother);
		Identifier fatherBreed = CatBreeds.breedOf(father);
		if (motherBreed != null && fatherBreed != null) {
			CatBreeds.apply(kitten, CatGenetics.kittenBreed(motherBreed, fatherBreed, kitten.getRandom()));
		}
		CatCareHelper.setState(kitten, new CatCareState(90, 90, 90, 40, 0, 0, 90, 90, CatAilment.NONE, false));
		kitten.setAttached(HomesteadAttachments.ADOPTED_DAY, PetBonds.today(mother.level()));
		kitten.setAttached(HomesteadAttachments.CAT_FAMILY, new CatFamily(
				Math.max(CatFamily.of(mother).generation(), CatFamily.of(father).generation()) + 1,
				Optional.of(CatFamily.Parent.of(mother)),
				Optional.of(CatFamily.Parent.of(father)),
				CatFamily.DEFAULT.children()
		));
		CatFamily.Kin child = CatFamily.Kin.of(kitten);
		mother.setAttached(HomesteadAttachments.CAT_FAMILY, CatFamily.of(mother).withChild(child));
		father.setAttached(HomesteadAttachments.CAT_FAMILY, CatFamily.of(father).withChild(child));

		if (mother.getOwner() instanceof ServerPlayer owner) {
			CatBreeds.collect(owner, kitten);
			owner.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.kitten_born",
					child.breedName(), mother.getDisplayName(), father.getDisplayName()));
		}
	}

	static void tickGrowth(Cat cat, CatCareState state) {
		if (cat.tickCount % GROWTH_INTERVAL == 0 && cat.canAgeUp() && !state.isSick()
				&& state.hunger() >= WELL_CARED_THRESHOLD && state.happiness() >= WELL_CARED_THRESHOLD) {
			cat.setAge(Math.min(0, cat.getAge() + GROWTH_BONUS));
		}
	}
}
