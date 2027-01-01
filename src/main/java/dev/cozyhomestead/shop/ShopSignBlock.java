package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Interactive Open/Closed Shop Sign that toggles all nearby Market Stalls within an 8-block radius.
 */
public class ShopSignBlock extends Block {
	public static final BooleanProperty OPEN = BooleanProperty.create("open");
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 6.0, 14.0, 14.0, 10.0);

	public ShopSignBlock(Properties properties) {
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
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide()) {
			boolean nextOpen = !state.getValue(OPEN);
			level.setBlock(pos, state.setValue(OPEN, nextOpen), Block.UPDATE_ALL);

			int updatedStalls = 0;
			for (BlockPos scan : BlockPos.betweenClosed(pos.offset(-8, -3, -8), pos.offset(8, 3, 8))) {
				if (level.getBlockEntity(scan) instanceof MarketStallBlockEntity stall) {
					if (stall.getOwnerUuid() == null) {
						stall.setOwnerUuid(player.getUUID());
					}
					stall.setOpen(nextOpen);
					updatedStalls++;
				}
			}

			level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.7f, nextOpen ? 1.3f : 0.8f);
			player.sendOverlayMessage(Component.translatable(
					nextOpen ? "message.cozyhomestead.shop_sign.opened" : "message.cozyhomestead.shop_sign.closed",
					updatedStalls
			));
			if (nextOpen && player instanceof ServerPlayer serverPlayer) {
				HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.SHOP_OPEN_SHOP);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
