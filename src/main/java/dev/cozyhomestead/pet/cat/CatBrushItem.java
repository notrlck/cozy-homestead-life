package dev.cozyhomestead.pet.cat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Grooming brush for cats: restores cleanliness, happiness, and builds affection.
 */
public class CatBrushItem extends Item {
	public CatBrushItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
		if (!(entity instanceof Cat cat)) {
			return InteractionResult.PASS;
		}
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}
		if (!player.level().isClientSide()) {
			CatCareHelper.onBrushed(cat, player);
			player.getCooldowns().addCooldown(stack, 60);
		}
		return InteractionResult.SUCCESS;
	}
}
