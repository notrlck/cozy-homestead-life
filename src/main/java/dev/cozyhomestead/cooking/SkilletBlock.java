package dev.cozyhomestead.cooking;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Interactive Cooking Skillet block-entity station.
 * Place over a campfire, smoker, furnace, or magma block to cook recipes with quality tiers.
 */
public class SkilletBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty COOKING = BooleanProperty.create("cooking");
	public static final BooleanProperty READY = BooleanProperty.create("ready");
	private static final VoxelShape SHAPE = Block.box(1.5, 0.0, 1.5, 14.5, 3.2, 14.5);

	public SkilletBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(COOKING, false)
				.setValue(READY, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, COOKING, READY);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double cx = pos.getX() + 0.5;
		double cy = pos.getY() + 0.22;
		double cz = pos.getZ() + 0.5;

		if (state.getValue(COOKING)) {
			// Gentle cozy rising steam and sizzle smoke
			if (random.nextInt(2) == 0) {
				level.addParticle(
						ParticleTypes.SMOKE,
						cx + (random.nextDouble() - 0.5) * 0.34,
						cy + 0.06,
						cz + (random.nextDouble() - 0.5) * 0.34,
						0.0,
						0.025 + random.nextDouble() * 0.015,
						0.0
				);
			}
			if (random.nextInt(3) == 0) {
				level.addParticle(
						ParticleTypes.CAMPFIRE_COSY_SMOKE,
						cx + (random.nextDouble() - 0.5) * 0.24,
						cy + 0.14,
						cz + (random.nextDouble() - 0.5) * 0.24,
						(random.nextDouble() - 0.5) * 0.004,
						0.032,
						(random.nextDouble() - 0.5) * 0.004
				);
			}
			// Subtle warm ember shimmer under the cast-iron rim
			if (random.nextInt(4) == 0) {
				level.addParticle(
						ParticleTypes.FLAME,
						cx + (random.nextDouble() - 0.5) * 0.36,
						pos.getY() + 0.04,
						cz + (random.nextDouble() - 0.5) * 0.36,
						0.0,
						0.008,
						0.0
				);
			}
			// Aromatic herb shimmer when culinary herbs or lavender are simmering
			if (random.nextInt(5) == 0
					&& level.getBlockEntity(pos) instanceof SkilletBlockEntity skillet
					&& skillet.hasAromaticIngredient()) {
				level.addParticle(
						ParticleTypes.HAPPY_VILLAGER,
						cx + (random.nextDouble() - 0.5) * 0.32,
						cy + 0.18,
						cz + (random.nextDouble() - 0.5) * 0.32,
						0.0,
						0.03,
						0.0
				);
			}
		} else if (state.getValue(READY)) {
			// Appetizing gentle steam & golden finished-dish glint
			if (random.nextInt(3) == 0) {
				level.addParticle(
						ParticleTypes.SMOKE,
						cx + (random.nextDouble() - 0.5) * 0.2,
						cy + 0.14,
						cz + (random.nextDouble() - 0.5) * 0.2,
						0.0,
						0.02,
						0.0
				);
			}
			if (random.nextInt(7) == 0) {
				level.addParticle(
						ParticleTypes.WAX_ON,
						cx + (random.nextDouble() - 0.5) * 0.3,
						cy + 0.22,
						cz + (random.nextDouble() - 0.5) * 0.3,
						0.0,
						0.02,
						0.0
				);
			}
		}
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
			FoodQuality quality = CozyMealItem.getQuality(dish);
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.skillet.collected",
					dish.getHoverName(),
					quality.displayBadge()
			));
			awardKitchenAdvancements(player, quality);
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
			FoodQuality quality = CozyMealItem.getQuality(dish);
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.skillet.collected",
					dish.getHoverName(),
					quality.displayBadge()
			));
			awardKitchenAdvancements(player, quality);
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

	private static void awardKitchenAdvancements(Player player, FoodQuality quality) {
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return;
		}
		HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.KITCHEN_FIRST_COOK);
		if (quality == FoodQuality.COZY || quality == FoodQuality.ARTISANAL) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.KITCHEN_COZY_DISH);
		}
		if (quality == FoodQuality.ARTISANAL) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.KITCHEN_ARTISANAL_DISH);
		}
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
