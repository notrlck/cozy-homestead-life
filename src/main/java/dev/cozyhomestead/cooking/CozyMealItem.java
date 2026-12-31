package dev.cozyhomestead.cooking;

import dev.cozyhomestead.HomesteadComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Cooked meal or herbal tea item whose {@link FoodQuality} DataComponent scales both
 * consumption buffs and villager shop purchase value.
 */
public class CozyMealItem extends Item {
	private final Holder<MobEffect> cozyEffect;
	private final int baseSellPrice;

	public CozyMealItem(Properties properties, Holder<MobEffect> cozyEffect, int baseSellPrice) {
		super(properties);
		this.cozyEffect = cozyEffect;
		this.baseSellPrice = baseSellPrice;
	}

	public int baseSellPrice() {
		return baseSellPrice;
	}

	public static FoodQuality getQuality(ItemStack stack) {
		return stack.getOrDefault(HomesteadComponents.FOOD_QUALITY, FoodQuality.NORMAL);
	}

	public static int effectiveSellValue(ItemStack stack) {
		int base = stack.getItem() instanceof CozyMealItem meal ? meal.baseSellPrice() : 4;
		return Math.max(1, Math.round(base * getQuality(stack).priceMultiplier()));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		FoodQuality quality = getQuality(stack);
		ItemStack remainder = super.finishUsingItem(stack, level, entity);
		if (!level.isClientSide()) {
			entity.addEffect(new MobEffectInstance(
					cozyEffect,
					quality.buffDurationTicks(),
					quality.buffAmplifier(),
					false,
					true,
					true
			));
		}
		return remainder;
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		FoodQuality quality = getQuality(stack);
		tooltipAdder.accept(Component.translatable("tooltip.cozyhomestead.quality", quality.displayBadge()));
		tooltipAdder.accept(Component.translatable("tooltip.cozyhomestead.sell_value", effectiveSellValue(stack))
				.withStyle(ChatFormatting.YELLOW));
	}
}
