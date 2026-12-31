package dev.cozyhomestead;

import dev.cozyhomestead.farming.HomesteadFarming;
import dev.cozyhomestead.network.HomesteadNetworking;
import dev.cozyhomestead.shop.ShopEconomy;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class CozyHomesteadMod implements ModInitializer {
	@Override
	public void onInitialize() {
		// Initialize in strict dependency order for Minecraft 26.2 registries
		HomesteadComponents.initialize();
		HomesteadAttachments.initialize();
		HomesteadEntities.initialize();
		HomesteadBlocks.initialize();
		HomesteadItems.initialize();
		HomesteadBlockEntities.initialize();
		HomesteadRecipes.initialize();
		HomesteadCreativeTab.initialize();

		HomesteadFarming.registerCompostables();
		HomesteadNetworking.registerPayloads();
		HomesteadNetworking.registerServerReceivers();
		HomesteadCommands.initialize();

		ServerTickEvents.END_LEVEL_TICK.register(ShopEconomy::tickLevelDuskSummary);

		HomesteadConstants.LOGGER.info("Cozy Homestead Life initialized for Minecraft 26.2");
	}
}
