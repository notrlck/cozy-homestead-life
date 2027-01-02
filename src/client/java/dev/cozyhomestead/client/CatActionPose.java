package dev.cozyhomestead.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cozyhomestead.pet.cat.CatAction;
import dev.cozyhomestead.pet.cat.CatTrick;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Poses for cats using a scratching post, litter box, bowl, or toy, or showing a trick.
 * The body tilt is applied to the whole renderer, so it also shows with resource packs that replace the cat model.
 *
 * @param amount blend from the normal pose (0) to the full action pose (1)
 * @param time ticks since the action began
 */
public record CatActionPose(CatAction action, float amount, float time) {
	public static final RenderStateDataKey<CatActionPose> KEY = RenderStateDataKey.create(() -> "cozyhomestead:cat_action");

	/** Distance from the cat's center back to its hind feet, which stay planted while the body tilts. */
	private static final float HIND_FEET = 0.35f;
	private static final float TAIL_LENGTH = 8.0f;
	private static final float SPIN_DEGREES = 720.0f;
	/** Height of the belly, around which a cat rolls over. */
	private static final float ROLL_CENTER = 0.3f;

	public void tiltBody(PoseStack poseStack, float age) {
		if (action == CatAction.SPIN) {
			// Whole turns, so the cat ends up facing its owner again
			poseStack.mulPose(Axis.YP.rotationDegrees(SPIN_DEGREES * progress(0.0f, CatTrick.SPIN.duration())));
			return;
		}
		if (action == CatAction.ROLL_OVER) {
			rollOver(poseStack);
			return;
		}
		float degrees = switch (action) {
			case SCRATCH -> 58.0f + Mth.sin(age * 0.35f) * 3.0f;
			case POOP -> 24.0f + Mth.sin(age * 1.6f) * 0.8f;
			case DIG -> -6.0f;
			case EAT, DRINK -> -7.0f;
			case PLAY -> 10.0f + Mth.sin(age * 0.3f) * 6.0f;
			case SIT_PRETTY -> 64.0f + Mth.sin(age * 0.2f) * 2.0f;
			case HIGH_FIVE -> 34.0f;
			case NONE, SPIN, ROLL_OVER -> 0.0f;
		};
		if (action == CatAction.POOP) {
			poseStack.translate(0.0f, -0.1f * amount, 0.0f);
		}
		poseStack.translate(0.0f, 0.0f, HIND_FEET);
		poseStack.mulPose(Axis.XP.rotationDegrees(degrees * amount));
		poseStack.translate(0.0f, 0.0f, -HIND_FEET);
	}

	/** Onto the back, a moment of belly rubs, and on around to the feet. */
	private void rollOver(PoseStack poseStack) {
		float length = CatTrick.ROLL_OVER.duration();
		float half = progress(0.0f, length * 0.35f);
		float turn = half + progress(length * 0.6f, length * 0.95f);
		float onBack = half * 2.0f - turn;
		poseStack.translate(0.0f, ROLL_CENTER - 0.12f * onBack, 0.0f);
		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0f * turn));
		poseStack.translate(0.0f, -ROLL_CENTER, 0.0f);
	}

	private float progress(float from, float to) {
		return (float) Mth.smoothstep(Mth.clamp((time - from) / (to - from), 0.0f, 1.0f));
	}

	public void poseLimbs(ModelPart head, ModelPart tail, ModelPart tailTip, ModelPart leftFront, ModelPart rightFront, ModelPart leftHind, ModelPart rightHind, float age) {
		switch (action) {
			case SCRATCH -> {
				float stroke = Mth.sin(age * 0.7f) * 0.55f;
				blendX(leftFront, -0.5f + stroke);
				blendX(rightFront, -0.5f - stroke);
				blendX(leftHind, 0.95f);
				blendX(rightHind, 0.95f);
				blendX(head, 0.7f);
			}
			case DIG -> {
				float stroke = Mth.sin(age * 0.9f) * 0.8f;
				blendX(leftFront, -0.3f + stroke);
				blendX(rightFront, -0.3f - stroke);
				blendX(head, 0.7f);
			}
			case POOP -> {
				blendX(leftHind, 0.15f);
				blendX(rightHind, 0.15f);
				blendX(leftFront, 0.4f);
				blendX(rightFront, 0.4f);
				blendX(head, 0.3f);
				raiseTail(tail, tailTip, 2.3f);
			}
			case EAT, DRINK -> {
				float speed = action == CatAction.EAT ? 0.6f : 1.1f;
				blendX(head, 0.75f + Mth.sin(age * speed) * 0.15f);
				head.y += (2.5f + Mth.sin(age * speed) * 0.5f) * amount;
			}
			case PLAY -> {
				blendX(leftFront, -0.5f + Mth.sin(age * 0.6f) * 0.7f);
				blendX(rightFront, -0.5f - Mth.sin(age * 0.6f) * 0.7f);
				blendX(head, 0.4f);
				raiseTail(tail, tailTip, 1.9f + Mth.sin(age * 0.4f) * 0.3f);
			}
			case SIT_PRETTY -> {
				float wave = Mth.sin(age * 0.35f) * 0.15f;
				blendX(leftFront, 0.2f + wave);
				blendX(rightFront, 0.2f - wave);
				blendX(leftHind, 0.3f);
				blendX(rightHind, 0.3f);
				blendX(head, 0.95f);
			}
			case HIGH_FIVE -> {
				blendX(leftFront, 0.35f);
				blendX(rightFront, -1.75f + Mth.sin(age * 0.5f) * 0.2f);
				blendX(leftHind, 0.6f);
				blendX(rightHind, 0.6f);
				blendX(head, 0.35f);
			}
			case SPIN -> {
				float step = Mth.sin(age * 1.2f) * 0.6f;
				blendX(leftFront, step);
				blendX(rightHind, step);
				blendX(rightFront, -step);
				blendX(leftHind, -step);
				raiseTail(tail, tailTip, 2.2f);
			}
			case ROLL_OVER -> {
				float paddle = Mth.sin(age * 0.6f) * 0.35f;
				blendX(leftFront, -0.5f + paddle);
				blendX(rightFront, -0.5f - paddle);
				blendX(leftHind, 0.5f - paddle);
				blendX(rightHind, 0.5f + paddle);
			}
			case NONE -> {
			}
		}
	}

	/** The tail is two separate parts, so the tip has to follow the end of the base. */
	private void raiseTail(ModelPart tail, ModelPart tip, float target) {
		blendX(tail, target);
		blendX(tip, target + 0.25f);
		tip.y = Mth.lerp(amount, tip.y, tail.y + TAIL_LENGTH * Mth.cos(tail.xRot));
		tip.z = Mth.lerp(amount, tip.z, tail.z + TAIL_LENGTH * Mth.sin(tail.xRot));
	}

	private void blendX(ModelPart part, float target) {
		part.xRot = Mth.lerp(amount, part.xRot, target);
	}
}
