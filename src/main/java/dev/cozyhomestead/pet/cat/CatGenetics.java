package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Decides a kitten's coat: usually one parent's breed, sometimes a cozy coat that only certain pairs can bring out. */
public final class CatGenetics {
	/** One in this many kittens of a matching pair gets the mixed coat. */
	private static final int MIX_ODDS = 5;

	private static final List<Cross> CROSSES = List.of(
			new Cross(vanilla("red"), vanilla("white"), cozy("cinnamon_roll")),
			new Cross(vanilla("red"), vanilla("persian"), cozy("cinnamon_roll")),
			new Cross(vanilla("white"), vanilla("persian"), cozy("cream_puff")),
			new Cross(vanilla("white"), vanilla("ragdoll"), cozy("cream_puff")),
			new Cross(vanilla("black"), vanilla("siamese"), cozy("cocoa_tuxedo")),
			new Cross(vanilla("black"), cozy("cinnamon_roll"), cozy("cocoa_tuxedo")),
			new Cross(vanilla("british_shorthair"), vanilla("siamese"), cozy("misty_lavender")),
			new Cross(vanilla("british_shorthair"), vanilla("ragdoll"), cozy("misty_lavender")),
			new Cross(vanilla("calico"), vanilla("red"), cozy("maple_tortie")),
			new Cross(vanilla("calico"), vanilla("tabby"), cozy("maple_tortie"))
	);

	private CatGenetics() {
	}

	private record Cross(Identifier first, Identifier second, Identifier kitten) {
		private boolean matches(Identifier a, Identifier b) {
			return first.equals(a) && second.equals(b) || first.equals(b) && second.equals(a);
		}
	}

	/** The coat this pair can bring out besides their own, if any. */
	public static @Nullable Identifier mixOf(Identifier mother, Identifier father) {
		for (Cross cross : CROSSES) {
			if (cross.matches(mother, father)) {
				return cross.kitten();
			}
		}
		return null;
	}

	public static Identifier kittenBreed(Identifier mother, Identifier father, RandomSource random) {
		Identifier mix = mixOf(mother, father);
		if (mix != null && random.nextInt(MIX_ODDS) == 0) {
			return mix;
		}
		return random.nextBoolean() ? mother : father;
	}

	private static Identifier vanilla(String path) {
		return Identifier.withDefaultNamespace(path);
	}

	private static Identifier cozy(String path) {
		return HomesteadConstants.id(path);
	}
}
