package dev.cozyhomestead.cooking;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Interactive Cooking Skillet block-entity station.
 * Place over a campfire, smoker, furnace, or magma block to cook recipes with quality tiers.
 */
public class SkilletBlock extends Block implements EntityBlock {
	public static final BooleanProperty COOKING = BooleanProperty.create("cooking");
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0);

	public SkilletBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(COOKING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(COOKING);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SkilletBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return type == HomesteadBlockEntities.SKILLET
				? (lvl, p, st, be) -> SkilletBlockEntity.serverTick(lvl, p, st, (SkilletBlockEntity) be)
				: null;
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
		if (!(level.getBlockEntity(pos) instanceof SkilletBlockEntity skillet)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (skillet.hasFinishedDish()) {
			ItemStack dish = skillet.takeOutput();
			if (!player.getInventory().add(dish)) {
				player.drop(dish, false);
			}
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.skillet.collected",
					dish.getHoverName(),
					CozyMealItem.getQuality(dish).displayBadge()
			));
			return InteractionResult.SUCCESS;
		}

		if (skillet.tryAddIngredient(stack)) {
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			level.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6f, 1.25f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.skillet.added",
					skillet.getIngredientCount(),
					SkilletBlockEntity.INGREDIENT_SLOTS
			));
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof SkilletBlockEntity skillet)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (skillet.hasFinishedDish()) {
			ItemStack dish = skillet.takeOutput();
			if (!player.getInventory().add(dish)) {
				player.drop(dish, false);
			}
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.skillet.collected",
					dish.getHoverName(),
					CozyMealItem.getQuality(dish).displayBadge()
			));
			return InteractionResult.SUCCESS;
		}

		if (player.isShiftKeyDown()) {
			ItemStack removed = skillet.popLastIngredient();
			if (!removed.isEmpty()) {
				if (!player.getInventory().add(removed)) {
					player.drop(removed, false);
				}
				return InteractionResult.SUCCESS;
			}
		}

		boolean heated = skillet.isHeated(level);
		player.sendOverlayMessage(Component.translatable(
				heated ? "message.cozyhomestead.skillet.status_heated" : "message.cozyhomestead.skillet.status_cold",
				skillet.getIngredientCount(),
				skillet.getCookPercent()
		));
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof SkilletBlockEntity skillet) {
			for (ItemStack stack : skillet.drainAllItems()) {
				if (!stack.isEmpty()) {
					Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
				}
			}
		}
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}
}
