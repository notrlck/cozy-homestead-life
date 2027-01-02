package dev.cozyhomestead.client.mixin;

import dev.cozyhomestead.client.CatActionPose;
import net.minecraft.client.model.animal.feline.AbstractFelineModel;
import net.minecraft.client.model.animal.feline.AdultFelineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdultFelineModel.class)
public abstract class AdultFelineModelMixin<T extends FelineRenderState> extends AbstractFelineModel<T> {
	protected AdultFelineModelMixin(ModelPart root) {
		super(root);
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/FelineRenderState;)V", at = @At("TAIL"))
	private void cozyhomestead$poseLimbs(T state, CallbackInfo ci) {
		CatActionPose pose = state.getData(CatActionPose.KEY);
		if (pose != null) {
			pose.poseLimbs(head, tail1, tail2, leftFrontLeg, rightFrontLeg, leftHindLeg, rightHindLeg, state.ageInTicks);
		}
	}
}
