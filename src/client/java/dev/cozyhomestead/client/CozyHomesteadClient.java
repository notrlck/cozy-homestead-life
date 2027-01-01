package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadBlockEntities;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.network.DailySalesSummaryPayload;
import dev.cozyhomestead.network.OpenGuidePayload;
import dev.cozyhomestead.network.OpenMarketStallPayload;
import dev.cozyhomestead.network.OpenPetInspectPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.network.chat.Component;

public class CozyHomesteadClient implements ClientModInitializer {
	private static final SystemToast.SystemToastId DAILY_SALES_TOAST_ID = new SystemToast.SystemToastId(6000L);

	@Override
	public void onInitializeClient() {
		// Hamster model & entity renderer
		ModelLayerRegistry.registerModelLayer(HamsterModel.LAYER_LOCATION, HamsterModel::createBodyLayer);
		EntityRendererRegistry.register(HomesteadEntities.HAMSTER, HamsterRenderer::new);

		// Live 3D Cast-Iron Skillet ingredient & plated dish renderer
		BlockEntityRenderers.register(HomesteadBlockEntities.SKILLET, SkilletBlockEntityRenderer::new);

		// Compact Blaze3D sneaking Pet Care HUD overlay
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				HomesteadConstants.id("pet_care_hud"),
				PetCareHudOverlay::extractRenderState
		);

		// Clientbound networking receivers
		ClientPlayNetworking.registerGlobalReceiver(OpenPetInspectPayload.TYPE, (payload, context) ->
				context.client().execute(() -> context.client().gui.setScreen(new PetJournalScreen(payload))));

		ClientPlayNetworking.registerGlobalReceiver(OpenMarketStallPayload.TYPE, (payload, context) ->
				context.client().execute(() -> context.client().gui.setScreen(new MarketStallScreen(payload))));

		ClientPlayNetworking.registerGlobalReceiver(DailySalesSummaryPayload.TYPE, (payload, context) ->
				context.client().execute(() -> showDailySalesSummary(context.client(), payload)));

		ClientPlayNetworking.registerGlobalReceiver(OpenGuidePayload.TYPE, (payload, context) ->
				context.client().execute(() -> context.client().gui.setScreen(new HomesteadGuideScreen(payload.initialTab()))));

		HomesteadConstants.LOGGER.info("Cozy Homestead Life client initialized");
	}

	private static void showDailySalesSummary(Minecraft client, DailySalesSummaryPayload payload) {
		Component title = Component.translatable("toast.cozyhomestead.daily_sales.title", payload.dayNumber());
		Component body = Component.translatable(
				"toast.cozyhomestead.daily_sales.body",
				payload.itemsSold(),
				payload.coinsEarned()
		);
		SystemToast.add(client.gui.toastManager(), DAILY_SALES_TOAST_ID, title, body);

		if (client.player != null) {
			String best = payload.bestSeller().isEmpty() ? "Homestead Goods" : payload.bestSeller();
			client.player.sendSystemMessage(Component.translatable(
					"chat.cozyhomestead.daily_sales.report",
					payload.dayNumber(),
					payload.itemsSold(),
					payload.coinsEarned(),
					best
			).withStyle(ChatFormatting.GOLD));
		}
	}
}
