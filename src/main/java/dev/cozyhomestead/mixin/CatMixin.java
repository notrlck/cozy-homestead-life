package dev.cozyhomestead.mixin;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.pet.cat.CatAction;
import dev.cozyhomestead.pet.cat.CatCareGoals;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatBreeding;
import dev.cozyhomestead.pet.cat.FollowMotherGoal;
import dev.cozyhomestead.pet.cat.PerformTrickGoal;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.feline.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Minimal mixin injecting slice-of-life care goals and periodic care ticking into vanilla Cats.
 * All per-cat state lives in Fabric Data Attachments ({@code cozyhomestead:cat_care}) rather than extra NBT fields.
 */
@Mixin(Cat.class)
public abstract class CatMixin implements CatAction.Animated {
	@Unique
	private static final float ACTION_BLEND_PER_TICK = 0.2f;

	@Unique
	private CatAction cozyhomestead$shownAction = CatAction.NONE;
	@Unique
	private float cozyhomestead$actionAmount;
	@Unique
	private float cozyhomestead$previousActionAmount;
	@Unique
	private int cozyhomestead$actionTicks;

	@Override
	public CatAction cozyhomestead$shownAction() {
		return cozyhomestead$shownAction;
	}

	@Override
	public float cozyhomestead$actionAmount(float partialTick) {
		return Mth.lerp(partialTick, cozyhomestead$previousActionAmount, cozyhomestead$actionAmount);
	}

	@Override
	public float cozyhomestead$actionTime(float partialTick) {
		return cozyhomestead$actionTicks + partialTick;
	}

	@Unique
	private void cozyhomestead$blendAction(CatAction current) {
		cozyhomestead$previousActionAmount = cozyhomestead$actionAmount;
		if (cozyhomestead$shownAction != current && cozyhomestead$actionAmount <= 0.0f) {
			cozyhomestead$shownAction = current;
			cozyhomestead$actionTicks = -1;
		}
		cozyhomestead$actionTicks++;
		float step = cozyhomestead$shownAction == current && current != CatAction.NONE ? ACTION_BLEND_PER_TICK : -ACTION_BLEND_PER_TICK;
		cozyhomestead$actionAmount = Mth.clamp(cozyhomestead$actionAmount + step, 0.0f, 1.0f);
	}

	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void cozyhomestead$registerCareGoals(CallbackInfo ci) {
		Cat self = (Cat) (Object) this;
		self.getGoalSelector().addGoal(4, new CatCareGoals.SeekCatBowlGoal(self));
		self.getGoalSelector().addGoal(4, new CatCareGoals.SeekWaterGoal(self));
		self.getGoalSelector().addGoal(5, new CatCareGoals.SeekLitterBoxGoal(self));
		self.getGoalSelector().addGoal(5, new CatCareGoals.SeekShelterGoal(self));
		self.getGoalSelector().addGoal(7, new CatCareGoals.SeekCatFurnitureGoal(self));
		self.getGoalSelector().addGoal(10, new CatCareGoals.StayDryGoal(self));
		self.getGoalSelector().addGoal(1, new PerformTrickGoal(self));
		self.getGoalSelector().addGoal(8, new FollowMotherGoal(self));
	}

	@Inject(method = "canMate", at = @At("RETURN"), cancellable = true)
	private void cozyhomestead$requireHealthyParents(Animal partner, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue() && !(CatBreeding.isReady((Cat) (Object) this) && CatBreeding.isReady((Cat) partner))) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void cozyhomestead$tickCareState(CallbackInfo ci) {
		Cat self = (Cat) (Object) this;
		if (self.level().isClientSide()) {
			cozyhomestead$blendAction(self.getAttachedOrElse(HomesteadAttachments.CAT_ACTION, CatAction.NONE));
		} else {
			CatCareHelper.tickCatCare(self);
		}
	}
}
