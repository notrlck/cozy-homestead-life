package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class RegisterBlockEntity extends BlockEntity {
	private int storedCoins = 0;
	private int tipsCollected = 0;

	public RegisterBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.TIP_REGISTER, pos, state);
	}

	public int getStoredCoins() {
		return storedCoins;
	}

	public int getTipsCollected() {
		return tipsCollected;
	}

	public void deposit(int payment, int tip) {
		this.storedCoins += Math.max(0, payment) + Math.max(0, tip);
		this.tipsCollected += Math.max(0, tip);
		setChanged();
	}

	public int withdrawAll() {
		int out = this.storedCoins;
		this.storedCoins = 0;
		if (out > 0) {
			setChanged();
		}
		return out;
	}

	/** Breaking the register must not lose the coins inside. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			CoinPurse.spill(level, pos, withdrawAll());
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("stored_coins", storedCoins);
		output.putInt("tips_collected", tipsCollected);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.storedCoins = Math.max(0, input.getIntOr("stored_coins", 0));
		this.tipsCollected = Math.max(0, input.getIntOr("tips_collected", 0));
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
