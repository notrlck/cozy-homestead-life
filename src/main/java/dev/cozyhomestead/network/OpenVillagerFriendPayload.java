package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

/** Opens the friendship screen. {@code favorite} is empty while unknown, {@code request} on days without one. */
public record OpenVillagerFriendPayload(
		int entityId,
		String name,
		int points,
		ItemStack favorite,
		ItemStack request,
		int reward,
		boolean giftedToday,
		boolean helpedToday
) implements CustomPacketPayload {
	public static final Type<OpenVillagerFriendPayload> TYPE = new Type<>(HomesteadConstants.id("open_villager_friend"));

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenVillagerFriendPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, OpenVillagerFriendPayload::entityId,
			ByteBufCodecs.STRING_UTF8, OpenVillagerFriendPayload::name,
			ByteBufCodecs.VAR_INT, OpenVillagerFriendPayload::points,
			ItemStack.OPTIONAL_STREAM_CODEC, OpenVillagerFriendPayload::favorite,
			ItemStack.OPTIONAL_STREAM_CODEC, OpenVillagerFriendPayload::request,
			ByteBufCodecs.VAR_INT, OpenVillagerFriendPayload::reward,
			ByteBufCodecs.BOOL, OpenVillagerFriendPayload::giftedToday,
			ByteBufCodecs.BOOL, OpenVillagerFriendPayload::helpedToday,
			OpenVillagerFriendPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
