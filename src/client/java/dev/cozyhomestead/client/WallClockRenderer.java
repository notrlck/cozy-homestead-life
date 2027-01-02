package dev.cozyhomestead.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.home.FurnitureBlock;
import dev.cozyhomestead.home.WallClockBlock;
import dev.cozyhomestead.home.WallClockBlockEntity;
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
import net.minecraft.util.Unit;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the clock's two hands. */
public class WallClockRenderer implements BlockEntityRenderer<WallClockBlockEntity, WallClockRenderer.ClockRenderState> {
	public static final ModelLayerLocation HOUR_HAND = new ModelLayerLocation(HomesteadConstants.id("wall_clock"), "hour");
	public static final ModelLayerLocation MINUTE_HAND = new ModelLayerLocation(HomesteadConstants.id("wall_clock"), "minute");
	private static final Identifier TEXTURE = HomesteadConstants.id("textures/block/cozy_wood_dark.png");
	/** Just in front of the dial, as seen from the block's center. */
	private static final float DIAL_DEPTH = 5.35f / 16.0f;

	private final Model.Simple hourHand;
	private final Model.Simple minuteHand;

	public WallClockRenderer(BlockEntityRendererProvider.Context context) {
		this.hourHand = new Model.Simple(context.bakeLayer(HOUR_HAND), RenderTypes::entityCutout);
		this.minuteHand = new Model.Simple(context.bakeLayer(MINUTE_HAND), RenderTypes::entityCutout);
	}

	public static LayerDefinition createHand(float width, float length) {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("hand",
				CubeListBuilder.create().addBox(-width / 2.0f, -width / 2.0f, 0.0f, width, length, 0.1f), PartPose.ZERO);
		return LayerDefinition.create(mesh, 16, 16);
	}

	@Override
	public ClockRenderState createRenderState() {
		return new ClockRenderState();
	}

	@Override
	public void extractRenderState(
			WallClockBlockEntity clock,
			ClockRenderState state,
			float partialTick,
			Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(clock, state, partialTick, cameraPosition, breakProgress);
		state.facing = clock.getBlockState().getValue(FurnitureBlock.FACING).toYRot();
		state.hours = clock.getLevel() == null ? 0.0f : WallClockBlock.hours(clock.getLevel());
	}

	@Override
	public void submit(ClockRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - state.facing));
		poseStack.translate(0.0f, 0.0f, DIAL_DEPTH);
		submitHand(hourHand, state.hours % 12.0f * 30.0f, state, poseStack, collector);
		poseStack.translate(0.0f, 0.0f, -0.15f / 16.0f);
		submitHand(minuteHand, state.hours % 1.0f * 360.0f, state, poseStack, collector);
		poseStack.popPose();
	}

	private static void submitHand(Model.Simple hand, float angle, ClockRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
		poseStack.pushPose();
		poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
		collector.submitModel(hand, Unit.INSTANCE, poseStack, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		poseStack.popPose();
	}

	public static class ClockRenderState extends BlockEntityRenderState {
		private float facing;
		private float hours;
	}
}
