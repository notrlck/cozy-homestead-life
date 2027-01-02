package dev.cozyhomestead.pet;

import dev.cozyhomestead.HomesteadAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;

/** Remembers the Minecraft day each cat and hamster joined the family. */
public final class PetBonds {
	public static final int UNKNOWN_DAY = -1;

	private PetBonds() {
	}

	/** Days are counted from 1, like the daily sales summary. */
	public static int today(Level level) {
		Level clock = level instanceof ServerLevel serverLevel ? serverLevel.getServer().overworld() : level;
		return (int) Math.floorDiv(clock.getDefaultClockTime(), 24000L) + 1;
	}

	/** Covers every way of taming. Pets tamed before this was tracked count from the day they are first seen. */
	public static void tick(TamableAnimal pet) {
		if (pet.isTame() && !pet.hasAttached(HomesteadAttachments.ADOPTED_DAY)) {
			pet.setAttached(HomesteadAttachments.ADOPTED_DAY, today(pet.level()));
		}
	}

	public static int adoptedDay(Entity pet) {
		return pet.getAttachedOrElse(HomesteadAttachments.ADOPTED_DAY, UNKNOWN_DAY);
	}

	public static int daysTogether(Entity pet) {
		int adopted = adoptedDay(pet);
		return adopted == UNKNOWN_DAY ? 0 : Math.max(0, today(pet.level()) - adopted);
	}
}
