package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.pet.dog.DogCare;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Grooming brush for cats and dogs: restores cleanliness, happiness, and builds affection.
 */
public class CatBrushItem extends Item {
	public CatBrushItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
		boolean dog = entity instanceof Wolf wolf && wolf.isTame();
		if (!(entity instanceof Cat) && !dog) {
			return InteractionResult.PASS;
		}
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}
		if (!player.level().isClientSide()) {
			if (entity instanceof Cat cat) {
				CatCareHelper.onBrushed(cat, player);
			} else {
				DogCare.onBrushed((Wolf) entity, player);
			}
			player.getCooldowns().addCooldown(stack, 60);
		}
		return InteractionResult.SUCCESS;
	}
}
