package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class LitterBoxBlockEntity extends BlockEntity {
	public static final int MAX_LEVEL = 4;

	private int cleanLitter = MAX_LEVEL;
	private int wasteLevel = 0;

	public LitterBoxBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.LITTER_BOX, pos, state);
	}

	public int getCleanLitter() {
		return cleanLitter;
	}

	public int getWasteLevel() {
		return wasteLevel;
	}

	public boolean isUsableByCat() {
		return cleanLitter > 0 && wasteLevel < MAX_LEVEL;
	}

	public boolean recordCatUse() {
		if (!isUsableByCat()) {
			return false;
		}
		wasteLevel = Math.min(MAX_LEVEL, wasteLevel + 1);
		cleanLitter = Math.max(0, cleanLitter - 1);
		syncState();
		return true;
	}

	public int scoopWaste() {
		int removed = wasteLevel;
		if (removed <= 0) {
			return 0;
		}
		wasteLevel = 0;
		syncState();
		return removed;
	}

	public boolean refillLitter() {
		if (cleanLitter >= MAX_LEVEL) {
			return false;
		}
		cleanLitter = MAX_LEVEL;
		syncState();
		return true;
	}

	private void syncState() {
		setChanged();
		if (level != null) {
			BlockState state = getBlockState();
			if (state.getBlock() instanceof LitterBoxBlock) {
				level.setBlock(worldPosition, state.setValue(LitterBoxBlock.WASTE_LEVEL, wasteLevel), Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("clean_litter", cleanLitter);
		output.putInt("waste_level", wasteLevel);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.cleanLitter = Math.max(0, Math.min(MAX_LEVEL, input.getIntOr("clean_litter", MAX_LEVEL)));
		this.wasteLevel = Math.max(0, Math.min(MAX_LEVEL, input.getIntOr("waste_level", 0)));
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
