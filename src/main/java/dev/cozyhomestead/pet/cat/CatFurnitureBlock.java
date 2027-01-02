package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
	private static final VoxelShape TOY_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0);

	/** What a cat gets out of using the block. */
	public enum Kind {
		SCRATCHING_POST(POST_SHAPE, 18, 4, "message.cozyhomestead.scratching_post.info"),
		BED(BED_SHAPE, 22, 0, "message.cozyhomestead.cat_bed.info"),
		TOY(TOY_SHAPE, 26, 0, "message.cozyhomestead.cat_toy.info");

		private final VoxelShape shape;
		private final int happiness;
		private final int cleanliness;
		private final String infoKey;

		Kind(VoxelShape shape, int happiness, int cleanliness, String infoKey) {
			this.shape = shape;
			this.happiness = happiness;
			this.cleanliness = cleanliness;
			this.infoKey = infoKey;
		}

		public int happiness() {
			return happiness;
		}

		public int cleanliness() {
			return cleanliness;
		}
	}

	private final Kind kind;

	public CatFurnitureBlock(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
	}

	public Kind kind() {
		return kind;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return kind.shape;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level instanceof ServerLevel serverLevel) {
			Cat occupant = kind == Kind.BED ? CatBeds.occupant(level, pos) : null;
			if (kind == Kind.BED && player.isShiftKeyDown()) {
				CatBeds.assignNext(serverLevel, pos, player);
			} else if (occupant != null) {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_bed.reserved", occupant.getDisplayName()));
			} else {
				player.sendOverlayMessage(Component.translatable(kind.infoKey));
			}
		}
		return InteractionResult.SUCCESS;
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
		if (kind != Kind.BED || !stack.is(HomesteadItems.PET_JOURNAL)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level instanceof ServerLevel serverLevel) {
			CatBeds.assignNext(serverLevel, pos, player);
		}
		return InteractionResult.SUCCESS;
	}
}
