package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Cozy chubby hamster model with a clean 64x32 non-overlapping UV layout:
 * - body (6x4x7) at UV (0, 0) -> x=0..25, y=0..10
 * - tail (2x2x1) at UV (28, 0) -> x=28..33, y=0..2
 * - paws (1.5x1.5x1.5 -> 1x1x1 UV) at UV (28, 5) -> x=28..31, y=5..6
 * - head (5x3.5x3.5 -> 5x3x3 UV) at UV (0, 14) -> x=0..15, y=14..19
 * - ears (1.5x1.5x1 -> 1x1x1 UV) at UV (18, 14) and (24, 14)
 */
public class HamsterModel extends EntityModel<HamsterRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION =
			new ModelLayerLocation(HomesteadConstants.id("hamster"), "main");

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart frontLeftLeg;
	private final ModelPart frontRightLeg;
	private final ModelPart backLeftLeg;
	private final ModelPart backRightLeg;

	public HamsterModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.frontLeftLeg = root.getChild("front_left_leg");
		this.frontRightLeg = root.getChild("front_right_leg");
		this.backLeftLeg = root.getChild("back_left_leg");
		this.backRightLeg = root.getChild("back_right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(
				"body",
				CubeListBuilder.create()
						.texOffs(0, 0)
						.addBox(-3.0f, -4.0f, -3.5f, 6.0f, 4.0f, 7.0f)
						.texOffs(28, 0)
						.addBox(-1.0f, -2.5f, 3.5f, 2.0f, 2.0f, 1.0f),
				PartPose.offset(0.0f, 23.0f, 0.0f)
		);

		PartDefinition head = root.addOrReplaceChild(
				"head",
				CubeListBuilder.create()
						.texOffs(0, 14)
						.addBox(-2.5f, -3.5f, -3.0f, 5.0f, 3.5f, 3.5f),
				PartPose.offset(0.0f, 22.5f, -3.0f)
		);

		head.addOrReplaceChild(
				"left_ear",
				CubeListBuilder.create().texOffs(18, 14).addBox(1.2f, -4.7f, -1.5f, 1.5f, 1.5f, 1.0f),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"right_ear",
				CubeListBuilder.create().texOffs(24, 14).addBox(-2.7f, -4.7f, -1.5f, 1.5f, 1.5f, 1.0f),
				PartPose.ZERO
		);

		CubeListBuilder paw = CubeListBuilder.create().texOffs(28, 5).addBox(-0.75f, 0.0f, -0.75f, 1.5f, 1.5f, 1.5f);
		root.addOrReplaceChild("front_left_leg", paw, PartPose.offset(1.8f, 22.5f, -2.0f));
		root.addOrReplaceChild("front_right_leg", paw, PartPose.offset(-1.8f, 22.5f, -2.0f));
		root.addOrReplaceChild("back_left_leg", paw, PartPose.offset(1.8f, 22.5f, 2.0f));
		root.addOrReplaceChild("back_right_leg", paw, PartPose.offset(-1.8f, 22.5f, 2.0f));

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(HamsterRenderState state) {
		super.setupAnim(state);
		this.frontLeftLeg.visible = true;
		this.frontRightLeg.visible = true;
		this.backLeftLeg.visible = true;
		this.backRightLeg.visible = true;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

		float swing = state.running
				? Mth.cos(state.ageInTicks * 1.6f) * 1.1f
				: Mth.cos(state.walkAnimationPos * 1.1f) * 1.2f * state.walkAnimationSpeed;
		this.frontLeftLeg.xRot = swing;
		this.backRightLeg.xRot = swing;
		this.frontRightLeg.xRot = -swing;
		this.backLeftLeg.xRot = -swing;

		if (state.sleeping) {
			// Curled up flat on the belly, breathing slowly with the nose tucked down
			float breath = Mth.sin(state.ageInTicks * 0.09f) * 0.04f;
			this.body.y = 24.0f;
			this.body.yScale = 0.9f + breath;
			this.body.xScale = 1.06f + breath * 0.5f;
			this.head.y = 24.0f;
			this.head.z = -2.2f;
			this.head.xRot = 0.15f;
			this.head.yRot = 0.45f;
			tuckLegs();
		} else if (state.sitting) {
			// Upright on the haunches, washing its face now and then
			float wash = Math.max(0.0f, Mth.sin(state.ageInTicks * 0.05f)) * Mth.sin(state.ageInTicks * 0.8f) * 0.25f;
			this.body.xRot = -0.5f;
			this.body.y = 24.0f;
			this.head.y -= 1.9f;
			this.head.z += 0.8f;
			this.head.xRot += wash;
			this.frontLeftLeg.y -= 2.2f;
			this.frontRightLeg.y -= 2.2f;
			this.frontLeftLeg.z -= 1.0f;
			this.frontRightLeg.z -= 1.0f;
			this.frontLeftLeg.xRot = -1.2f + wash;
			this.frontRightLeg.xRot = -1.2f + wash;
		} else if (state.eating) {
			this.head.xRot = 0.35f + Mth.sin(state.ageInTicks * 0.9f) * 0.12f;
		} else if (state.running) {
			this.body.y += Mth.sin(state.ageInTicks * 1.6f) * 0.2f;
			this.head.xRot = -0.1f;
			this.head.yRot = 0.0f;
		}
	}

	private void tuckLegs() {
		this.frontLeftLeg.visible = false;
		this.frontRightLeg.visible = false;
		this.backLeftLeg.visible = false;
		this.backRightLeg.visible = false;
	}
}
