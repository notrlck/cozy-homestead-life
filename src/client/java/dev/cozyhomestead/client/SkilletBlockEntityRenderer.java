package dev.cozyhomestead.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cozyhomestead.cooking.SkilletBlock;
import dev.cozyhomestead.cooking.SkilletBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders live 3D cooking ingredients and plated finished dishes inside the Cast-Iron Skillet.
 */
public class SkilletBlockEntityRenderer implements BlockEntityRenderer<SkilletBlockEntity, SkilletBlockEntityRenderer.SkilletRenderState> {
	private static final float[][] TWO_SLOT_OFFSETS = {
			{-0.14f, -0.02f, 22.0f},
			{0.14f, 0.03f, -28.0f}
	};
	private static final float[][] THREE_SLOT_OFFSETS = {
			{0.0f, -0.14f, 16.0f},
			{-0.15f, 0.11f, -34.0f},
			{0.15f, 0.10f, 126.0f}
	};

	private final ItemModelResolver itemModelResolver;

	public SkilletBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public SkilletRenderState createRenderState() {
		return new SkilletRenderState();
	}

	@Override
	public void extractRenderState(
			SkilletBlockEntity skillet,
			SkilletRenderState state,
			float partialTick,
			Vec3 cameraPosition,
			@Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(skillet, state, partialTick, cameraPosition, breakProgress);

		BlockState blockState = skillet.getBlockState();
		state.facing = blockState.hasProperty(SkilletBlock.FACING)
				? blockState.getValue(SkilletBlock.FACING)
				: Direction.NORTH;
		state.cooking = blockState.hasProperty(SkilletBlock.COOKING) && blockState.getValue(SkilletBlock.COOKING);
		state.ready = blockState.hasProperty(SkilletBlock.READY) && blockState.getValue(SkilletBlock.READY);

		Level level = skillet.getLevel();
		state.animTime = level != null ? (level.getGameTime() + partialTick) : 0.0f;

		int seed = (int) skillet.getBlockPos().asLong();
		state.ingredients.clear();
		state.finishedDish.clear();

		ItemStack finished = skillet.getFinishedDish();
		if (!finished.isEmpty()) {
			itemModelResolver.updateForTopItem(
					state.finishedDish,
					finished,
					ItemDisplayContext.FIXED,
					level,
					null,
					seed + 17
			);
			return;
		}

		List<ItemStack> ingredients = skillet.getRenderIngredients();
		for (int i = 0; i < ingredients.size(); i++) {
			ItemStackRenderState itemState = new ItemStackRenderState();
			itemModelResolver.updateForTopItem(
					itemState,
					ingredients.get(i),
					ItemDisplayContext.FIXED,
					level,
					null,
					seed + i
			);
			if (!itemState.isEmpty()) {
				state.ingredients.add(itemState);
			}
		}
	}

	@Override
	public void submit(
			SkilletRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector,
			CameraRenderState cameraRenderState
	) {
		if (state.finishedDish.isEmpty() && state.ingredients.isEmpty()) {
			return;
		}

		poseStack.pushPose();
		poseStack.translate(0.5f, 0.0f, 0.5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot()));

		if (!state.finishedDish.isEmpty()) {
			// Finished hot dish resting proudly in the center of the skillet
			float bob = (float) Math.sin(state.animTime * 0.10f) * 0.008f;
			poseStack.pushPose();
			poseStack.translate(0.0f, 0.21f + bob, 0.0f);
			poseStack.mulPose(Axis.YP.rotationDegrees(18.0f));
			poseStack.mulPose(Axis.XP.rotationDegrees(58.0f));
			poseStack.scale(0.58f, 0.58f, 0.58f);
			state.finishedDish.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		} else {
			int count = state.ingredients.size();
			for (int i = 0; i < count; i++) {
				ItemStackRenderState itemState = state.ingredients.get(i);
				float ox;
				float oz;
				float rotY;
				if (count == 1) {
					ox = 0.0f;
					oz = 0.0f;
					rotY = 18.0f;
				} else if (count == 2) {
					ox = TWO_SLOT_OFFSETS[i][0];
					oz = TWO_SLOT_OFFSETS[i][1];
					rotY = TWO_SLOT_OFFSETS[i][2];
				} else {
					int idx = Math.min(i, THREE_SLOT_OFFSETS.length - 1);
					ox = THREE_SLOT_OFFSETS[idx][0];
					oz = THREE_SLOT_OFFSETS[idx][1];
					rotY = THREE_SLOT_OFFSETS[idx][2];
				}

				float baseY = state.cooking ? 0.165f : 0.095f;
				float sizzleBob = state.cooking
						? (float) Math.abs(Math.sin(state.animTime * 0.42f + i * 2.1f)) * 0.018f
						: 0.0f;
				float sizzleTilt = state.cooking
						? (float) Math.sin(state.animTime * 0.35f + i * 1.7f) * 4.5f
						: 0.0f;

				poseStack.pushPose();
				poseStack.translate(ox, baseY + i * 0.014f + sizzleBob, oz);
				poseStack.mulPose(Axis.YP.rotationDegrees(rotY + sizzleTilt));
				poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
				poseStack.scale(0.40f, 0.40f, 0.40f);
				itemState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}

		poseStack.popPose();
	}

	public static class SkilletRenderState extends BlockEntityRenderState {
		public Direction facing = Direction.NORTH;
		public boolean cooking = false;
		public boolean ready = false;
		public float animTime = 0.0f;
		public final List<ItemStackRenderState> ingredients = new ArrayList<>();
		public final ItemStackRenderState finishedDish = new ItemStackRenderState();
	}
}
