package dev.cozyhomestead.mixin;

import dev.cozyhomestead.needs.PlayerNeedsManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets drinks and watery foods restore the player's Thirst need when they finish being consumed.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
	@Inject(method = "finishUsingItem", at = @At("HEAD"))
	private void cozyhomestead$restoreNeeds(Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
		if (entity instanceof ServerPlayer player) {
			PlayerNeedsManager.onConsumed(player, (ItemStack) (Object) this);
		}
	}
}
