package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Tip Jar / Shop Register that stores Homestead Coins earned from nearby Market Stalls
 * and converts between Homestead Coins and Emeralds.
 */
public class RegisterBlock extends Block implements EntityBlock {
	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 10.0, 13.0);

	public RegisterBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new RegisterBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof RegisterBlockEntity register)) {
			return InteractionResult.PASS;
		}
		// Exchange 1 Emerald -> Homestead Coins
		if (stack.is(Items.EMERALD)) {
			if (!level.isClientSide()) {
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				ItemStack coins = new ItemStack(HomesteadItems.HOMESTEAD_COIN, ShopEconomy.COINS_PER_EMERALD);
				if (!player.getInventory().add(coins)) {
					player.drop(coins, false);
				}
				level.playSound(null, pos, SoundEvents.VILLAGER_TRADE, SoundSource.BLOCKS, 0.8f, 1.1f);
				player.sendOverlayMessage(Component.translatable(
						"message.cozyhomestead.register.emerald_to_coins",
						ShopEconomy.COINS_PER_EMERALD
				));
			}
			return InteractionResult.SUCCESS;
		}

		// Exchange Homestead Coins -> 1 Emerald (when sneaking) or deposit coins into register
		if (stack.is(HomesteadItems.HOMESTEAD_COIN)) {
			if (!level.isClientSide()) {
				if (player.isShiftKeyDown() && stack.getCount() >= ShopEconomy.COINS_PER_EMERALD) {
					stack.shrink(ShopEconomy.COINS_PER_EMERALD);
					ItemStack emerald = new ItemStack(Items.EMERALD, 1);
					if (!player.getInventory().add(emerald)) {
						player.drop(emerald, false);
					}
					level.playSound(null, pos, SoundEvents.VILLAGER_TRADE, SoundSource.BLOCKS, 0.8f, 1.25f);
					player.sendOverlayMessage(Component.translatable(
							"message.cozyhomestead.register.coins_to_emerald",
							ShopEconomy.COINS_PER_EMERALD
					));
				} else {
					register.deposit(1, 0);
					if (!player.getAbilities().instabuild) {
						stack.shrink(1);
					}
					level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5f, 1.4f);
					player.sendOverlayMessage(Component.translatable("message.cozyhomestead.register.balance", register.getStoredCoins()));
				}
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RegisterBlockEntity register) {
			int withdrawn = register.withdrawAll();
			if (withdrawn > 0) {
				int remaining = withdrawn;
				while (remaining > 0) {
					int batch = Math.min(64, remaining);
					ItemStack coins = new ItemStack(HomesteadItems.HOMESTEAD_COIN, batch);
					if (!player.getInventory().add(coins)) {
						player.drop(coins, false);
					}
					remaining -= batch;
				}
				level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.8f, 1.15f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.register.withdrawn", withdrawn));
			} else {
				player.sendOverlayMessage(Component.translatable(
						"message.cozyhomestead.register.empty",
						register.getTipsCollected()
				));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof RegisterBlockEntity register) {
			int coins = register.withdrawAll();
			while (coins > 0) {
				int batch = Math.min(64, coins);
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
						new ItemStack(HomesteadItems.HOMESTEAD_COIN, batch));
				coins -= batch;
			}
		}
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}
}
