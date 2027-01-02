package dev.cozyhomestead.pet;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.dog.DogCare;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;
import net.minecraft.world.entity.player.Player;

/** Petting a tame cat, dog, or hamster: sneak and use it with an empty hand. */
public final class Petting {
	private static final int DURATION = 40;
	private static final int HAPPINESS = 5;

	private Petting() {
	}

	public static InteractionResult tryPet(Entity entity, Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()
				|| !(entity instanceof TamableAnimal pet) || !pet.isTame()
				|| !(pet instanceof Cat || pet instanceof Wolf || pet instanceof HamsterEntity)) {
			return InteractionResult.PASS;
		}
		if (pet.level() instanceof ServerLevel level && !isBeingPetted(pet)) {
			pet.setAttached(HomesteadAttachments.LAST_PETTED, level.getGameTime());
			pet.getLookControl().setLookAt(player);
			enjoy(pet, pet.isOwnedBy(player) ? 1 : 0);
			level.sendParticles(ParticleTypes.HEART,
					pet.getX(), pet.getY() + pet.getBbHeight() + 0.2, pet.getZ(), 3, 0.25, 0.1, 0.25, 0.02);
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.pet.petted", pet.getDisplayName()));
		}
		return InteractionResult.SUCCESS;
	}

	private static void enjoy(TamableAnimal pet, int affection) {
		SoundEvent sound;
		if (pet instanceof Cat cat) {
			CatCareHelper.setState(cat, CatCareHelper.getState(cat).adjust(0, HAPPINESS, 0, affection));
			sound = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().purrSound().value();
		} else if (pet instanceof Wolf dog) {
			DogCare.set(dog, DogCare.get(dog).adjust(0, 0, HAPPINESS, 0, affection));
			// Tilts its head until the petting ends, see DogCare.tick
			dog.setIsInterested(true);
			sound = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().pantSound().value();
		} else {
			HamsterEntity hamster = (HamsterEntity) pet;
			hamster.setHappiness(hamster.getHappiness() + HAPPINESS);
			sound = SoundEvents.RABBIT_AMBIENT;
		}
		pet.playSound(sound, 0.8f, pet.isBaby() ? 1.4f : 1.0f);
	}

	private static long ticksSince(TamableAnimal pet) {
		Long last = pet.getAttached(HomesteadAttachments.LAST_PETTED);
		return last == null ? Long.MAX_VALUE : pet.level().getGameTime() - last;
	}

	private static boolean isBeingPetted(TamableAnimal pet) {
		return ticksSince(pet) < DURATION;
	}

	public static boolean hasJustEnded(TamableAnimal pet) {
		return ticksSince(pet) == DURATION;
	}
}
