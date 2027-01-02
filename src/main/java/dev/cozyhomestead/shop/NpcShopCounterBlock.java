package dev.cozyhomestead.shop;

import dev.cozyhomestead.home.FurnitureBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Job-site counter that employs a nearby villager as the matching {@link NpcShop} keeper.
 */
public class NpcShopCounterBlock extends FurnitureBlock {
	private final NpcShop shop;

	public NpcShopCounterBlock(Properties properties, NpcShop shop) {
		super(properties, Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0));
		this.shop = shop;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player instanceof ServerPlayer serverPlayer) {
			NpcShopService.open(serverPlayer, shop);
		}
		return InteractionResult.SUCCESS;
	}
}
