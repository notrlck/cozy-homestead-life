package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadBlockEntities;
import dev.cozyhomestead.network.OpenMarketStallPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MarketStallBlockEntity extends BlockEntity {
	public static final int SLOT_COUNT = 4;

	private final NonNullList<ItemStack> displaySlots = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private final int[] slotPrices = new int[]{4, 4, 4, 4};
	private boolean open = false;
	private int fallbackCoins = 0;
	private @Nullable UUID ownerUuid;

	public MarketStallBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.MARKET_STALL, pos, state);
	}

	public boolean isOpen() {
		return open;
	}

	public void setOpen(boolean open) {
		this.open = open;
		setChanged();
		if (level != null) {
			BlockState state = getBlockState();
			if (state.getBlock() instanceof MarketStallBlock) {
				level.setBlock(worldPosition, state.setValue(MarketStallBlock.OPEN, open), Block.UPDATE_ALL);
			}
		}
	}

	public @Nullable UUID getOwnerUuid() {
		return ownerUuid;
	}

	public void setOwnerUuid(@Nullable UUID ownerUuid) {
		this.ownerUuid = ownerUuid;
		setChanged();
	}

	public ItemStack getSlot(int index) {
		if (index < 0 || index >= SLOT_COUNT) {
			return ItemStack.EMPTY;
		}
		return displaySlots.get(index);
	}

	public int getPrice(int index) {
		if (index < 0 || index >= SLOT_COUNT) {
			return 1;
		}
		return slotPrices[index];
	}

	public void setPrice(int index, int price) {
		if (index < 0 || index >= SLOT_COUNT) {
			return;
		}
		slotPrices[index] = Mth.clamp(price, 1, 999);
		setChanged();
	}

	public boolean hasStock() {
		for (int i = 0; i < SLOT_COUNT; i++) {
			if (!displaySlots.get(i).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	public int tryStockItem(ItemStack source) {
		if (source.isEmpty()) {
			return -1;
		}
		for (int i = 0; i < SLOT_COUNT; i++) {
			ItemStack existing = displaySlots.get(i);
			if (!existing.isEmpty()
					&& ItemStack.isSameItemSameComponents(existing, source)
					&& existing.getCount() < existing.getMaxStackSize()) {
				existing.grow(1);
				setChanged();
				return i;
			}
		}
		for (int i = 0; i < SLOT_COUNT; i++) {
			if (displaySlots.get(i).isEmpty()) {
				ItemStack single = source.copyWithCount(1);
				displaySlots.set(i, single);
				slotPrices[i] = ShopPreference.suggestedPrice(single);
				setChanged();
				return i;
			}
		}
		return -1;
	}

	public ItemStack popLastStockedItem() {
		for (int i = SLOT_COUNT - 1; i >= 0; i--) {
			ItemStack stack = displaySlots.get(i);
			if (!stack.isEmpty()) {
				ItemStack taken = stack.split(1);
				if (stack.isEmpty()) {
					displaySlots.set(i, ItemStack.EMPTY);
				}
				setChanged();
				return taken;
			}
		}
		return ItemStack.EMPTY;
	}

	public ItemStack purchaseOneFromSlot(int slot) {
		if (slot < 0 || slot >= SLOT_COUNT) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = displaySlots.get(slot);
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack bought = stack.split(1);
		if (stack.isEmpty()) {
			displaySlots.set(slot, ItemStack.EMPTY);
		}
		setChanged();
		return bought;
	}

	public void addFallbackCoins(int coins) {
		if (coins > 0) {
			this.fallbackCoins += coins;
			setChanged();
		}
	}

	public int withdrawFallbackCoins() {
		int amount = this.fallbackCoins;
		this.fallbackCoins = 0;
		if (amount > 0) {
			setChanged();
		}
		return amount;
	}

	public OpenMarketStallPayload toOpenPayload(BlockPos pos, DemandCategory featured) {
		List<String> names = new ArrayList<>(SLOT_COUNT);
		List<Integer> counts = new ArrayList<>(SLOT_COUNT);
		List<Integer> prices = new ArrayList<>(SLOT_COUNT);
		for (int i = 0; i < SLOT_COUNT; i++) {
			ItemStack stack = displaySlots.get(i);
			names.add(stack.isEmpty() ? "(Empty)" : stack.getHoverName().getString());
			counts.add(stack.getCount());
			prices.add(slotPrices[i]);
		}
		return new OpenMarketStallPayload(pos, open, names, counts, prices, fallbackCoins, featured.ordinal());
	}

	/** Breaking the stall must not lose its stock or drawer coins. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			for (ItemStack stack : displaySlots) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			}
			displaySlots.clear();
			CoinPurse.spill(level, pos, withdrawFallbackCoins());
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, displaySlots);
		output.putIntArray("prices", slotPrices);
		output.putBoolean("open", open);
		output.putInt("fallback_coins", fallbackCoins);
		if (ownerUuid != null) {
			output.putString("owner_uuid", ownerUuid.toString());
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		for (int i = 0; i < SLOT_COUNT; i++) {
			displaySlots.set(i, ItemStack.EMPTY);
		}
		ContainerHelper.loadAllItems(input, displaySlots);
		input.getIntArray("prices").ifPresent(loaded -> {
			for (int i = 0; i < Math.min(SLOT_COUNT, loaded.length); i++) {
				slotPrices[i] = Math.max(1, loaded[i]);
			}
		});
		this.open = input.getBooleanOr("open", false);
		this.fallbackCoins = Math.max(0, input.getIntOr("fallback_coins", 0));
		this.ownerUuid = input.getString("owner_uuid")
				.filter(s -> !s.isEmpty())
				.map(s -> {
					try {
						return UUID.fromString(s);
					} catch (IllegalArgumentException e) {
						return null;
					}
				})
				.orElse(null);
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
