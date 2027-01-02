package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.pet.cat.CatCollars;
import dev.cozyhomestead.shop.MarketStallBlockEntity;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.NpcShopService;
import dev.cozyhomestead.village.NoticeBoardBlock;
import dev.cozyhomestead.village.VillagerFriends;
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
		PayloadTypeRegistry.clientboundPlay().register(OpenNpcShopPayload.TYPE, OpenNpcShopPayload.STREAM_CODEC);

		PayloadTypeRegistry.clientboundPlay().register(OpenRegisterPayload.TYPE, OpenRegisterPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenVillagerFriendPayload.TYPE, OpenVillagerFriendPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(OpenNoticeBoardPayload.TYPE, OpenNoticeBoardPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(FamilyTreePayload.TYPE, FamilyTreePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(CollaredCatsPayload.TYPE, CollaredCatsPayload.STREAM_CODEC);

		// Client -> Server
		PayloadTypeRegistry.serverboundPlay().register(VillagerFriendActionPayload.TYPE, VillagerFriendActionPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(JoinContestPayload.TYPE, JoinContestPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SetStallPricePayload.TYPE, SetStallPricePayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ToggleShopPayload.TYPE, ToggleShopPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(BuyOfferPayload.TYPE, BuyOfferPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(SellItemPayload.TYPE, SellItemPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(TreatCatsPayload.TYPE, TreatCatsPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(WithdrawCoinsPayload.TYPE, WithdrawCoinsPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(RequestFamilyTreePayload.TYPE, RequestFamilyTreePayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(RequestCollaredCatsPayload.TYPE, RequestCollaredCatsPayload.STREAM_CODEC);
	}

	public static void registerServerReceivers() {
		ServerPlayNetworking.registerGlobalReceiver(BuyOfferPayload.TYPE, (payload, context) ->
				context.server().execute(() ->
						NpcShopService.buy(context.player(), NpcShop.byOrdinal(payload.shop()), payload.offer())));
		ServerPlayNetworking.registerGlobalReceiver(SellItemPayload.TYPE, (payload, context) ->
				context.server().execute(() ->
						NpcShopService.sell(context.player(), payload.slot(), payload.item(), payload.wholeStack())));
		ServerPlayNetworking.registerGlobalReceiver(TreatCatsPayload.TYPE, (payload, context) ->
				context.server().execute(() -> NpcShopService.treatNearbyCats(context.player())));
		ServerPlayNetworking.registerGlobalReceiver(WithdrawCoinsPayload.TYPE, (payload, context) ->
				context.server().execute(() -> NpcShopService.withdraw(context.player(), payload.amount())));

		ServerPlayNetworking.registerGlobalReceiver(VillagerFriendActionPayload.TYPE, (payload, context) ->
				context.server().execute(() -> VillagerFriends.act(context.player(), payload.entityId(), payload.action())));
		ServerPlayNetworking.registerGlobalReceiver(JoinContestPayload.TYPE, (payload, context) ->
				context.server().execute(() -> NoticeBoardBlock.joinContest(context.player(), payload.pos())));
		ServerPlayNetworking.registerGlobalReceiver(RequestFamilyTreePayload.TYPE, (payload, context) ->
				context.server().execute(() -> FamilyTreePayload.sendTo(context.player(), payload.catEntityId())));
		ServerPlayNetworking.registerGlobalReceiver(RequestCollaredCatsPayload.TYPE, (payload, context) ->
				context.server().execute(() -> CatCollars.openList(context.player())));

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
