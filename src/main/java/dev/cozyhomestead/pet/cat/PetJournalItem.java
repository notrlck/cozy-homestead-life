package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.network.OpenPetInspectPayload;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Inspects a cat, dog, or hamster and opens the client Pet Journal screen via S2C payload.
 * Used in the air while sneaking, or with no pet around, it lists the player's collared cats.
 */
public class PetJournalItem extends Item {
	public PetJournalItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			if (entity instanceof Cat cat) {
				CatCareState state = CatCareHelper.getState(cat);
				ServerPlayNetworking.send(serverPlayer, OpenPetInspectPayload.forCat(cat, state));
				return InteractionResult.SUCCESS;
			}
			if (entity instanceof Wolf dog && dog.isTame()) {
				ServerPlayNetworking.send(serverPlayer, OpenPetInspectPayload.forDog(dog));
				return InteractionResult.SUCCESS;
			}
			if (entity instanceof HamsterEntity hamster) {
				ServerPlayNetworking.send(serverPlayer, OpenPetInspectPayload.forHamster(hamster));
				return InteractionResult.SUCCESS;
			}
		}
		return (entity instanceof Cat || entity instanceof HamsterEntity || entity instanceof Wolf dog && dog.isTame()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			if (player.isSecondaryUseActive()) {
				CatCollars.openList(serverPlayer);
				return InteractionResult.SUCCESS;
			}
			AABB box = player.getBoundingBox().inflate(8.0);
			List<Cat> cats = level.getEntitiesOfClass(Cat.class, box);
			if (!cats.isEmpty()) {
				Cat cat = cats.getFirst();
				ServerPlayNetworking.send(serverPlayer, OpenPetInspectPayload.forCat(cat, CatCareHelper.getState(cat)));
				return InteractionResult.SUCCESS;
			}
			List<Wolf> dogs = level.getEntitiesOfClass(Wolf.class, box, Wolf::isTame);
			if (!dogs.isEmpty()) {
				ServerPlayNetworking.send(serverPlayer, OpenPetInspectPayload.forDog(dogs.getFirst()));
				return InteractionResult.SUCCESS;
			}
			List<HamsterEntity> hamsters = level.getEntitiesOfClass(HamsterEntity.class, box);
			if (!hamsters.isEmpty()) {
				ServerPlayNetworking.send(serverPlayer, OpenPetInspectPayload.forHamster(hamsters.getFirst()));
				return InteractionResult.SUCCESS;
			}
			if (CatCollars.hasTracked(serverPlayer)) {
				CatCollars.openList(serverPlayer);
				return InteractionResult.SUCCESS;
			}
			serverPlayer.sendOverlayMessage(Component.translatable("message.cozyhomestead.pet_journal.none_nearby"));
		}
		return InteractionResult.SUCCESS;
	}
}
