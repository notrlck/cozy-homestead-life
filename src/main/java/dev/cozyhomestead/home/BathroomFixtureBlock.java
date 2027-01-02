package dev.cozyhomestead.home;

import dev.cozyhomestead.needs.PlayerNeeds;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Plumbed fixtures that restore one player need: Toilet (Bathroom), Bathtub (Hygiene), Sink (Thirst).
 */
public class BathroomFixtureBlock extends FurnitureBlock {
	public enum Kind {
		TOILET, BATHTUB, SINK
	}

	private final Kind kind;

	public BathroomFixtureBlock(Properties properties, VoxelShape shape, Kind kind) {
		super(properties, shape, kind == Kind.TOILET ? 8.5 / 16.0 : -1.0);
		this.kind = kind;
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (kind != Kind.SINK || !stack.is(Items.GLASS_BOTTLE)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			ItemStack water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
			if (!player.getInventory().add(water)) {
				player.drop(water, false);
			}
			level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (kind == Kind.TOILET) {
			return super.useWithoutItem(state, level, pos, player, hitResult);
		}
		if (level instanceof ServerLevel serverLevel) {
			switch (kind) {
				case BATHTUB -> {
					PlayerNeedsManager.adjust(player, 0, 0, PlayerNeeds.MAX);
					serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
							pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 14, 0.3, 0.15, 0.3, 0.02);
					finish(serverLevel, pos, player, SoundEvents.BUCKET_EMPTY, "message.cozyhomestead.bathtub.used");
				}
				case SINK -> {
					PlayerNeedsManager.adjust(player, 30, -8, 8);
					finish(serverLevel, pos, player, SoundEvents.GENERIC_DRINK.value(), "message.cozyhomestead.sink.used");
				}
				case TOILET -> {
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static void finish(ServerLevel level, BlockPos pos, Player player, SoundEvent sound, String messageKey) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.6f, 1.2f);
		level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 10, 0.2, 0.1, 0.2, 0.02);
		player.sendOverlayMessage(Component.translatable(messageKey));
	}
}
