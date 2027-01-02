package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Trick training. Sneak + treat makes a cat attentive, then sneak + Feather Wand practices the next trick.
 * Without a treat the wand asks for a trick the cat already knows.
 */
public final class CatTricks {
	private static final int TREAT_FOCUS = 3;
	private static final int FISH_FOCUS = 1;
	private static final int PRACTICE_GAIN = 20;
	/** Trusting cats learn up to this much faster per round. */
	private static final int AFFECTION_GAIN = 10;

	private CatTricks() {
	}

	private static int focusFrom(ItemStack stack) {
		if (stack.is(HomesteadItems.ARTISAN_PET_TREATS)) {
			return TREAT_FOCUS;
		}
		return stack.is(Items.COD) || stack.is(Items.SALMON) ? FISH_FOCUS : 0;
	}

	/** Passes whenever the food has another use: healing, or a cat that is too young or knows everything. */
	static InteractionResult tryTreat(Cat cat, Player player, ItemStack stack) {
		int focus = focusFrom(stack);
		if (focus == 0 || !player.isSecondaryUseActive() || !cat.isOwnedBy(player) || cat.getHealth() < cat.getMaxHealth()) {
			return InteractionResult.PASS;
		}
		if (!(cat.level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		CatTraining training = CatTraining.of(cat);
		CatTrick trick = training.current();
		if (trick == null || isTooYoung(cat)) {
			return InteractionResult.PASS;
		}
		if (training.focus() >= CatTraining.MAX_FOCUS) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.trick_full", cat.getDisplayName()));
			return InteractionResult.SUCCESS;
		}
		CatTraining attentive = training.withFocus(training.focus() + focus);
		cat.setAttached(HomesteadAttachments.CAT_TRAINING, attentive);
		CatCareHelper.setState(cat, CatCareHelper.getState(cat).adjust(6, 4, 0, 1));
		stack.consume(1, player);
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().eatSound().value(), 0.8f, 1.15f);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cat.getX(), cat.getY() + 0.6, cat.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.trick_attentive",
				cat.getDisplayName(), Component.translatable(trick.translationKey()), attentive.focus()));
		return InteractionResult.SUCCESS;
	}

	/** Practices or performs a trick. Returns false if the cat did nothing and only a hint was shown. */
	static boolean request(Cat cat, ServerPlayer player) {
		CatTraining training = CatTraining.of(cat);
		CatTrick next = training.current();
		List<CatTrick> learned = training.learned();
		if (isTooYoung(cat)) {
			return hint(player, "message.cozyhomestead.cat.trick_too_young", cat);
		}
		if (CatCareHelper.getState(cat).isSick()) {
			return hint(player, "message.cozyhomestead.cat.trick_sick", cat);
		}
		if (next != null && training.focus() > 0) {
			practice(cat, player, training, next);
			return true;
		}
		if (learned.isEmpty()) {
			return hint(player, "message.cozyhomestead.cat.trick_needs_treat", cat);
		}
		perform(cat, player, training, learned.get(Math.floorMod(training.performed(), learned.size())));
		return true;
	}

	private static boolean hint(Player player, String key, Cat cat) {
		player.sendOverlayMessage(Component.translatable(key, cat.getDisplayName()));
		return false;
	}

	private static void practice(Cat cat, ServerPlayer player, CatTraining training, CatTrick trick) {
		CatCareState state = CatCareHelper.getState(cat);
		CatTraining updated = training.practiced(trick, PRACTICE_GAIN + state.affection() * AFFECTION_GAIN / CatCareState.MAX_STAT);
		cat.setAttached(HomesteadAttachments.CAT_TRAINING, updated);
		boolean learned = updated.progressOf(trick) >= CatTraining.LEARNED;
		reward(cat, player, state.adjust(0, learned ? 15 : 4, 0, learned ? 5 : 1), learned);
		cat.setAttached(HomesteadAttachments.REQUESTED_TRICK, trick);
		Component name = Component.translatable(trick.translationKey());
		player.sendOverlayMessage(learned
				? Component.translatable("message.cozyhomestead.cat.trick_learned", cat.getDisplayName(), name)
				: Component.translatable("message.cozyhomestead.cat.trick_practiced", cat.getDisplayName(), name, updated.progressOf(trick)));
	}

	private static void perform(Cat cat, ServerPlayer player, CatTraining training, CatTrick trick) {
		cat.setAttached(HomesteadAttachments.CAT_TRAINING, training.withPerformed());
		reward(cat, player, CatCareHelper.getState(cat).adjust(0, 8, 0, 2), true);
		cat.setAttached(HomesteadAttachments.REQUESTED_TRICK, trick);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat.trick_performed",
				cat.getDisplayName(), Component.translatable(trick.translationKey())));
	}

	private static void reward(Cat cat, ServerPlayer player, CatCareState updated, boolean hearts) {
		CatCareHelper.setState(cat, updated);
		player.level().sendParticles(hearts ? ParticleTypes.HEART : ParticleTypes.HAPPY_VILLAGER,
				cat.getX(), cat.getY() + 0.7, cat.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value(), 0.7f, 1.3f);
		if (updated.affection() >= 75) {
			HomesteadAdvancements.grant(player, HomesteadAdvancements.CAT_COZY_BOND);
		}
	}

	private static boolean isTooYoung(Cat cat) {
		return KittenStage.of(cat).compareTo(KittenStage.YOUNG_CAT) < 0;
	}
}
