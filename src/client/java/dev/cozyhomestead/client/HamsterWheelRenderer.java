package dev.cozyhomestead.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.pet.hamster.HamsterWheelBlockEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Turns the open running wheel; the stand is a normal block model. */
public class HamsterWheelRenderer implements BlockEntityRenderer<HamsterWheelBlockEntity, HamsterWheelRenderer.WheelRenderState> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(HomesteadConstants.id("hamster_wheel"), "main");
	private static final Identifier TEXTURE = HomesteadConstants.id("textures/entity/hamster_wheel.png");
	private static final int SEGMENTS = 12;

	private final Model.Simple model;

	public HamsterWheelRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new Model.Simple(context.bakeLayer(LAYER_LOCATION), RenderTypes::entityCutout);
	}

	/** A ring of rungs between two rims, with spokes on the side of the stand only. */
	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		for (int i = 0; i < SEGMENTS; i++) {
			CubeListBuilder segment = CubeListBuilder.create()
					.texOffs(0, 0).addBox(-3.0f, -7.5f, -1.0f, 6.0f, 0.5f, 2.0f)
					.texOffs(0, 8).addBox(-3.5f, -7.5f, -2.0f, 0.5f, 1.0f, 4.0f)
					.texOffs(0, 8).addBox(3.0f, -7.5f, -2.0f, 0.5f, 1.0f, 4.0f);
			if (i % 2 == 0) {
				segment.texOffs(16, 8).addBox(-3.5f, -6.5f, -0.5f, 0.5f, 6.5f, 1.0f);
			}
			mesh.getRoot().addOrReplaceChild("segment_" + i, segment, PartPose.rotation(Mth.TWO_PI * i / SEGMENTS, 0.0f, 0.0f));
		}
		return LayerDefinition.create(mesh, 32, 16);
	}

	@Override
	public WheelRenderState createRenderState() {
		return new WheelRenderState();
	}

	@Override
	public void extractRenderState(
			HamsterWheelBlockEntity wheel,
			WheelRenderState state,
			float partialTick,
			Vec3 cameraPosition,
			@Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(wheel, state, partialTick, cameraPosition, breakProgress);
		state.angle = wheel.getWheelAngle(partialTick);
	}

	@Override
	public void submit(WheelRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(8.5f / 16.0f, 0.5f, 0.5f);
		poseStack.mulPose(Axis.XP.rotationDegrees(state.angle));
		collector.submitModel(model, Unit.INSTANCE, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		poseStack.popPose();
	}

	public static class WheelRenderState extends BlockEntityRenderState {
		private float angle;
	}
}
