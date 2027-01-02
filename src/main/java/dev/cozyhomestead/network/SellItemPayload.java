package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.Item;

public record SellItemPayload(int slot, Item item, boolean wholeStack) implements CustomPacketPayload {
	public static final Type<SellItemPayload> TYPE = new Type<>(HomesteadConstants.id("sell_item"));

	public static final StreamCodec<RegistryFriendlyByteBuf, SellItemPayload> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SellItemPayload::slot,
			ByteBufCodecs.registry(Registries.ITEM), SellItemPayload::item,
			ByteBufCodecs.BOOL, SellItemPayload::wholeStack,
			SellItemPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
