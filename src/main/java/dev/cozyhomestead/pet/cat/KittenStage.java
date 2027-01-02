package dev.cozyhomestead.pet.cat;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.feline.Cat;

import java.util.Locale;

/** How far a kitten has grown up, derived from the vanilla age that counts from -24000 up to 0. */
public enum KittenStage {
	NEWBORN(0), PLAYFUL_KITTEN(30), YOUNG_CAT(70), ADULT(100);

	private final int fromPercent;

	KittenStage(int fromPercent) {
		this.fromPercent = fromPercent;
	}

	/** Server side only: clients know whether a cat is a baby, but not its age. */
	public static int growthPercent(Cat cat) {
		if (!cat.isBaby()) {
			return 100;
		}
		return Math.clamp(100L - cat.getAge() * 100L / AgeableMob.BABY_START_AGE, 0, 99);
	}

	public static KittenStage of(Cat cat) {
		int percent = growthPercent(cat);
		KittenStage stage = NEWBORN;
		for (KittenStage candidate : values()) {
			if (percent >= candidate.fromPercent) {
				stage = candidate;
			}
		}
		return stage;
	}

	public String translationKey() {
		return "stage.cozyhomestead." + name().toLowerCase(Locale.ROOT);
	}
}
