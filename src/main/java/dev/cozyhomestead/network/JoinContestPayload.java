package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Enters today's contest at the Notice Board at {@code pos}. */
public record JoinContestPayload(BlockPos pos) implements CustomPacketPayload {
	public static final Type<JoinContestPayload> TYPE = new Type<>(HomesteadConstants.id("join_contest"));

	public static final StreamCodec<RegistryFriendlyByteBuf, JoinContestPayload> STREAM_CODEC =
			StreamCodec.composite(BlockPos.STREAM_CODEC, JoinContestPayload::pos, JoinContestPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
