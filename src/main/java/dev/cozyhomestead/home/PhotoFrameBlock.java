package dev.cozyhomestead.home;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Picture frame that takes a photo of one of the player's pets nearby. Using it again picks the next pet. */
public class PhotoFrameBlock extends FurnitureBlock implements EntityBlock {
	private static final double PET_RADIUS = 10.0;

	public PhotoFrameBlock(Properties properties) {
		super(properties, Block.box(1.0, 1.0, 15.0, 15.0, 15.0, 16.0));
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PhotoFrameBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level instanceof ServerLevel serverLevel) || !(level.getBlockEntity(pos) instanceof PhotoFrameBlockEntity frame)) {
			return InteractionResult.SUCCESS;
		}
		List<TamableAnimal> pets = serverLevel.getEntitiesOfClass(
				TamableAnimal.class, AABB.ofSize(Vec3.atCenterOf(pos), 2 * PET_RADIUS, 2 * PET_RADIUS, 2 * PET_RADIUS),
				pet -> pet.isAlive() && pet.isOwnedBy(player));
		if (pets.isEmpty()) {
			player.sendOverlayMessage(frame.hasPhoto()
					? Component.translatable("message.cozyhomestead.photo_frame.shows", frame.petName())
					: Component.translatable("message.cozyhomestead.photo_frame.no_pet"));
			return InteractionResult.SUCCESS;
		}
		pets.sort(Comparator.comparing(TamableAnimal::getUUID));
		int next = 0;
		for (int i = 0; i < pets.size(); i++) {
			if (pets.get(i).getUUID().equals(frame.petId())) {
				next = (i + 1) % pets.size();
			}
		}
		frame.photograph(pets.get(next));
		level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4f, 1.8f);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.photo_frame.taken", frame.petName()));
		return InteractionResult.SUCCESS;
	}
}
