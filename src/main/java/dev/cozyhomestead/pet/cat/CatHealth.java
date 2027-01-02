package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.feline.Cat;

/**
 * Rolls, displays, and cures gentle cat illnesses.
 */
public final class CatHealth {
	private static final int NEGLECT_THRESHOLD = 20;
	private static final int GOOD_CARE_THRESHOLD = 70;
	/** One in this many per care interval. */
	private static final int NEGLECT_ODDS = 25;
	private static final int RAIN_COLD_ODDS = 25;
	private static final int STORM_COLD_ODDS = 18;
	private static final int SYMPTOM_INTERVAL = 60;

	private CatHealth() {
	}

	/** Called once per care-decay interval for tamed cats. Returns the ailment the cat should have afterwards. */
	static CatAilment rollAilment(Cat cat, ServerLevel level, CatCareState state) {
		RandomSource random = cat.getRandom();
		if (state.isSick()) {
			boolean wellCaredFor = Math.min(Math.min(state.hunger(), state.thirst()), state.cleanliness()) >= GOOD_CARE_THRESHOLD;
			return wellCaredFor && random.nextInt(20) == 0 ? CatAilment.NONE : state.ailment();
		}
		int percent = HomesteadConfig.get().catIllnessPercent();
		if (percent == 0) {
			return CatAilment.NONE;
		}
		boolean soaked = level.isRainingAt(cat.blockPosition());
		int coldOdds = soaked ? (level.isThundering() ? STORM_COLD_ODDS : RAIN_COLD_ODDS) : NEGLECT_ODDS;
		if ((soaked || state.cleanliness() < NEGLECT_THRESHOLD) && strikes(random, coldOdds, percent)) {
			return CatAilment.COLD;
		}
		if (state.hunger() < NEGLECT_THRESHOLD && strikes(random, NEGLECT_ODDS, percent)) {
			return CatAilment.TUMMY_ACHE;
		}
		if (state.thirst() < NEGLECT_THRESHOLD && strikes(random, NEGLECT_ODDS, percent)) {
			return CatAilment.LOW_ENERGY;
		}
		return CatAilment.NONE;
	}

	private static boolean strikes(RandomSource random, int odds, int percent) {
		return random.nextInt(Math.max(1, odds * 100 / percent)) == 0;
	}

	static void tickSymptoms(Cat cat, ServerLevel level, CatAilment ailment) {
		if (ailment == CatAilment.NONE || cat.tickCount % SYMPTOM_INTERVAL != 0) {
			return;
		}
		level.sendParticles(ailment.particle(), cat.getX(), cat.getY() + 0.55, cat.getZ(), 5, 0.2, 0.15, 0.2, 0.02);
		if (ailment == CatAilment.COLD && cat.getRandom().nextInt(4) == 0) {
			cat.playSound(SoundEvents.PANDA_SNEEZE, 0.5f, 1.7f);
		} else if (ailment == CatAilment.LOW_ENERGY) {
			cat.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SYMPTOM_INTERVAL + 20, 0, true, false, false));
		}
	}

	public static void makeSick(Cat cat, CatAilment ailment) {
		CatCareHelper.setState(cat, CatCareHelper.getState(cat).withAilment(ailment));
		announce(cat, ailment);
	}

	static void announce(Cat cat, CatAilment ailment) {
		if (ailment != CatAilment.NONE && cat.getOwner() instanceof ServerPlayer owner) {
			owner.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.cat.fell_ill",
					cat.getDisplayName(),
					Component.translatable(ailment.translationKey())
			));
		}
	}

	public static void cure(Cat cat, ServerPlayer caretaker) {
		CatCareState state = CatCareHelper.getState(cat);
		CatCareHelper.setState(cat, state.withAilment(CatAilment.NONE).adjust(0, 15, 0, 6));
		cat.removeEffect(MobEffects.SLOWNESS);
		cat.heal(4.0f);
		if (cat.level() instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.6, cat.getZ(), 6, 0.3, 0.2, 0.3, 0.02);
		}
		caretaker.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.cat.cured",
				cat.getDisplayName(),
				Component.translatable(state.ailment().translationKey())
		));
		HomesteadAdvancements.grant(caretaker, HomesteadAdvancements.CAT_FIRST_CURE);
	}
}
