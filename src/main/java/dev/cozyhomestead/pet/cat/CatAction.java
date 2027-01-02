package dev.cozyhomestead.pet.cat;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a cat is visibly doing at a piece of cat furniture or when asked for a trick. Synced to clients, which pose the model to match.
 */
public enum CatAction {
	NONE, SCRATCH, DIG, POOP, EAT, DRINK, PLAY, SIT_PRETTY, SPIN, HIGH_FIVE, ROLL_OVER;

	private static final CatAction[] VALUES = values();

	public static final StreamCodec<ByteBuf, CatAction> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(
			index -> index >= 0 && index < VALUES.length ? VALUES[index] : NONE, CatAction::ordinal);

	/** Client-side view of the action with a short blend in and out. Implemented by every cat through a mixin. */
	public interface Animated {
		CatAction cozyhomestead$shownAction();

		float cozyhomestead$actionAmount(float partialTick);

		/** Ticks since the shown action began. */
		float cozyhomestead$actionTime(float partialTick);
	}
}
