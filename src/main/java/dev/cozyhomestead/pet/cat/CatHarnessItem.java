package dev.cozyhomestead.pet.cat;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Cozy walking harness for tame cats: attaches or detaches a walking leash.
 * Walking a harnessed cat builds affection and grants a cozy buff nearby.
 */
public class CatHarnessItem extends Item {
	public CatHarnessItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
		if (!(entity instanceof Cat cat)) {
			return InteractionResult.PASS;
		}
		if (!player.level().isClientSide()) {
			if (cat.isLeashed() && cat.getLeashHolder() == player) {
				cat.removeLeash();
				cat.playSound(SoundEvents.LEAD_UNTIED, 0.7f, 1.1f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_harness.unclipped", cat.getDisplayName()));
			} else {
				cat.setOrderedToSit(false);
				cat.setLeashedTo(player, true);
				cat.playSound(SoundEvents.LEAD_TIED, 0.7f, 1.1f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_harness.clipped", cat.getDisplayName()));
			}
		}
		return InteractionResult.SUCCESS;
	}
}
