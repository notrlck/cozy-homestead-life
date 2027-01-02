package dev.cozyhomestead.pet.hamster;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Picks up and transports a named hamster while preserving its coat variant and care state via DataComponent.
 */
public class CarryPouchItem extends Item {
	public CarryPouchItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
		if (!(entity instanceof HamsterEntity hamster)) {
			return InteractionResult.PASS;
		}
		if (stack.has(HomesteadComponents.HAMSTER_STATE)) {
			if (!player.level().isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.carry_pouch.full"));
			}
			return InteractionResult.FAIL;
		}

		if (!player.level().isClientSide()) {
			HamsterState captured = hamster.toState();
			stack.set(HomesteadComponents.HAMSTER_STATE, captured);
			player.level().playSound(null, hamster.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.8f, 1.25f);
			hamster.discard();
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.carry_pouch.picked_up", hamster.getDisplayName()));
			if (player instanceof ServerPlayer serverPlayer) {
				HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.HAMSTER_CARRY_POUCH);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		ItemStack stack = context.getItemInHand();
		HamsterState stored = stack.get(HomesteadComponents.HAMSTER_STATE);
		if (stored == null) {
			return InteractionResult.PASS;
		}

		Level level = context.getLevel();
		// Let HamsterCageBlock handle depositing into cages
		if (level.getBlockState(context.getClickedPos()).getBlock() instanceof HamsterCageBlock) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel serverLevel) {
			BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
			release(serverLevel, stack, stored, Vec3.atBottomCenterOf(spawnPos), context.getPlayer());
		}
		return InteractionResult.SUCCESS;
	}

	/** Used in the air: set the hamster down right where the player stands. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HamsterState stored = stack.get(HomesteadComponents.HAMSTER_STATE);
		if (stored == null) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			release(serverLevel, stack, stored, player.position(), player);
		}
		return InteractionResult.SUCCESS;
	}

	private static void release(ServerLevel level, ItemStack stack, HamsterState stored, Vec3 position, @Nullable Player player) {
		HamsterEntity hamster = HamsterEntity.release(level, stored, position);
		if (hamster == null) {
			return;
		}
		stack.remove(HomesteadComponents.HAMSTER_STATE);
		level.playSound(null, hamster.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 0.8f, 1.2f);
		if (player != null) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.carry_pouch.released", hamster.getDisplayName()));
		}
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		HamsterState state = stack.get(HomesteadComponents.HAMSTER_STATE);
		if (state == null) {
			tooltipAdder.accept(Component.translatable("tooltip.cozyhomestead.carry_pouch.empty").withStyle(ChatFormatting.GRAY));
		} else {
			String label = state.customName().isEmpty()
					? state.variant().getSerializedName()
					: state.customName();
			tooltipAdder.accept(Component.translatable("tooltip.cozyhomestead.carry_pouch.occupant", label)
					.withStyle(ChatFormatting.GOLD));
			tooltipAdder.accept(Component.translatable(
					"tooltip.cozyhomestead.carry_pouch.stats",
					state.hunger(),
					state.happiness(),
					state.enclosureBond()
			).withStyle(ChatFormatting.AQUA));
		}
	}
}
