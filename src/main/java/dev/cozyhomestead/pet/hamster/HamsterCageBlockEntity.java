package dev.cozyhomestead.pet.hamster;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

public class HamsterCageBlockEntity extends BlockEntity {
	public static final int MAX_SUPPLY = 4;

	private int beddingLevel = MAX_SUPPLY;
	private int waterLevel = MAX_SUPPLY;
	private int foodLevel = MAX_SUPPLY;
	private @Nullable HamsterState occupant;
	private int tickCounter = 0;

	public HamsterCageBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.HAMSTER_CAGE, pos, state);
	}

	public boolean isOccupied() {
		return occupant != null;
	}

	public @Nullable HamsterState getOccupant() {
		return occupant;
	}

	public void setOccupant(@Nullable HamsterState state) {
		this.occupant = state;
		syncState();
	}

	public @Nullable HamsterState removeOccupant() {
		HamsterState prev = this.occupant;
		this.occupant = null;
		syncState();
		return prev;
	}

	public int getBeddingLevel() {
		return beddingLevel;
	}

	public int getWaterLevel() {
		return waterLevel;
	}

	public int getFoodLevel() {
		return foodLevel;
	}

	public boolean refillBedding() {
		if (beddingLevel >= MAX_SUPPLY) {
			return false;
		}
		beddingLevel = MAX_SUPPLY;
		syncState();
		return true;
	}

	public boolean refillWater() {
		if (waterLevel >= MAX_SUPPLY) {
			return false;
		}
		waterLevel = MAX_SUPPLY;
		syncState();
		return true;
	}

	public boolean refillFood() {
		if (foodLevel >= MAX_SUPPLY) {
			return false;
		}
		foodLevel = MAX_SUPPLY;
		syncState();
		return true;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, HamsterCageBlockEntity cage) {
		if (cage.occupant == null) {
			return;
		}
		cage.tickCounter++;
		if (cage.tickCounter < 240) {
			return;
		}
		cage.tickCounter = 0;

		HamsterState h = cage.occupant;
		int hunger = h.hunger();
		int happiness = h.happiness();
		int bond = h.enclosureBond();

		// Automatic feeding & hydration inside a well-maintained cage
		if (cage.foodLevel > 0 && hunger < 95) {
			hunger = Math.min(100, hunger + 12);
			if (level.getRandom().nextInt(3) == 0) {
				cage.foodLevel = Math.max(0, cage.foodLevel - 1);
			}
		} else {
			hunger = Math.max(0, hunger - 2);
		}

		if (cage.waterLevel > 0 && cage.beddingLevel > 0) {
			happiness = Math.min(100, happiness + 4);
			bond = Math.min(100, bond + 2);
			if (level.getRandom().nextInt(4) == 0) {
				cage.waterLevel = Math.max(0, cage.waterLevel - 1);
			}
			if (level.getRandom().nextInt(6) == 0) {
				cage.beddingLevel = Math.max(0, cage.beddingLevel - 1);
			}
		} else {
			happiness = Math.max(0, happiness - 3);
		}

		// Adjacent Hamster Wheel gives passive exercise bonus and spins visually
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (level.getBlockEntity(pos.relative(dir)) instanceof HamsterWheelBlockEntity wheel) {
				wheel.activateSpin(60);
				happiness = Math.min(100, happiness + 5);
				bond = Math.min(100, bond + 2);
				break;
			}
		}

		cage.occupant = h.withStats(hunger, happiness, bond);
		cage.syncState();
	}

	private void syncState() {
		setChanged();
		if (level != null) {
			BlockState state = getBlockState();
			if (state.getBlock() instanceof HamsterCageBlock) {
				level.setBlock(
						worldPosition,
						state.setValue(HamsterCageBlock.OCCUPIED, occupant != null)
								.setValue(HamsterCageBlock.HAS_BEDDING, beddingLevel > 0),
						Block.UPDATE_ALL
				);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("bedding", beddingLevel);
		output.putInt("water", waterLevel);
		output.putInt("food", foodLevel);
		if (occupant != null) {
			output.store("occupant", HamsterState.CODEC, occupant);
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.beddingLevel = Math.max(0, Math.min(MAX_SUPPLY, input.getIntOr("bedding", MAX_SUPPLY)));
		this.waterLevel = Math.max(0, Math.min(MAX_SUPPLY, input.getIntOr("water", MAX_SUPPLY)));
		this.foodLevel = Math.max(0, Math.min(MAX_SUPPLY, input.getIntOr("food", MAX_SUPPLY)));
		this.occupant = input.read("occupant", HamsterState.CODEC).orElse(null);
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
