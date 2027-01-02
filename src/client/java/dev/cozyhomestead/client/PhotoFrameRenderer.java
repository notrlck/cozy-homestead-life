package dev.cozyhomestead.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cozyhomestead.home.FurnitureBlock;
import dev.cozyhomestead.home.PhotoFrameBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the photographed pet, pressed flat, in front of the frame's backdrop. */
public class PhotoFrameRenderer implements BlockEntityRenderer<PhotoFrameBlockEntity, PhotoFrameRenderer.PhotoRenderState> {
	private static final float PICTURE_DEPTH = 6.9f / 16.0f;
	private static final float PICTURE_FLOOR = -4.5f / 16.0f;
	/** The height a pet fills in the picture, in blocks. */
	private static final float PET_HEIGHT = 7.5f / 16.0f;
	private static final float MAX_SCALE = 0.75f;
	private static final float FLATNESS = 0.04f;

	private final EntityRenderDispatcher entityRenderer;

	public PhotoFrameRenderer(BlockEntityRendererProvider.Context context) {
		this.entityRenderer = context.entityRenderer();
	}

	@Override
	public PhotoRenderState createRenderState() {
		return new PhotoRenderState();
	}

	@Override
	public void extractRenderState(
			PhotoFrameBlockEntity frame,
			PhotoRenderState state,
			float partialTick,
			Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(frame, state, partialTick, cameraPosition, breakProgress);
		state.facing = frame.getBlockState().getValue(FurnitureBlock.FACING).toYRot();
		Entity portrait = frame.portrait();
		state.pet = null;
		if (portrait != null) {
			state.pet = entityRenderer.extractEntity(portrait, 0.0f);
			state.pet.lightCoords = state.lightCoords;
			state.pet.nameTag = null;
			state.pet.shadowPieces.clear();
			state.scale = Math.min(MAX_SCALE, PET_HEIGHT / Math.max(0.1f, portrait.getBbHeight()));
		}
	}

	@Override
	public void submit(PhotoRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.pet == null) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5f, 0.5f, 0.5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - state.facing));
		poseStack.translate(0.0f, PICTURE_FLOOR, PICTURE_DEPTH);
		poseStack.scale(state.scale, state.scale, state.scale * FLATNESS);
		poseStack.mulPose(Axis.YP.rotationDegrees(150.0f));
		entityRenderer.submit(state.pet, camera, 0.0, 0.0, 0.0, poseStack, collector);
		poseStack.popPose();
	}

	public static class PhotoRenderState extends BlockEntityRenderState {
		private float facing;
		private float scale;
		private @Nullable EntityRenderState pet;
	}
}
