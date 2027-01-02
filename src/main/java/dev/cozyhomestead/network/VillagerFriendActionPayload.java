package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** A gift or a fulfilled request, see the actions in {@code VillagerFriends}. */
public record VillagerFriendActionPayload(int entityId, int action) implements CustomPacketPayload {
	public static final Type<VillagerFriendActionPayload> TYPE = new Type<>(HomesteadConstants.id("villager_friend_action"));

	public static final StreamCodec<RegistryFriendlyByteBuf, VillagerFriendActionPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, VillagerFriendActionPayload::entityId,
			ByteBufCodecs.VAR_INT, VillagerFriendActionPayload::action,
			VillagerFriendActionPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
