package dev.cozyhomestead.farming;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.FlowerBlock;

public class HomesteadFlowerBlock extends FlowerBlock {
	public HomesteadFlowerBlock(Holder<MobEffect> suspiciousEffect, float effectSeconds, Properties properties) {
		super(suspiciousEffect, effectSeconds, properties);
	}
}
