package dev.cozyhomestead.pet.hamster;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
 * Animated/ticked exercise wheel for hamsters.
 * Spins when a hamster runs on it or when placed beside an occupied Hamster Cage.
 */
public class HamsterWheelBlock extends Block implements EntityBlock {
	public static final BooleanProperty SPINNING = BooleanProperty.create("spinning");
	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 11.0, 13.0);

	public HamsterWheelBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(SPINNING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SPINNING);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new HamsterWheelBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (type != HomesteadBlockEntities.HAMSTER_WHEEL) {
			return null;
		}
		return (lvl, p, st, be) -> HamsterWheelBlockEntity.tick(lvl, p, st, (HamsterWheelBlockEntity) be);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof HamsterWheelBlockEntity wheel) {
			wheel.activateSpin(60);
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.hamster_wheel.spun"));
			if (player instanceof ServerPlayer serverPlayer) {
				HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.HAMSTER_CAGE_AND_WHEEL);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
