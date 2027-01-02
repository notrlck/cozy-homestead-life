package dev.cozyhomestead.cooking;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Cast-iron & brick Cozy Kitchen Stove that heats a {@link SkilletBlock} placed on top of it
 * and grants the cozy heat quality bonus. Its oven bakes up to three ingredients put in by hand.
 * Right-click with an empty hand to take out a finished bake or to toggle the fire.
 */
public class CozyStoveBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	public CozyStoveBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(LIT, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LIT);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(LIT, true);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CozyStoveBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return !level.isClientSide() && type == HomesteadBlockEntities.COZY_STOVE
				? (lvl, p, st, be) -> SkilletBlockEntity.serverTick(lvl, p, st, (CozyStoveBlockEntity) be)
				: null;
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof CozyStoveBlockEntity oven)
				|| oven.hasFinishedDish()
				|| !CozyStoveBlockEntity.isBakingIngredient(serverLevel, stack)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (oven.tryAddIngredient(stack)) {
			stack.consume(1, player);
			level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6f, 0.9f);
			player.sendOverlayMessage(Component.translatable(
					state.getValue(LIT) ? "message.cozyhomestead.stove.added" : "message.cozyhomestead.stove.added_cold",
					oven.getIngredientCount(), SkilletBlockEntity.INGREDIENT_SLOTS));
		} else {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.stove.baking", oven.getCookPercent()));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide()) {
			if (level.getBlockEntity(pos) instanceof CozyStoveBlockEntity oven) {
				if (oven.hasFinishedDish()) {
					SkilletBlock.serve(level, pos, player, oven);
					return InteractionResult.SUCCESS;
				}
				ItemStack removed = player.isShiftKeyDown() ? oven.popLastIngredient() : ItemStack.EMPTY;
				if (!removed.isEmpty()) {
					if (!player.getInventory().add(removed)) {
						player.drop(removed, false);
					}
					return InteractionResult.SUCCESS;
				}
			}
			boolean lit = !state.getValue(LIT);
			level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
			level.playSound(null, pos,
					lit ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRE_EXTINGUISH,
					SoundSource.BLOCKS, 0.5f, lit ? 1.1f : 1.4f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		if (random.nextDouble() < 0.08) {
			level.playLocalSound(
					pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
					SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.45f, 1.0f, false);
		}
		if (level.getBlockEntity(pos) instanceof CozyStoveBlockEntity oven) {
			if (oven.hasFinishedDish() && random.nextInt(3) == 0) {
				level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble(), 0.0, 0.02, 0.0);
			} else if (oven.getIngredientCount() > 0 && random.nextInt(3) == 0) {
				level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0.0, 0.03, 0.0);
			}
		}
		Direction facing = state.getValue(FACING);
		double cx = pos.getX() + 0.5;
		double cy = pos.getY() + 0.35 + random.nextDouble() * 0.2;
		double cz = pos.getZ() + 0.5;
		double frontOffset = 0.52;
		double sideOffset = (random.nextDouble() - 0.5) * 0.36;
		double fx = cx + facing.getStepX() * frontOffset + facing.getStepZ() * sideOffset;
		double fz = cz + facing.getStepZ() * frontOffset + facing.getStepX() * sideOffset;
		if (random.nextInt(3) == 0) {
			level.addParticle(ParticleTypes.FLAME, fx, cy, fz, 0.0, 0.005, 0.0);
		}
		if (random.nextInt(4) == 0) {
			level.addParticle(ParticleTypes.SMOKE, cx + (random.nextDouble() - 0.5) * 0.3, pos.getY() + 1.04, cz + (random.nextDouble() - 0.5) * 0.3, 0.0, 0.015, 0.0);
		}
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}
}
