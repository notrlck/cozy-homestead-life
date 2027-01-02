package dev.cozyhomestead.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadConfig;
import dev.cozyhomestead.pet.PetBonds;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** Village events, each on its own weekday. */
public enum VillageEvent implements StringRepresentable {
	FISHING_CONTEST(3),
	MARKET_DAY(5),
	CAT_SHOW(7);

	public static final Codec<VillageEvent> CODEC = StringRepresentable.fromEnum(VillageEvent::values);
	public static final int WEEK = 7;

	private final int weekday;

	VillageEvent(int weekday) {
		this.weekday = weekday;
	}

	/** An event moved to one particular day by command. */
	public record Scheduled(int day, VillageEvent event) {
		public static final Codec<Scheduled> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("day").forGetter(Scheduled::day),
				VillageEvent.CODEC.fieldOf("event").forGetter(Scheduled::event)
		).apply(instance, Scheduled::new));
	}

	/** The event {@code daysAhead} days from today, or null on an ordinary day. */
	public static @Nullable VillageEvent on(MinecraftServer server, int daysAhead) {
		if (!HomesteadConfig.get().villageEvents()) {
			return null;
		}
		int day = PetBonds.today(server.overworld()) + daysAhead;
		Scheduled scheduled = server.overworld().getAttached(HomesteadAttachments.SCHEDULED_EVENT);
		if (scheduled != null && scheduled.day() == day) {
			return scheduled.event();
		}
		for (VillageEvent event : values()) {
			if (Math.floorMod(day, WEEK) == event.weekday % WEEK) {
				return event;
			}
		}
		return null;
	}

	public static @Nullable VillageEvent today(MinecraftServer server) {
		return on(server, 0);
	}

	public static @Nullable VillageEvent byOrdinal(int ordinal) {
		return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
	}

	public String translationKey() {
		return "event.cozyhomestead." + getSerializedName();
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}
}
