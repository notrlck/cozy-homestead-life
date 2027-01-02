package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Opens the Tip Register after {@code collected} coins went to the Wallet. Sales come from the synced history. */
public record OpenRegisterPayload(int collected, int lifetimeTips) implements CustomPacketPayload {
	public static final Type<OpenRegisterPayload> TYPE = new Type<>(HomesteadConstants.id("open_register"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenRegisterPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, OpenRegisterPayload::collected,
			ByteBufCodecs.VAR_INT, OpenRegisterPayload::lifetimeTips,
			OpenRegisterPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
