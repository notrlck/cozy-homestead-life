package dev.cozyhomestead.home;

import dev.cozyhomestead.pet.PetBonds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** Wall clock whose hands show the Overworld time of day. */
public class WallClockBlock extends FurnitureBlock implements EntityBlock {
	private static final int TICKS_PER_HOUR = 1000;
	/** A Minecraft day starts at six in the morning. */
	private static final int FIRST_HOUR = 6;

	public WallClockBlock(Properties properties) {
		super(properties, Block.box(4.0, 4.0, 13.5, 12.0, 12.0, 16.0));
	}

	/** Hours since midnight, 0 to 24. */
	public static float hours(Level level) {
		return (Math.floorMod(level.getDefaultClockTime(), 24000L) / (float) TICKS_PER_HOUR + FIRST_HOUR) % 24.0f;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WallClockBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide()) {
			float hours = hours(level);
			String time = String.format(Locale.ROOT, "%02d:%02d", (int) hours, (int) (hours % 1.0f * 60.0f));
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.wall_clock.time", time, PetBonds.today(level)));
		}
		return InteractionResult.SUCCESS;
	}
}
