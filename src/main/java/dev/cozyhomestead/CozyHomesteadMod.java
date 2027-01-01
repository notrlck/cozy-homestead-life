package dev.cozyhomestead;

import dev.cozyhomestead.farming.HomesteadFarming;
import dev.cozyhomestead.network.HomesteadNetworking;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.shop.ShopEconomy;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.feline.Cat;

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

		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (!player.isSpectator() && entity instanceof Cat cat) {
				return CatCareHelper.tryFeedFreshCookedFish(cat, player, player.getItemInHand(hand));
			}
			return InteractionResult.PASS;
		});

		ServerTickEvents.END_LEVEL_TICK.register(ShopEconomy::tickLevelDuskSummary);

		HomesteadConstants.LOGGER.info("Cozy Homestead Life initialized for Minecraft 26.2");
	}
}
