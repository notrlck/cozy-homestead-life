package dev.cozyhomestead.pet.cat;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cozy cat enrichment furniture (Scratching Post or Cat Bed).
 * Cats seek out nearby furniture to restore happiness and stay closer to home.
 */
public class CatFurnitureBlock extends Block {
	private static final VoxelShape POST_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
	private static final VoxelShape BED_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0);

	private final boolean scratchingPost;

	public CatFurnitureBlock(Properties properties, boolean scratchingPost) {
		super(properties);
		this.scratchingPost = scratchingPost;
	}

	public boolean isScratchingPost() {
		return scratchingPost;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return scratchingPost ? POST_SHAPE : BED_SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide()) {
			String key = scratchingPost
					? "message.cozyhomestead.scratching_post.info"
					: "message.cozyhomestead.cat_bed.info";
			player.sendOverlayMessage(Component.translatable(key));
		}
		return InteractionResult.SUCCESS;
	}
}
