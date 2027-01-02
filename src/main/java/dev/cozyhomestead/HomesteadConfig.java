package dev.cozyhomestead;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings from {@code config/cozyhomestead.json}. The server's file decides the rules; a missing or invalid value
 * falls back to its default.
 *
 * @param needsSpeedPercent  how fast thirst, bathroom, and hygiene drain; 0 switches needs off and hides their bars
 * @param catIllnessPercent  how often cats fall ill; 0 switches illness off
 * @param cozyHomeAura       whether furniture slows needs and brings a short buff
 * @param seasonDays         Minecraft days per season; 0 switches seasons off
 * @param villageEvents      whether market days, fishing contests, and cat shows take place
 */
public record HomesteadConfig(
		int needsSpeedPercent,
		int catIllnessPercent,
		boolean cozyHomeAura,
		int seasonDays,
		boolean villageEvents
) {
	public static final HomesteadConfig DEFAULT = new HomesteadConfig(100, 100, true, 7, true);

	private static final Codec<HomesteadConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.intRange(0, 1000).fieldOf("needs_speed_percent").orElse(DEFAULT.needsSpeedPercent)
					.forGetter(HomesteadConfig::needsSpeedPercent),
			Codec.intRange(0, 1000).fieldOf("cat_illness_percent").orElse(DEFAULT.catIllnessPercent)
					.forGetter(HomesteadConfig::catIllnessPercent),
			Codec.BOOL.fieldOf("cozy_home_aura").orElse(DEFAULT.cozyHomeAura).forGetter(HomesteadConfig::cozyHomeAura),
			Codec.intRange(0, 365).fieldOf("season_days").orElse(DEFAULT.seasonDays).forGetter(HomesteadConfig::seasonDays),
			Codec.BOOL.fieldOf("village_events").orElse(DEFAULT.villageEvents).forGetter(HomesteadConfig::villageEvents)
	).apply(instance, HomesteadConfig::new));
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static volatile HomesteadConfig current = DEFAULT;

	public static HomesteadConfig get() {
		return current;
	}

	/** Reads the file again, creating it first if there is none. An unreadable file is left alone. */
	public static HomesteadConfig load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve(HomesteadConstants.MOD_ID + ".json");
		try {
			if (Files.exists(file)) {
				current = parse(Files.readString(file));
			} else {
				current = DEFAULT;
				Files.createDirectories(file.getParent());
				Files.writeString(file, GSON.toJson(CODEC.encodeStart(JsonOps.INSTANCE, DEFAULT).getOrThrow()) + "\n");
			}
		} catch (IOException | RuntimeException e) {
			HomesteadConstants.LOGGER.warn("Could not read {}, using default settings: {}", file.getFileName(), e.getMessage());
			current = DEFAULT;
		}
		return current;
	}

	public static HomesteadConfig parse(String json) {
		JsonElement element = JsonParser.parseString(json);
		return CODEC.parse(JsonOps.INSTANCE, element).getOrThrow();
	}

	public boolean needsEnabled() {
		return needsSpeedPercent > 0;
	}

	public boolean seasonsEnabled() {
		return seasonDays > 0;
	}

	/** Replaces the settings until the file is loaded again; for tests. */
	public static void override(HomesteadConfig config) {
		current = config;
	}
}
