package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.feline.Cat;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Collectible cat breeds. A breed is simply a data-driven vanilla {@code cat_variant}, so the coat needs no
 * extra entity data; the five cozy coats ship in {@code data/cozyhomestead/cat_variant/}.
 */
public final class CatBreeds {
	public static final List<Breed> ALL = List.of(
			vanilla("tabby", 24),
			vanilla("black", 24),
			vanilla("red", 24),
			vanilla("white", 28),
			vanilla("all_black", 32),
			vanilla("british_shorthair", 36),
			vanilla("calico", 36),
			vanilla("siamese", 40),
			vanilla("ragdoll", 44),
			vanilla("persian", 48),
			vanilla("jellie", 56),
			cozy("cinnamon_roll", 64),
			cozy("cream_puff", 64),
			cozy("cocoa_tuxedo", 72),
			cozy("misty_lavender", 80),
			cozy("maple_tortie", 80)
	);

	private CatBreeds() {
	}

	public record Breed(Identifier id, int price) {
		public String translationKey() {
			return CatBreeds.translationKey(id);
		}
	}

	private static Breed vanilla(String path, int price) {
		return new Breed(Identifier.withDefaultNamespace(path), price);
	}

	private static Breed cozy(String path, int price) {
		return new Breed(HomesteadConstants.id(path), price);
	}

	public static String translationKey(Identifier id) {
		for (Breed breed : ALL) {
			if (breed.id().equals(id)) {
				return "breed.cozyhomestead." + id.getPath();
			}
		}
		return "breed.cozyhomestead.unknown";
	}

	public static @Nullable Identifier breedOf(Cat cat) {
		return cat.getVariant().unwrapKey().map(ResourceKey::identifier).orElse(null);
	}

	public static String translationKey(Cat cat) {
		Identifier id = breedOf(cat);
		return id == null ? "breed.cozyhomestead.unknown" : translationKey(id);
	}

	public static void apply(Cat cat, Identifier breed) {
		cat.level().registryAccess().lookupOrThrow(Registries.CAT_VARIANT).get(breed)
				.ifPresent(holder -> cat.setComponent(DataComponents.CAT_VARIANT, holder));
	}

	public static Identifier random(RandomSource random) {
		return ALL.get(random.nextInt(ALL.size())).id();
	}

	/** Adds the cat's breed to the player's collection if it is a known breed they have not recorded yet. */
	public static void collect(ServerPlayer player, Cat cat) {
		Identifier id = breedOf(cat);
		if (id == null || ALL.stream().noneMatch(breed -> breed.id().equals(id))) {
			return;
		}
		List<Identifier> collected = player.getAttachedOrCreate(HomesteadAttachments.CAT_BREEDS);
		if (!collected.contains(id)) {
			List<Identifier> updated = new ArrayList<>(collected);
			updated.add(id);
			player.setAttached(HomesteadAttachments.CAT_BREEDS, List.copyOf(updated));
		}
	}
}
