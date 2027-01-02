package dev.cozyhomestead.pet.cat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.HomesteadAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.feline.Cat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * A cat's relatives as they were known when it (or its kitten) was born, so the family tree survives lost parents.
 * Cats without a recorded birth are generation 1.
 */
public record CatFamily(int generation, Optional<Parent> mother, Optional<Parent> father, List<Kin> children) {
	public static final int MAX_CHILDREN = 16;
	public static final CatFamily DEFAULT = new CatFamily(1, Optional.empty(), Optional.empty(), List.of());

	public static final Codec<CatFamily> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("generation", 1).forGetter(CatFamily::generation),
			Parent.CODEC.optionalFieldOf("mother").forGetter(CatFamily::mother),
			Parent.CODEC.optionalFieldOf("father").forGetter(CatFamily::father),
			Kin.CODEC.listOf().optionalFieldOf("children", List.of()).forGetter(CatFamily::children)
	).apply(instance, CatFamily::new));

	public static CatFamily of(Cat cat) {
		return cat.getAttachedOrElse(HomesteadAttachments.CAT_FAMILY, DEFAULT);
	}

	public CatFamily withChild(Kin child) {
		List<Kin> updated = new ArrayList<>(children);
		if (updated.size() >= MAX_CHILDREN) {
			updated.removeFirst();
		}
		updated.add(child);
		return new CatFamily(generation, mother, father, List.copyOf(updated));
	}

	/** One relative. The name is empty while the cat has none. */
	public record Kin(UUID id, String name, Identifier breed) {
		private static final Identifier UNKNOWN_BREED = Identifier.withDefaultNamespace("unknown");

		public static final Codec<Kin> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.fieldOf("id").forGetter(Kin::id),
				Codec.STRING.optionalFieldOf("name", "").forGetter(Kin::name),
				Identifier.CODEC.optionalFieldOf("breed", UNKNOWN_BREED).forGetter(Kin::breed)
		).apply(instance, Kin::new));

		public static final StreamCodec<ByteBuf, Kin> STREAM_CODEC = StreamCodec.composite(
				UUIDUtil.STREAM_CODEC, Kin::id,
				ByteBufCodecs.STRING_UTF8, Kin::name,
				Identifier.STREAM_CODEC, Kin::breed,
				Kin::new
		);

		public static Kin of(Cat cat) {
			Identifier breed = CatBreeds.breedOf(cat);
			Component name = cat.getCustomName();
			return new Kin(cat.getUUID(), name == null ? "" : name.getString(), breed == null ? UNKNOWN_BREED : breed);
		}

		public Component breedName() {
			return Component.translatable(CatBreeds.translationKey(breed));
		}

		public Component displayName() {
			return name.isEmpty() ? breedName() : Component.literal(name);
		}
	}

	/** A parent together with its own parents, the kitten's grandparents. */
	public record Parent(Kin cat, Optional<Kin> mother, Optional<Kin> father) {
		public static final Codec<Parent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Kin.CODEC.fieldOf("cat").forGetter(Parent::cat),
				Kin.CODEC.optionalFieldOf("mother").forGetter(Parent::mother),
				Kin.CODEC.optionalFieldOf("father").forGetter(Parent::father)
		).apply(instance, Parent::new));

		public static final StreamCodec<ByteBuf, Parent> STREAM_CODEC = StreamCodec.composite(
				Kin.STREAM_CODEC, Parent::cat,
				ByteBufCodecs.optional(Kin.STREAM_CODEC), Parent::mother,
				ByteBufCodecs.optional(Kin.STREAM_CODEC), Parent::father,
				Parent::new
		);

		public static Parent of(Cat cat) {
			CatFamily family = CatFamily.of(cat);
			return new Parent(Kin.of(cat), family.mother().map(Parent::cat), family.father().map(Parent::cat));
		}
	}
}
