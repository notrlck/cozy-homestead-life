package dev.cozyhomestead.pet.hamster;

import com.mojang.serialization.Codec;
import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HamsterCageBlockEntity extends BlockEntity {
	public static final int MAX_SUPPLY = 4;
	/** One in this many care intervals (12 seconds each) the hamster goes visiting through its tunnels. */
	private static final int VISIT_ODDS = 3;
	/** Walking speed in the tubes. The longest route takes less than one care interval, so walks never overlap. */
	public static final int TICKS_PER_BLOCK = 4;

	private static final Codec<List<BlockPos>> ROUTE_CODEC = BlockPos.CODEC.listOf();

	private int beddingLevel;
	private int waterLevel;
	private int foodLevel;
	/** The occupant came in by itself to sleep and leaves again in the morning. */
	private boolean nightGuest;
	private @Nullable HamsterState occupant;
	private int tickCounter = 0;
	/** The way the occupant came, for drawing its walk. Only sent to clients, never saved. */
	private List<BlockPos> arrivalRoute = List.of();
	private long arrivalStart;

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
		this.nightGuest = false;
		this.arrivalRoute = List.of();
		syncState();
	}

	public @Nullable HamsterState removeOccupant() {
		HamsterState prev = this.occupant;
		this.occupant = null;
		this.arrivalRoute = List.of();
		syncState();
		return prev;
	}

	/** Every block from the cage the occupant left to this one, or empty once it has arrived. */
	public List<BlockPos> getArrivalRoute() {
		return level != null && level.getGameTime() - arrivalStart < (arrivalRoute.size() - 1L) * TICKS_PER_BLOCK
				? arrivalRoute : List.of();
	}

	public long getArrivalStart() {
		return arrivalStart;
	}

	public void admitForTheNight(HamsterState state) {
		setOccupant(state);
		this.nightGuest = true;
		setChanged();
	}

	public boolean isNightGuest() {
		return nightGuest;
	}

	/** How inviting the cage is to a visitor: one point each for food, water, and bedding. */
	public int comfort() {
		return (foodLevel > 0 ? 1 : 0) + (waterLevel > 0 ? 1 : 0) + (beddingLevel > 0 ? 1 : 0);
	}

	/** Hands the hamster over to another cage. Both cages change before anything else can react to it. */
	boolean moveOccupantTo(HamsterCageBlockEntity target, int happinessGain, List<BlockPos> route) {
		HamsterState moving = occupant;
		if (moving == null || target == this || target.isRemoved() || target.isOccupied()) {
			return false;
		}
		occupant = null;
		arrivalRoute = List.of();
		target.arrivalRoute = route;
		target.arrivalStart = level == null ? 0 : level.getGameTime();
		target.occupant = moving.withStats(moving.hunger(), moving.happiness() + happinessGain, moving.enclosureBond());
		target.nightGuest = false;
		target.tickCounter = 0;
		syncState();
		target.syncState();
		return true;
	}

	/** Puts the occupant back into the world next to the cage. */
	public @Nullable HamsterEntity releaseOccupant(ServerLevel level) {
		HamsterState state = removeOccupant();
		if (state == null) {
			return null;
		}
		BlockPos exit = worldPosition.above();
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos side = worldPosition.relative(direction);
			if (level.getBlockState(side).getCollisionShape(level, side).isEmpty()) {
				exit = side;
				break;
			}
		}
		return HamsterEntity.release(level, state, Vec3.atBottomCenterOf(exit));
	}

	/** Breaking the cage must never delete the pet inside. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (occupant != null && level instanceof ServerLevel serverLevel) {
			HamsterState inside = occupant;
			occupant = null;
			HamsterEntity.release(serverLevel, inside, Vec3.atBottomCenterOf(pos));
		}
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
		if (cage.nightGuest && cage.tickCounter % 20 == 0 && !HamsterEntity.isBedtime(level) && level instanceof ServerLevel serverLevel) {
			cage.releaseOccupant(serverLevel);
			return;
		}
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
		if (level instanceof ServerLevel serverLevel && level.getRandom().nextInt(VISIT_ODDS) == 0) {
			HamsterTunnels.tryVisit(serverLevel, cage);
		}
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
				// Supply levels alone do not change the block state but still matter to the renderer
				level.sendBlockUpdated(worldPosition, state, getBlockState(), Block.UPDATE_CLIENTS);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("bedding", beddingLevel);
		output.putInt("water", waterLevel);
		output.putInt("food", foodLevel);
		output.putBoolean("night_guest", nightGuest);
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
		this.nightGuest = input.getBooleanOr("night_guest", false);
		this.occupant = input.read("occupant", HamsterState.CODEC).orElse(null);
		this.arrivalRoute = input.read("arrival_route", ROUTE_CODEC).orElse(List.of());
		this.arrivalStart = input.getLongOr("arrival_start", 0L);
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = saveWithoutMetadata(registries);
		if (!getArrivalRoute().isEmpty()) {
			tag.store("arrival_route", ROUTE_CODEC, arrivalRoute);
			tag.putLong("arrival_start", arrivalStart);
		}
		return tag;
	}
}
