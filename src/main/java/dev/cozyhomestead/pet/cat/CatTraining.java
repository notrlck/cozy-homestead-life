package dev.cozyhomestead.pet.cat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.HomesteadAttachments;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.feline.Cat;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Trick progress of one cat (0..100 each, 100 is learned).
 *
 * @param focus how many practice rounds the cat still has in it after its last treat
 * @param performed counts shown tricks, so a request walks through everything the cat knows
 */
public record CatTraining(Map<CatTrick, Integer> progress, int focus, int performed) {
	public static final int LEARNED = 100;
	public static final int MAX_FOCUS = 6;
	public static final CatTraining DEFAULT = new CatTraining(Map.of(), 0, 0);

	public static final Codec<CatTraining> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.unboundedMap(CatTrick.CODEC, Codec.INT).optionalFieldOf("progress", Map.of()).forGetter(CatTraining::progress),
			Codec.INT.optionalFieldOf("focus", 0).forGetter(CatTraining::focus),
			Codec.INT.optionalFieldOf("performed", 0).forGetter(CatTraining::performed)
	).apply(instance, CatTraining::new));

	public CatTraining {
		progress = Map.copyOf(progress);
		focus = Mth.clamp(focus, 0, MAX_FOCUS);
	}

	public static CatTraining of(Cat cat) {
		return cat.getAttachedOrElse(HomesteadAttachments.CAT_TRAINING, DEFAULT);
	}

	public int progressOf(CatTrick trick) {
		return progress.getOrDefault(trick, 0);
	}

	public List<CatTrick> learned() {
		return Arrays.stream(CatTrick.values()).filter(trick -> progressOf(trick) >= LEARNED).toList();
	}

	/** The trick the cat is working on, or null once it knows them all. */
	public @Nullable CatTrick current() {
		return Arrays.stream(CatTrick.values()).filter(trick -> progressOf(trick) < LEARNED).findFirst().orElse(null);
	}

	public CatTraining withFocus(int newFocus) {
		return new CatTraining(progress, newFocus, performed);
	}

	public CatTraining practiced(CatTrick trick, int gain) {
		Map<CatTrick, Integer> updated = new EnumMap<>(CatTrick.class);
		updated.putAll(progress);
		updated.put(trick, Math.min(LEARNED, progressOf(trick) + gain));
		return new CatTraining(updated, focus - 1, performed);
	}

	public CatTraining withPerformed() {
		return new CatTraining(progress, focus, performed + 1);
	}
}
