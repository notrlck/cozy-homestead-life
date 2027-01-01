package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.shop.MarketStallBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class HomesteadNetworking {
	private HomesteadNetworking() {
	}

	public static void registerPayloads() {
		// Server -> Client
		PayloadTypeRegistry.clientboundPlay().register(OpenPetInspectPayload.TYPE, OpenPetInspectPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenMarketStallPayload.TYPE, OpenMarketStallPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DailySalesSummaryPayload.TYPE, DailySalesSummaryPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenGuidePayload.TYPE, OpenGuidePayload.STREAM_CODEC);

		// Client -> Server
		PayloadTypeRegistry.serverboundPlay().register(SetStallPricePayload.TYPE, SetStallPricePayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ToggleShopPayload.TYPE, ToggleShopPayload.STREAM_CODEC);
	}

	public static void registerServerReceivers() {
		ServerPlayNetworking.registerGlobalReceiver(SetStallPricePayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> {
				if (player.blockPosition().distSqr(payload.pos()) > 64.0) {
					return;
				}
				if (player.level().getBlockEntity(payload.pos()) instanceof MarketStallBlockEntity stall) {
					stall.setPrice(payload.slot(), payload.price());
				}
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(ToggleShopPayload.TYPE, (payload, context) -> {
			ServerPlayer player = context.player();
			context.server().execute(() -> {
				if (player.blockPosition().distSqr(payload.pos()) > 64.0) {
					return;
				}
				if (player.level().getBlockEntity(payload.pos()) instanceof MarketStallBlockEntity stall) {
					stall.setOpen(payload.open());
					if (payload.open()) {
						HomesteadAdvancements.grant(player, HomesteadAdvancements.SHOP_OPEN_SHOP);
					}
				}
			});
		});
	}
}
