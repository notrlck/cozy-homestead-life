package dev.cozyhomestead.mixin;

import dev.cozyhomestead.pet.dog.DogCare;
import dev.cozyhomestead.pet.dog.DogGoals;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives tamed wolves the needs and habits of a household dog. */
@Mixin(Wolf.class)
public abstract class WolfMixin {
	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void cozyhomestead$registerDogGoals(CallbackInfo ci) {
		Wolf self = (Wolf) (Object) this;
		self.getGoalSelector().addGoal(3, new DogGoals.FetchGoal(self));
		self.getGoalSelector().addGoal(4, new DogGoals.EatAndDrinkGoal(self));
		self.getGoalSelector().addGoal(5, new DogGoals.SleepInBedGoal(self));
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void cozyhomestead$tickDogCare(CallbackInfo ci) {
		DogCare.tick((Wolf) (Object) this);
	}
}
