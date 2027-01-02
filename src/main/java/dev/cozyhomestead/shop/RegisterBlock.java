package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.network.OpenRegisterPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
				CoinPurse.deposit(player, ShopEconomy.COINS_PER_EMERALD);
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
				CoinPurse.deposit(player, withdrawn);
				level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.8f, 1.15f);
			}
			if (player instanceof ServerPlayer serverPlayer) {
				ServerPlayNetworking.send(serverPlayer, new OpenRegisterPayload(withdrawn, register.getTipsCollected()));
			}
		}
		return InteractionResult.SUCCESS;
	}
}
