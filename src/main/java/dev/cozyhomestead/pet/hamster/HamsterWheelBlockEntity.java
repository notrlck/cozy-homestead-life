package dev.cozyhomestead.pet.hamster;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class HamsterWheelBlockEntity extends BlockEntity {
	private static final float DEGREES_PER_TICK = 18.0f;

	private int spinTicksRemaining = 0;
	private float wheelAngle = 0.0f;

	public HamsterWheelBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.HAMSTER_WHEEL, pos, state);
	}

	public void activateSpin(int ticks) {
		boolean wasSpinning = spinTicksRemaining > 0;
		spinTicksRemaining = Math.max(spinTicksRemaining, ticks);
		if (!wasSpinning && level != null && !level.isClientSide()) {
			syncSpinningState(true);
		}
		setChanged();
	}

	public float getWheelAngle(float partialTick) {
		return getBlockState().getValue(HamsterWheelBlock.SPINNING) ? wheelAngle + DEGREES_PER_TICK * partialTick : wheelAngle;
	}

	public boolean isSpinning() {
		return spinTicksRemaining > 0;
	}

	public static void tick(Level level, BlockPos pos, BlockState state, HamsterWheelBlockEntity wheel) {
		if (level.isClientSide()) {
			if (state.getValue(HamsterWheelBlock.SPINNING)) {
				wheel.wheelAngle = (wheel.wheelAngle + DEGREES_PER_TICK) % 360.0f;
			}
			return;
		}

		if (wheel.spinTicksRemaining > 0) {
			wheel.spinTicksRemaining--;
			if (wheel.spinTicksRemaining == 0) {
				wheel.syncSpinningState(false);
			}
		}
	}

	private void syncSpinningState(boolean spinning) {
		if (level != null) {
			BlockState state = getBlockState();
			if (state.getBlock() instanceof HamsterWheelBlock && state.getValue(HamsterWheelBlock.SPINNING) != spinning) {
				level.setBlock(worldPosition, state.setValue(HamsterWheelBlock.SPINNING, spinning), Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("spin_ticks", spinTicksRemaining);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.spinTicksRemaining = Math.max(0, input.getIntOr("spin_ticks", 0));
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}
}
