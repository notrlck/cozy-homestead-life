package dev.cozyhomestead.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cozyhomestead.client.CatActionPose;
import dev.cozyhomestead.pet.cat.CatAction;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.feline.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CatRenderer.class)
public abstract class CatRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/feline/Cat;Lnet/minecraft/client/renderer/entity/state/CatRenderState;F)V", at = @At("TAIL"))
	private void cozyhomestead$extractAction(Cat cat, CatRenderState state, float partialTick, CallbackInfo ci) {
		CatAction.Animated animated = (CatAction.Animated) cat;
		// Smooth out the linear blend so the cat leans into and out of a pose
		float amount = (float) Mth.smoothstep(animated.cozyhomestead$actionAmount(partialTick));
		state.setData(CatActionPose.KEY, amount > 0.0f
				? new CatActionPose(animated.cozyhomestead$shownAction(), amount, animated.cozyhomestead$actionTime(partialTick))
				: null);
	}

	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/CatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
	private void cozyhomestead$tiltBody(CatRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
		CatActionPose pose = state.getData(CatActionPose.KEY);
		if (pose != null) {
			pose.tiltBody(poseStack, state.ageInTicks);
		}
	}
}
