package dev.cozyhomestead.mixin;

import dev.cozyhomestead.shop.ShopEconomy;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minimal mixin allowing daytime villagers to discover, browse, and purchase goods from open Market Stalls.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
	@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void cozyhomestead$tickVillagerShopping(ServerLevel level, CallbackInfo ci) {
		ShopEconomy.tickVillagerCustomer((Villager) (Object) this, level);
	}
}
