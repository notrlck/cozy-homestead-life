package dev.cozyhomestead.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cozyhomestead.pet.hamster.HamsterCageBlock;
import dev.cozyhomestead.pet.hamster.HamsterCageBlockEntity;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.pet.hamster.HamsterState;
import dev.cozyhomestead.pet.hamster.HamsterTunnelBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Shows the cage's hamster living its day: it strolls between its nest, food dish, and water bottle,
 * and sleeps in the nest at night. The routine follows the game time, so it needs no syncing.
 * A hamster that comes visiting is drawn on its way through the tunnels first.
 */
public class HamsterCageRenderer implements BlockEntityRenderer<HamsterCageBlockEntity, HamsterCageRenderer.CageRenderState> {
	private static final float SCALE = 0.62f;
	/** Height of a tube's floor and, measured from there, of its middle, in block pixels. */
	private static final float TUBE_FLOOR = 5.5f;
	private static final float TUBE_RADIUS = 2.5f;
	private static final int STAY_TICKS = 90;
	private static final int WALK_TICKS = 24;
	private static final int STOP_TICKS = STAY_TICKS + WALK_TICKS;

	/** Stops of the daily routine, in block pixels. Yaw 0 faces south. */
	private enum Stop {
		NEST(9.5f, 10.0f, 50.0f), DISH(7.5f, 8.5f, 45.0f), LOOKOUT(5.8f, 6.0f, 150.0f), BOTTLE(9.5f, 7.0f, 225.0f);

		private static final Stop[] ROUTE = values();

		private final float x;
		private final float z;
		private final float yaw;

		Stop(float x, float z, float yaw) {
			this.x = x;
			this.z = z;
			this.yaw = yaw;
		}
	}

	private final HamsterModel model;

	public HamsterCageRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new HamsterModel(context.bakeLayer(HamsterModel.LAYER_LOCATION));
	}

	@Override
	public CageRenderState createRenderState() {
		return new CageRenderState();
	}

	@Override
	public void extractRenderState(
			HamsterCageBlockEntity cage,
			CageRenderState state,
			float partialTick,
			Vec3 cameraPosition,
			@Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(cage, state, partialTick, cameraPosition, breakProgress);
		HamsterState occupant = cage.getOccupant();
		Level level = cage.getLevel();
		state.occupied = occupant != null && level != null;
		if (!state.occupied) {
			return;
		}
		HamsterRenderState hamster = state.hamster;
		hamster.variant = occupant.variant();
		// Offset per cage so neighbouring hamsters do not move in step
		int offset = Math.floorMod(cage.getBlockPos().hashCode(), STOP_TICKS * Stop.ROUTE.length);
		long tick = Math.floorMod(level.getGameTime() + offset, (long) STOP_TICKS * Stop.ROUTE.length);
		hamster.ageInTicks = tick + partialTick;
		hamster.walkAnimationSpeed = 0.0f;
		hamster.walkAnimationPos = hamster.ageInTicks;
		hamster.eating = false;
		state.pitch = 0.0f;
		if (placeInTunnel(cage, level, state, partialTick)) {
			return;
		}
		hamster.sleeping = HamsterEntity.isBedtime(level);
		state.floor = cage.getBeddingLevel() > 0 ? 3.3f : 2.0f;
		if (hamster.sleeping) {
			place(state, Stop.NEST.x, Stop.NEST.z, Stop.NEST.yaw);
			return;
		}

		int index = (int) (tick / STOP_TICKS);
		float time = hamster.ageInTicks - index * STOP_TICKS;
		Stop from = Stop.ROUTE[index];
		Stop to = Stop.ROUTE[(index + 1) % Stop.ROUTE.length];
		if (time < STAY_TICKS) {
			place(state, from.x, from.z, from.yaw);
			hamster.eating = from == Stop.DISH && cage.getFoodLevel() > 0 || from == Stop.BOTTLE && cage.getWaterLevel() > 0;
			hamster.sitting = from == Stop.LOOKOUT;
			return;
		}
		hamster.sitting = false;
		float progress = (time - STAY_TICKS) / WALK_TICKS;
		float heading = (float) (Mth.atan2(to.z - from.z, to.x - from.x) * Mth.RAD_TO_DEG) - 90.0f;
		float yaw = progress < 0.5f
				? Mth.rotLerp(Math.min(1.0f, progress * 4.0f), from.yaw, heading)
				: Mth.rotLerp(Math.max(0.0f, progress * 4.0f - 3.0f), heading, to.yaw);
		hamster.walkAnimationSpeed = 0.6f;
		place(state, Mth.lerp(progress, from.x, to.x), Mth.lerp(progress, from.z, to.z), yaw);
	}

	/** Returns false if the hamster is not on its way, or if its tunnel has been broken. */
	private static boolean placeInTunnel(HamsterCageBlockEntity cage, Level level, CageRenderState state, float partialTick) {
		List<BlockPos> route = cage.getArrivalRoute();
		float walked = (level.getGameTime() - cage.getArrivalStart() + partialTick) / HamsterCageBlockEntity.TICKS_PER_BLOCK;
		int index = (int) walked;
		if (walked < 0.0f || index >= route.size() - 1) {
			return false;
		}
		BlockPos from = route.get(index);
		BlockPos to = route.get(index + 1);
		BlockPos here = walked - index < 0.5f ? from : to;
		if (!(level.getBlockState(here).getBlock() instanceof HamsterTunnelBlock || level.getBlockState(here).getBlock() instanceof HamsterCageBlock)) {
			return false;
		}
		Vec3 spot = Vec3.atLowerCornerOf(from.subtract(cage.getBlockPos())).lerp(Vec3.atLowerCornerOf(to.subtract(cage.getBlockPos())), walked - index);
		Direction direction = Direction.getApproximateNearest(Vec3.atLowerCornerOf(to.subtract(from)));
		Direction previous = index == 0 ? direction
				: Direction.getApproximateNearest(Vec3.atLowerCornerOf(from.subtract(route.get(index - 1))));
		float turn = Math.min(1.0f, (walked - index) * 2.0f);
		// Straight up or down has no yaw of its own, so the hamster keeps the last one
		float yaw = heading(route, index);
		place(state, 8.0f + (float) spot.x * 16.0f, 8.0f + (float) spot.z * 16.0f, Mth.rotLerp(turn, heading(route, Math.max(0, index - 1)), yaw));
		state.floor = TUBE_FLOOR + (float) spot.y * 16.0f;
		state.pitch = Mth.lerp(turn, previous.getStepY() * 90.0f, direction.getStepY() * 90.0f);
		state.hamster.sleeping = false;
		state.hamster.sitting = false;
		state.hamster.walkAnimationSpeed = 0.8f;
		state.lightCoords = LightCoordsUtil.getLightCoords(level, here);
		return true;
	}

	private static float heading(List<BlockPos> route, int index) {
		for (int i = index; i >= 0; i--) {
			BlockPos step = route.get(i + 1).subtract(route.get(i));
			if (step.getY() == 0) {
				return (float) (Mth.atan2(step.getZ(), step.getX()) * Mth.RAD_TO_DEG) - 90.0f;
			}
		}
		return 0.0f;
	}

	private static void place(CageRenderState state, float x, float z, float yaw) {
		state.x = x;
		state.z = z;
		state.yaw = yaw;
	}

	/** A visitor on its way is drawn outside the cage's own block. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public void submit(CageRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.occupied) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(state.x / 16.0f, state.floor / 16.0f, state.z / 16.0f);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - state.yaw));
		if (state.pitch != 0.0f) {
			poseStack.translate(0.0f, TUBE_RADIUS / 16.0f, 0.0f);
			poseStack.mulPose(Axis.XP.rotationDegrees(state.pitch));
			poseStack.translate(0.0f, -TUBE_RADIUS / 16.0f, 0.0f);
		}
		// Entity models are authored upside down with their feet at y = 1.5
		poseStack.scale(-SCALE, -SCALE, SCALE);
		poseStack.translate(0.0f, -1.501f, 0.0f);
		collector.submitModel(model, state.hamster, poseStack, HamsterRenderer.textureFor(state.hamster.variant),
				state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		poseStack.popPose();
	}

	public static class CageRenderState extends BlockEntityRenderState {
		private final HamsterRenderState hamster = new HamsterRenderState();
		private boolean occupied;
		private float x;
		private float z;
		private float yaw;
		private float floor;
		private float pitch;
	}
}
