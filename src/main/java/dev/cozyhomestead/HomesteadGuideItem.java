package dev.cozyhomestead;

import dev.cozyhomestead.network.OpenGuidePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * In-game Homestead Field Guide book opening the tabbed Blaze3D guide screen.
 */
public class HomesteadGuideItem extends Item {
	public HomesteadGuideItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.ROOT);
			ServerPlayNetworking.send(serverPlayer, new OpenGuidePayload(0));
		} else {
			player.playSound(SoundEvents.BOOK_PAGE_TURN, 0.8f, 1.0f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		tooltipAdder.accept(Component.translatable("tooltip.cozyhomestead.homestead_guide").withStyle(ChatFormatting.GRAY));
	}
}
