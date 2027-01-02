package dev.cozyhomestead.pet.hamster;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlockEntities;
import dev.cozyhomestead.HomesteadComponents;
import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * Interactive Hamster Cage enclosure with bedding, water bottle, food dish, and housed hamster persistence.
 */
public class HamsterCageBlock extends Block implements EntityBlock {
	public static final BooleanProperty OCCUPIED = BooleanProperty.create("occupied");
	public static final BooleanProperty HAS_BEDDING = BooleanProperty.create("has_bedding");
	private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0);

	public HamsterCageBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(OCCUPIED, false)
				.setValue(HAS_BEDDING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(OCCUPIED, HAS_BEDDING);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new HamsterCageBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			return null;
		}
		return type == HomesteadBlockEntities.HAMSTER_CAGE
				? (lvl, p, st, be) -> HamsterCageBlockEntity.serverTick(lvl, p, st, (HamsterCageBlockEntity) be)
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
		if (!(level.getBlockEntity(pos) instanceof HamsterCageBlockEntity cage)) {
			return InteractionResult.PASS;
		}

		// Carry Pouch: deposit or retrieve a hamster
		if (stack.is(HomesteadItems.CARRY_POUCH)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			HamsterState inPouch = stack.get(HomesteadComponents.HAMSTER_STATE);
			if (inPouch != null && !cage.isOccupied()) {
				cage.setOccupant(inPouch);
				stack.remove(HomesteadComponents.HAMSTER_STATE);
				level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.placed"));
				if (player instanceof ServerPlayer serverPlayer) {
					HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.HAMSTER_CAGE_AND_WHEEL);
				}
				return InteractionResult.SUCCESS;
			} else if (inPouch == null && cage.isOccupied()) {
				HamsterState removed = cage.removeOccupant();
				if (removed != null) {
					stack.set(HomesteadComponents.HAMSTER_STATE, removed);
					level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.7f, 1.2f);
					player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.retrieved"));
				}
				return InteractionResult.SUCCESS;
			}
			if (inPouch != null) {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.occupied"));
			}
			return InteractionResult.CONSUME;
		}

		// Refill bedding
		if (stack.is(HomesteadItems.HAMSTER_BEDDING) || stack.is(Items.PAPER)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			if (cage.refillBedding()) {
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.6f, 1.2f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.bedding_refilled"));
			} else {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.bedding_full"));
			}
			return InteractionResult.SUCCESS;
		}

		// Refill water bottle
		if (stack.is(Items.WATER_BUCKET) || stack.is(Items.POTION)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			if (cage.refillWater()) {
				if (!player.getAbilities().instabuild) {
					if (stack.is(Items.WATER_BUCKET)) {
						player.setItemInHand(hand, new ItemStack(Items.BUCKET));
					} else {
						stack.shrink(1);
					}
				}
				level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.7f, 1.1f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.water_refilled"));
			} else {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.water_full"));
			}
			return InteractionResult.SUCCESS;
		}

		// Refill food dish
		if (stack.is(HomesteadItems.HAMSTER_SEED_MIX) || stack.is(HomesteadItems.VEGGIE_TREATS)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			if (cage.refillFood()) {
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.BLOCKS, 0.5f, 1.3f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.food_refilled"));
			} else {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.food_full"));
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof HamsterCageBlockEntity cage) {
			HamsterState occupant = cage.getOccupant();
			if (occupant == null) {
				player.sendOverlayMessage(Component.translatable(
						"message.cozyhomestead.hamster_cage.status_empty",
						cage.getBeddingLevel(),
						cage.getWaterLevel(),
						cage.getFoodLevel()
				));
			} else if (player.isSecondaryUseActive() && level instanceof ServerLevel serverLevel) {
				HamsterEntity hamster = cage.releaseOccupant(serverLevel);
				if (hamster != null) {
					player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_cage.let_out", hamster.getDisplayName()));
				}
			} else {
				String display = occupant.customName().isEmpty()
						? occupant.variant().getSerializedName()
						: occupant.customName();
				player.sendOverlayMessage(Component.translatable(
						"message.cozyhomestead.hamster_cage.status_occupied",
						display,
						occupant.happiness(),
						occupant.enclosureBond(),
						cage.getBeddingLevel(),
						cage.getWaterLevel(),
						cage.getFoodLevel()
				));
			}
		}
		return InteractionResult.SUCCESS;
	}
}
