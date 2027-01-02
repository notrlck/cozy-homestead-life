package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Asks for Wallet coins as physical Homestead Coins. The server only accepts one of {@link #AMOUNTS}. */
public record WithdrawCoinsPayload(int amount) implements CustomPacketPayload {
	public static final List<Integer> AMOUNTS = List.of(1, 8, 64);

	public static final Type<WithdrawCoinsPayload> TYPE = new Type<>(HomesteadConstants.id("withdraw_coins"));

	public static final StreamCodec<RegistryFriendlyByteBuf, WithdrawCoinsPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, WithdrawCoinsPayload::amount,
			WithdrawCoinsPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
