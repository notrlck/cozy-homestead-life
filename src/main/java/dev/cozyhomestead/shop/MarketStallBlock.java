package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadBlockEntities;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.network.OpenMarketStallPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Player-run Market Stall / Display Counter with 4 stocked slots, per-slot prices, and Open/Closed state.
 */
public class MarketStallBlock extends Block implements EntityBlock {
	public static final BooleanProperty OPEN = BooleanProperty.create("open");
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);

	public MarketStallBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(OPEN, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(OPEN);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MarketStallBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide() && placer instanceof Player player
				&& level.getBlockEntity(pos) instanceof MarketStallBlockEntity stall) {
			stall.setOwnerUuid(player.getUUID());
		}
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
		if (!(level.getBlockEntity(pos) instanceof MarketStallBlockEntity stall)) {
			return InteractionResult.PASS;
		}
		if (stack.is(HomesteadItems.SHOP_LEDGER)) {
			if (player instanceof ServerPlayer serverPlayer) {
				openStallScreen(serverPlayer, pos, stall);
			}
			return InteractionResult.SUCCESS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (stall.getOwnerUuid() == null) {
			stall.setOwnerUuid(player.getUUID());
		}

		int slot = stall.tryStockItem(stack);
		if (slot >= 0) {
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.15f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.market_stall.stocked",
					stall.getSlot(slot).getHoverName(),
					slot + 1,
					stall.getPrice(slot)
			));
			return InteractionResult.SUCCESS;
		}

		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.market_stall.full"));
		return InteractionResult.CONSUME;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof MarketStallBlockEntity stall)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (player.isShiftKeyDown() && player instanceof ServerPlayer serverPlayer) {
			openStallScreen(serverPlayer, pos, stall);
			return InteractionResult.SUCCESS;
		}

		int coins = stall.withdrawFallbackCoins();
		if (coins > 0) {
			ItemStack coinStack = new ItemStack(HomesteadItems.HOMESTEAD_COIN, coins);
			if (!player.getInventory().add(coinStack)) {
				player.drop(coinStack, false);
			}
			level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.7f, 1.2f);
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.market_stall.collected_coins", coins));
			return InteractionResult.SUCCESS;
		}

		ItemStack removed = stall.popLastStockedItem();
		if (!removed.isEmpty()) {
			if (!player.getInventory().add(removed)) {
				player.drop(removed, false);
			}
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.0f);
			return InteractionResult.SUCCESS;
		}

		if (player instanceof ServerPlayer serverPlayer) {
			openStallScreen(serverPlayer, pos, stall);
		}
		return InteractionResult.SUCCESS;
	}

	private static void openStallScreen(ServerPlayer player, BlockPos pos, MarketStallBlockEntity stall) {
		ServerPlayNetworking.send(player, stall.toOpenPayload(pos));
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof MarketStallBlockEntity stall) {
			for (int i = 0; i < MarketStallBlockEntity.SLOT_COUNT; i++) {
				ItemStack stack = stall.getSlot(i);
				if (!stack.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
				}
			}
			int coins = stall.withdrawFallbackCoins();
			if (coins > 0) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
						new ItemStack(HomesteadItems.HOMESTEAD_COIN, coins));
			}
		}
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}
}
