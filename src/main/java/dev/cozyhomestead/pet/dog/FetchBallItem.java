package dev.cozyhomestead.pet.dog;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Ball to throw for a dog. It stays an ordinary item on the ground, so it can be picked up again without a dog. */
public class FetchBallItem extends Item {
	private static final double THROW_SPEED = 0.9;
	private static final int PICK_UP_DELAY = 40;
	private static final int COOLDOWN_TICKS = 20;

	public FetchBallItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel) {
			ItemEntity ball = new ItemEntity(level, player.getX(), player.getEyeY() - 0.2, player.getZ(), stack.copyWithCount(1));
			ball.setDeltaMovement(player.getLookAngle().scale(THROW_SPEED).add(0.0, 0.2, 0.0));
			ball.setThrower(player);
			ball.setPickUpDelay(PICK_UP_DELAY);
			level.addFreshEntity(ball);
			level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5f, 0.8f);
			player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
			// Also in creative mode, because the dog brings this very ball back
			stack.shrink(1);
		}
		return InteractionResult.SUCCESS;
	}
}
