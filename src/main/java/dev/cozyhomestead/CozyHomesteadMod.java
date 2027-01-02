package dev.cozyhomestead;

import dev.cozyhomestead.farming.HomesteadFarming;
import dev.cozyhomestead.home.VillageStarterSpawn;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import dev.cozyhomestead.network.HomesteadNetworking;
import dev.cozyhomestead.pet.Petting;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCollars;
import dev.cozyhomestead.pet.cat.CatStrays;
import dev.cozyhomestead.pet.dog.DogCare;
import dev.cozyhomestead.season.Seasons;
import dev.cozyhomestead.shop.NpcShopService;
import dev.cozyhomestead.shop.SalesBook;
import dev.cozyhomestead.shop.ShopEconomy;
import dev.cozyhomestead.village.VillageContests;
import dev.cozyhomestead.village.VillagerFriends;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.npc.villager.Villager;

public class CozyHomesteadMod implements ModInitializer {
	@Override
	public void onInitialize() {
		HomesteadConfig.load();

		// Initialize in strict dependency order for Minecraft 26.2 registries
		HomesteadComponents.initialize();
		HomesteadAttachments.initialize();
		HomesteadEntities.initialize();
		HomesteadBlocks.initialize();
		HomesteadItems.initialize();
		HomesteadBlockEntities.initialize();
		HomesteadVillagers.initialize();
		HomesteadWorldgen.initialize();
		HomesteadRecipes.initialize();
		HomesteadCreativeTab.initialize();

		HomesteadFarming.registerCompostables();
		HomesteadNetworking.registerPayloads();
		HomesteadNetworking.registerServerReceivers();
		HomesteadCommands.initialize();
		CatCollars.initialize();

		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (player.isSpectator()) {
				return InteractionResult.PASS;
			}
			InteractionResult petted = Petting.tryPet(entity, player, hand);
			if (petted != InteractionResult.PASS) {
				return petted;
			}
			if (entity instanceof Wolf wolf) {
				return DogCare.interact(wolf, player, hand);
			}
			if (entity instanceof Cat cat) {
				return CatCareHelper.interact(cat, player, hand);
			}
			if (entity instanceof Villager villager) {
				InteractionResult befriended = hand == InteractionHand.MAIN_HAND
						? VillagerFriends.interact(player, villager, player.getMainHandItem())
						: InteractionResult.PASS;
				return befriended == InteractionResult.PASS ? NpcShopService.interact(player, villager) : befriended;
			}
			return InteractionResult.PASS;
		});

		ServerTickEvents.END_LEVEL_TICK.register(ShopEconomy::tickLevelDuskSummary);
		ServerTickEvents.END_LEVEL_TICK.register(CatStrays::tickSpawning);
		ServerTickEvents.END_SERVER_TICK.register(PlayerNeedsManager::tick);
		ServerTickEvents.END_SERVER_TICK.register(Seasons::tick);
		ServerTickEvents.END_SERVER_TICK.register(VillageContests::tick);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			VillageStarterSpawn.onPlayerJoin(handler.getPlayer(), server);
			SalesBook.onJoin(handler.getPlayer());
			CatCollars.onJoin(handler.getPlayer());
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SalesBook.onLeave(handler.getPlayer()));

		HomesteadConstants.LOGGER.info("Cozy Homestead Life initialized for Minecraft 26.2");
	}
}
