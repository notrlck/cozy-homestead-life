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
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;

		float swing = Mth.cos(state.walkAnimationPos * 1.1f) * 1.2f * state.walkAnimationSpeed;
		this.frontLeftLeg.xRot = swing;
		this.backRightLeg.xRot = swing;
		this.frontRightLeg.xRot = -swing;
		this.backLeftLeg.xRot = -swing;
		this.body.y = state.sitting ? 23.4f : 23.0f;
	}
}
