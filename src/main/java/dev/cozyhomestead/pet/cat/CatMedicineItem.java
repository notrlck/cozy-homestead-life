package dev.cozyhomestead.pet.cat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Medicine fed directly to a cat. Treats a single ailment, or any ailment when {@code treats} is null (First-Aid Kit).
 */
public class CatMedicineItem extends Item {
	private final @Nullable CatAilment treats;

	public CatMedicineItem(Properties properties, @Nullable CatAilment treats) {
		super(properties);
		this.treats = treats;
	}

	/** Never consumes the item unless it actually cures the cat. */
	public InteractionResult treat(Cat cat, Player player, ItemStack stack) {
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		CatAilment ailment = CatCareHelper.getState(cat).ailment();
		if (ailment == CatAilment.NONE) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.healthy", cat.getDisplayName()));
		} else if (treats != null && treats != ailment) {
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.cat.wrong_medicine",
					cat.getDisplayName(),
					Component.translatable(ailment.translationKey())
			));
		} else {
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
			CatHealth.cure(cat, serverPlayer);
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
		tooltipAdder.accept((treats == null
				? Component.translatable("tooltip.cozyhomestead.medicine.any")
				: Component.translatable("tooltip.cozyhomestead.medicine", Component.translatable(treats.translationKey()))
		).withStyle(ChatFormatting.GRAY));
	}
}
