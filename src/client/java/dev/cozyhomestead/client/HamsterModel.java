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
						.texOffs(0, 11)
						.addBox(-1.0f, -2.5f, 3.5f, 2.0f, 2.0f, 1.0f),
				PartPose.offset(0.0f, 23.0f, 0.0f)
		);

		PartDefinition head = root.addOrReplaceChild(
				"head",
				CubeListBuilder.create()
						.texOffs(18, 0)
						.addBox(-2.5f, -3.5f, -3.0f, 5.0f, 3.5f, 3.5f),
				PartPose.offset(0.0f, 22.5f, -3.0f)
		);

		head.addOrReplaceChild(
				"left_ear",
				CubeListBuilder.create().texOffs(18, 8).addBox(1.2f, -4.7f, -1.5f, 1.5f, 1.5f, 1.0f),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"right_ear",
				CubeListBuilder.create().texOffs(24, 8).addBox(-2.7f, -4.7f, -1.5f, 1.5f, 1.5f, 1.0f),
				PartPose.ZERO
		);

		CubeListBuilder paw = CubeListBuilder.create().texOffs(8, 11).addBox(-0.75f, 0.0f, -0.75f, 1.5f, 1.5f, 1.5f);
		root.addOrReplaceChild("front_left_leg", paw, PartPose.offset(1.8f, 22.5f, -2.0f));
		root.addOrReplaceChild("front_right_leg", paw, PartPose.offset(-1.8f, 22.5f, -2.0f));
		root.addOrReplaceChild("back_left_leg", paw, PartPose.offset(1.8f, 22.5f, 2.0f));
		root.addOrReplaceChild("back_right_leg", paw, PartPose.offset(-1.8f, 22.5f, 2.0f));

		return LayerDefinition.create(mesh, 32, 16);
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
