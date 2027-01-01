package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class LitterBoxBlock extends Block implements EntityBlock {
	public static final IntegerProperty WASTE_LEVEL = IntegerProperty.create("waste_level", 0, 4);
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 3.0, 14.0, 5.0, 13.0);

	public LitterBoxBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(WASTE_LEVEL, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WASTE_LEVEL);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LitterBoxBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (placer instanceof ServerPlayer serverPlayer) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_FIRST_SETUP);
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
		if (!(level.getBlockEntity(pos) instanceof LitterBoxBlockEntity litterBox)) {
			return InteractionResult.PASS;
		}

		if (stack.is(HomesteadItems.LITTER_SCOOP)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			int scooped = litterBox.scoopWaste();
			if (scooped > 0) {
				level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.7f, 1.15f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.litter_box.scooped", scooped));
			} else {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.litter_box.already_clean"));
			}
			return InteractionResult.SUCCESS;
		}

		if (stack.is(HomesteadItems.CLEAN_LITTER) || stack.is(Items.SAND)) {
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			if (litterBox.refillLitter()) {
				if (!player.getAbilities().instabuild) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.7f, 1.0f);
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.litter_box.refilled", litterBox.getCleanLitter()));
			} else {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.litter_box.full_clean"));
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LitterBoxBlockEntity litterBox) {
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.litter_box.status",
					litterBox.getCleanLitter(),
					litterBox.getWasteLevel()
			));
		}
		return InteractionResult.SUCCESS;
	}
}
