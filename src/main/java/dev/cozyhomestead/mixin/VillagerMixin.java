package dev.cozyhomestead.mixin;

import dev.cozyhomestead.shop.ShopEconomy;
import dev.cozyhomestead.shop.VillageShopHouses;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allows daytime villagers to browse open Market Stalls and keeps them out of player Starter Cottages.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
	@Inject(method = "customServerAiStep", at = @At("TAIL"))
	private void cozyhomestead$tickVillagerShopping(ServerLevel level, CallbackInfo ci) {
		Villager self = (Villager) (Object) this;
		ShopEconomy.tickVillagerCustomer(self, level);
		VillageShopHouses.keepVillagerOutOfCottage(self, level);
	}
}
