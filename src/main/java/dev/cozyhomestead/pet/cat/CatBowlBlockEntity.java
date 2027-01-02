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

public class CatBowlBlockEntity extends BlockEntity {
	public static final int MAX_SERVINGS = 4;

	private CatBowlBlock.FoodType foodType = CatBowlBlock.FoodType.EMPTY;
	private int servings = 0;

	public CatBowlBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.CAT_BOWL, pos, state);
	}

	public boolean isEmpty() {
		return servings <= 0 || foodType == CatBowlBlock.FoodType.EMPTY;
	}

	public boolean hasFood() {
		return !isEmpty() && foodType != CatBowlBlock.FoodType.WATER;
	}

	public boolean hasWater() {
		return !isEmpty() && foodType == CatBowlBlock.FoodType.WATER;
	}

	public int getServings() {
		return servings;
	}

	public CatBowlBlock.FoodType getFoodType() {
		return foodType;
	}

	public boolean tryFill(CatBowlBlock.FoodType type) {
		if (type == CatBowlBlock.FoodType.EMPTY) {
			return false;
		}
		if (!isEmpty() && this.foodType != type) {
			return false;
		}
		if (this.servings >= MAX_SERVINGS) {
			return false;
		}
		this.foodType = type;
		this.servings = Math.min(MAX_SERVINGS, this.servings + 2);
		syncState();
		return true;
	}

	public CatBowlBlock.FoodType consumeServing() {
		if (isEmpty()) {
			return CatBowlBlock.FoodType.EMPTY;
		}
		CatBowlBlock.FoodType consumed = this.foodType;
		this.servings = Math.max(0, this.servings - 1);
		if (this.servings == 0) {
			this.foodType = CatBowlBlock.FoodType.EMPTY;
		}
		syncState();
		return consumed;
	}

	private void syncState() {
		setChanged();
		if (level != null) {
			BlockState current = getBlockState();
			if (current.getBlock() instanceof CatBowlBlock) {
				BlockState updated = current
						.setValue(CatBowlBlock.SERVINGS, servings)
						.setValue(CatBowlBlock.FOOD_TYPE, foodType);
				level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putString("food_type", foodType.getSerializedName());
		output.putInt("servings", servings);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.foodType = CatBowlBlock.FoodType.byName(input.getStringOr("food_type", "empty"));
		this.servings = Math.max(0, Math.min(MAX_SERVINGS, input.getIntOr("servings", 0)));
		if (this.servings == 0) {
			this.foodType = CatBowlBlock.FoodType.EMPTY;
		}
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
