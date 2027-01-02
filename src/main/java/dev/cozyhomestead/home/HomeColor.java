package dev.cozyhomestead.home;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** Colors of sofas, rugs, curtains, and cat beds. Using a dye on the placed block changes it. */
public enum HomeColor implements StringRepresentable {
	CLASSIC, SAGE, ROSE, SKY, LAVENDER;

	public static final EnumProperty<HomeColor> PROPERTY = EnumProperty.create("color", HomeColor.class);

	private static @Nullable HomeColor fromDye(ItemStack stack) {
		DyeColor dye = stack.get(DataComponents.DYE);
		return dye == null ? null : switch (dye) {
			case GREEN, LIME -> SAGE;
			case PINK, RED, ORANGE -> ROSE;
			case BLUE, LIGHT_BLUE, CYAN -> SKY;
			case PURPLE, MAGENTA -> LAVENDER;
			default -> CLASSIC;
		};
	}

	/** Dyes the block if {@code stack} is a dye; otherwise the interaction goes on as usual. */
	public static InteractionResult dye(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
		HomeColor color = fromDye(stack);
		if (color == null || color == state.getValue(PROPERTY)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(PROPERTY, color), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.8f, 1.0f);
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
