package dev.cozyhomestead.home;

import dev.cozyhomestead.HomesteadBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/** Keeps the looks of the photographed pet, so the picture stays when the pet moves on. */
public class PhotoFrameBlockEntity extends BlockEntity {
	/** Entity data that has nothing to do with how the pet looks. */
	private static final List<String> NOT_IN_THE_PICTURE = List.of(
			"UUID", "Pos", "Motion", "Rotation", "CustomName", "CustomNameVisible", "Passengers", "leash",
			"active_effects", "attributes", "Brain", "fabric:attachments", "home_pos", "home_radius");

	private @Nullable Identifier petType;
	private @Nullable UUID petId;
	private CompoundTag looks = new CompoundTag();
	private String petName = "";
	/** Client only: the pet rebuilt from {@link #looks} for drawing. */
	private @Nullable Entity portrait;

	public PhotoFrameBlockEntity(BlockPos pos, BlockState state) {
		super(HomesteadBlockEntities.PHOTO_FRAME, pos, state);
	}

	public boolean hasPhoto() {
		return petType != null;
	}

	public String petName() {
		return petName;
	}

	public @Nullable UUID petId() {
		return petId;
	}

	public void photograph(TamableAnimal pet) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, pet.registryAccess());
		pet.saveWithoutId(output);
		CompoundTag tag = output.buildResult();
		NOT_IN_THE_PICTURE.forEach(tag::remove);
		tag.putBoolean("Sitting", true);
		this.petType = BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType());
		this.petId = pet.getUUID();
		this.petName = pet.getName().getString();
		this.looks = tag;
		setChanged();
		if (level != null) {
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
	}

	/** The pet as the camera saw it, or null without a photo or if its kind no longer exists. */
	public @Nullable Entity portrait() {
		if (portrait == null && petType != null && level != null) {
			EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(petType).orElse(null);
			if (type != null) {
				portrait = EntityType.create(
						type,
						TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), looks),
						level,
						EntitySpawnReason.LOAD
				).orElse(null);
				if (portrait != null) {
					// Never in the world, but the renderer asks every entity for an ID
					portrait.setId(Integer.MAX_VALUE);
				}
			}
		}
		return portrait;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		if (petType != null) {
			output.store("pet_type", Identifier.CODEC, petType);
			output.store("looks", CompoundTag.CODEC, looks);
			output.putString("pet_name", petName);
			output.storeNullable("pet_id", UUIDUtil.STRING_CODEC, petId);
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.petType = input.read("pet_type", Identifier.CODEC).orElse(null);
		this.looks = input.read("looks", CompoundTag.CODEC).orElseGet(CompoundTag::new);
		this.petName = input.getStringOr("pet_name", "");
		this.petId = input.read("pet_id", UUIDUtil.STRING_CODEC).orElse(null);
		this.portrait = null;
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
