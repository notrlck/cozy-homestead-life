package dev.cozyhomestead.shop;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Physical Homestead Coin item. Right-click to deposit the stack directly into your persistent Wallet.
 */
public class HomesteadCoinItem extends Item {
	public HomesteadCoinItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		int count = stack.getCount();
		if (count <= 0) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			CoinPurse.deposit(player, count);
			if (!player.getAbilities().instabuild) {
				stack.setCount(0);
			}
			level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 1.3f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.wallet.deposited", count, CoinPurse.count(player)));
		}
		return InteractionResult.SUCCESS;
	}
}
