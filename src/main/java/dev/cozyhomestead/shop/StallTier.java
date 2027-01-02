package dev.cozyhomestead.shop;

import net.minecraft.util.RandomSource;

import java.util.Locale;

/** Stall reputation, earned through lifetime sales. Better-known stalls see customers return sooner and tip more. */
public enum StallTier {
	NEIGHBORHOOD_STALL(0, 100, 0),
	VILLAGE_FAVORITE(40, 85, 35),
	HOMESTEAD_EMPORIUM(150, 70, 70);

	private final int salesNeeded;
	private final int returnDelayPercent;
	private final int extraTipChance;

	StallTier(int salesNeeded, int returnDelayPercent, int extraTipChance) {
		this.salesNeeded = salesNeeded;
		this.returnDelayPercent = returnDelayPercent;
		this.extraTipChance = extraTipChance;
	}

	public static StallTier forSales(int totalSales) {
		StallTier reached = NEIGHBORHOOD_STALL;
		for (StallTier tier : values()) {
			if (totalSales >= tier.salesNeeded) {
				reached = tier;
			}
		}
		return reached;
	}

	public int number() {
		return ordinal() + 1;
	}

	/** Sales still needed for the next tier, or 0 at the top. */
	public int salesToNext(int totalSales) {
		return ordinal() + 1 < values().length ? values()[ordinal() + 1].salesNeeded - totalSales : 0;
	}

	/** How long a villager waits before shopping again. */
	public int returnDelay(int baseTicks) {
		return baseTicks * returnDelayPercent / 100;
	}

	public int rollExtraTip(RandomSource random) {
		return random.nextInt(100) < extraTipChance ? 1 : 0;
	}

	public String translationKey() {
		return "stall_tier.cozyhomestead." + name().toLowerCase(Locale.ROOT);
	}
}
