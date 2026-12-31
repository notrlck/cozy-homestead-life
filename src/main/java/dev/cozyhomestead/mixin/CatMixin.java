package dev.cozyhomestead.mixin;

import dev.cozyhomestead.pet.cat.CatCareGoals;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import net.minecraft.world.entity.animal.feline.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minimal mixin injecting slice-of-life care goals and periodic care ticking into vanilla Cats.
 * All per-cat state lives in Fabric Data Attachments ({@code cozyhomestead:cat_care}) rather than extra NBT fields.
 */
@Mixin(Cat.class)
public abstract class CatMixin {
	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void cozyhomestead$registerCareGoals(CallbackInfo ci) {
		Cat self = (Cat) (Object) this;
		self.getGoalSelector().addGoal(4, new CatCareGoals.SeekCatBowlGoal(self));
		self.getGoalSelector().addGoal(5, new CatCareGoals.SeekLitterBoxGoal(self));
		self.getGoalSelector().addGoal(7, new CatCareGoals.SeekCatFurnitureGoal(self));
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void cozyhomestead$tickCareState(CallbackInfo ci) {
		CatCareHelper.tickCatCare((Cat) (Object) this);
	}
}
