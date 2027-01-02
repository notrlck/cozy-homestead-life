package dev.cozyhomestead.pet.cat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Hand-held cat toy: wave it at a cat to make it pounce, lifting happiness and affection.
 * While sneaking it asks your own cat to practice or show a trick instead, see {@link CatTricks}.
 */
public class FeatherWandItem extends Item {
	private static final int PLAY_COOLDOWN_TICKS = 40;
	private static final int TRICK_COOLDOWN_TICKS = 70;

	public FeatherWandItem(Properties properties) {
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
		if (player.isSecondaryUseActive() && cat.isOwnedBy(player)) {
			if (player instanceof ServerPlayer serverPlayer && CatTricks.request(cat, serverPlayer)) {
				player.getCooldowns().addCooldown(stack, TRICK_COOLDOWN_TICKS);
			}
			return InteractionResult.SUCCESS;
		}
		if (!player.level().isClientSide()) {
			CatCareHelper.onPlayedWithWand(cat, player);
			player.getCooldowns().addCooldown(stack, PLAY_COOLDOWN_TICKS);
		}
		return InteractionResult.SUCCESS;
	}
}
