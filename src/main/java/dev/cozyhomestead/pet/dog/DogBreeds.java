package dev.cozyhomestead.pet.dog;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.animal.wolf.WolfVariants;

import java.util.List;

/** Dogs for adoption: the nine coats of vanilla wolves. */
public final class DogBreeds {
	public static final int PRICE = 30;
	public static final List<ResourceKey<WolfVariant>> ALL = List.of(
			WolfVariants.PALE, WolfVariants.CHESTNUT, WolfVariants.WOODS, WolfVariants.ASHEN, WolfVariants.BLACK,
			WolfVariants.RUSTY, WolfVariants.SNOWY, WolfVariants.SPOTTED, WolfVariants.STRIPED);

	private DogBreeds() {
	}

	public static String translationKey(ResourceKey<WolfVariant> coat) {
		return translationKey(coat.identifier());
	}

	private static String translationKey(Identifier coat) {
		return "dog_coat." + coat.getNamespace() + "." + coat.getPath();
	}

	public static String translationKey(Wolf dog) {
		Holder<WolfVariant> coat = dog.get(DataComponents.WOLF_VARIANT);
		return translationKey(coat == null ? WolfVariants.DEFAULT.identifier()
				: coat.unwrapKey().orElse(WolfVariants.DEFAULT).identifier());
	}

	public static void apply(Wolf dog, ResourceKey<WolfVariant> coat) {
		dog.level().registryAccess().lookupOrThrow(Registries.WOLF_VARIANT).get(coat)
				.ifPresent(holder -> dog.setComponent(DataComponents.WOLF_VARIANT, holder));
	}
}
