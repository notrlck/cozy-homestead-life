package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.pet.PetBonds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Happy, bonded cats bring their owner a small present, at most once a day. */
public final class CatGifts {
	private static final int HAPPINESS_NEEDED = 75;
	private static final int AFFECTION_NEEDED = 75;
	private static final int CHANCE = 12;
	private static final double OWNER_RANGE = 16.0;

	private CatGifts() {
	}

	/** Called once per care-decay interval for tamed cats. */
	static void tryBringGift(Cat cat, ServerLevel level, CatCareState state) {
		if (state.happiness() < HAPPINESS_NEEDED || state.affection() < AFFECTION_NEEDED || state.isSick()
				|| cat.getRandom().nextInt(CHANCE) != 0
				|| cat.getAttachedOrElse(HomesteadAttachments.LAST_GIFT_DAY, PetBonds.UNKNOWN_DAY) == PetBonds.today(level)) {
			return;
		}
		if (cat.getOwner() instanceof ServerPlayer owner && owner.level() == level && owner.isAlive()
				&& cat.distanceToSqr(owner) <= OWNER_RANGE * OWNER_RANGE) {
			bringGift(cat, level, owner);
		}
	}

	public static void bringGift(Cat cat, ServerLevel level, ServerPlayer owner) {
		cat.setAttached(HomesteadAttachments.LAST_GIFT_DAY, PetBonds.today(level));
		ItemStack gift = pick(cat.getRandom());
		Component giftName = gift.getHoverName();
		BehaviorUtils.throwItem(cat, gift, owner.position());
		level.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.6, cat.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
		owner.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.gift", cat.getDisplayName(), giftName));
	}

	private static ItemStack pick(RandomSource random) {
		return switch (random.nextInt(8)) {
			case 0, 1 -> new ItemStack(Items.FEATHER, 1 + random.nextInt(2));
			case 2 -> new ItemStack(Items.COD);
			case 3 -> new ItemStack(Items.SALMON);
			case 4 -> new ItemStack(HomesteadBlocks.LAVENDER);
			case 5 -> new ItemStack(random.nextBoolean() ? HomesteadItems.TOMATO_SEEDS : HomesteadItems.STRAWBERRY_SEEDS, 2);
			case 6 -> new ItemStack(HomesteadItems.HERB_SEEDS, 2);
			default -> new ItemStack(HomesteadItems.HOMESTEAD_COIN, 1 + random.nextInt(3));
		};
	}
}
