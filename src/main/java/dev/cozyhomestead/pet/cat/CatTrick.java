package dev.cozyhomestead.pet.cat;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/** Tricks in the order a cat learns them, each with its animation and length in ticks. */
public enum CatTrick implements StringRepresentable {
	SIT_PRETTY("sit_pretty", CatAction.SIT_PRETTY, 50),
	SPIN("spin", CatAction.SPIN, 30),
	HIGH_FIVE("high_five", CatAction.HIGH_FIVE, 40),
	ROLL_OVER("roll_over", CatAction.ROLL_OVER, 50);

	public static final Codec<CatTrick> CODEC = StringRepresentable.fromEnum(CatTrick::values);

	private final String name;
	private final CatAction action;
	private final int duration;

	CatTrick(String name, CatAction action, int duration) {
		this.name = name;
		this.action = action;
		this.duration = duration;
	}

	public CatAction action() {
		return action;
	}

	public int duration() {
		return duration;
	}

	public String translationKey() {
		return "trick.cozyhomestead." + name;
	}

	@Override
	public String getSerializedName() {
		return name;
	}
}
