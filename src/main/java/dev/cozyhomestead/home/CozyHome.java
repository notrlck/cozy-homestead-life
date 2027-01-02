package dev.cozyhomestead.home;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadConfig;
import dev.cozyhomestead.HomesteadTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/**
 * The "Cozy Home" aura: near enough furniture, needs drain at half speed and a short buff arrives now and then.
 */
public final class CozyHome {
	public static final int BLOCKS_NEEDED = 4;
	private static final int RADIUS = 6;
	private static final int HEIGHT = 3;
	private static final int SCAN_INTERVAL = 100;
	private static final int BUFF_INTERVAL = 1200;
	/** Sitting or sleeping brings the buff twice as often. */
	private static final int RESTING_BUFF_INTERVAL = 600;

	private CozyHome() {
	}

	public static boolean isCozy(Player player) {
		return player.getAttachedOrElse(HomesteadAttachments.COZY_HOME, false);
	}

	public static void tick(ServerPlayer player) {
		if (player.tickCount % SCAN_INTERVAL != 0) {
			return;
		}
		boolean cozy = HomesteadConfig.get().cozyHomeAura() && hasEnoughDecor(player);
		if (cozy != isCozy(player)) {
			player.setAttached(HomesteadAttachments.COZY_HOME, cozy);
		}
		boolean resting = player.isSleeping() || player.getVehicle() instanceof SeatEntity;
		if (cozy && player.tickCount % (resting ? RESTING_BUFF_INTERVAL : BUFF_INTERVAL) == 0) {
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));
			player.addEffect(new MobEffectInstance(MobEffects.LUCK, 600, 0, true, false, true));
		}
	}

	private static boolean hasEnoughDecor(ServerPlayer player) {
		BlockPos center = player.blockPosition();
		int found = 0;
		for (BlockPos pos : BlockPos.betweenClosed(
				center.offset(-RADIUS, -HEIGHT, -RADIUS), center.offset(RADIUS, HEIGHT, RADIUS))) {
			if (player.level().getBlockState(pos).is(HomesteadTags.Blocks.COZY_HOME_DECOR) && ++found >= BLOCKS_NEEDED) {
				return true;
			}
		}
		return false;
	}
}
