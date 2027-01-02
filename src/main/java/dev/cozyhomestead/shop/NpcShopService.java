package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadEntities;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.network.OpenNpcShopPayload;
import dev.cozyhomestead.network.WithdrawCoinsPayload;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatHealth;
import dev.cozyhomestead.pet.dog.DogBreeds;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import dev.cozyhomestead.pet.hamster.HamsterVariant;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Server-authoritative buying, selling, adoption, and vet care for villager-run {@link NpcShop}s.
 * Every request re-checks that a matching villager is close by, so clients cannot trade remotely.
 */
public final class NpcShopService {
	public static final int VET_TREATMENT_PRICE = 10;
	private static final double SERVICE_RADIUS = 20.0;
	private static final double VET_CAT_RADIUS = 16.0;

	private NpcShopService() {
	}

	public static InteractionResult interact(Player player, Villager villager) {
		NpcShop shop = NpcShop.of(villager);
		if (shop == null || villager.isSleeping()) {
			return InteractionResult.PASS;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			villager.getLookControl().setLookAt(player);
			open(serverPlayer, shop);
		}
		return InteractionResult.SUCCESS;
	}

	/** Opens the shop if its villager is nearby, otherwise explains who is missing. */
	public static void open(ServerPlayer player, NpcShop shop) {
		if (isStaffed(player, shop)) {
			ServerPlayNetworking.send(player, new OpenNpcShopPayload(
					shop.ordinal(), MarketDemand.featured(player.level().getServer()).ordinal()));
		} else {
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.npc_shop.unstaffed", Component.translatable(shop.titleKey())));
		}
	}

	private static boolean isStaffed(ServerPlayer player, NpcShop shop) {
		return !player.level().getEntitiesOfClass(
				Villager.class, player.getBoundingBox().inflate(SERVICE_RADIUS), shop::isRunBy).isEmpty();
	}

	/** The Pet Store lists cats, dogs, and hamsters, in this order, before its supplies. */
	public static int petCount() {
		return CatBreeds.ALL.size() + DogBreeds.ALL.size() + HamsterVariant.values().length;
	}

	public static void buy(ServerPlayer player, @Nullable NpcShop shop, int index) {
		if (index < 0 || !canTrade(player, shop)) {
			return;
		}
		if (shop == NpcShop.ADOPTION) {
			if (index < CatBreeds.ALL.size()) {
				adopt(player, CatBreeds.ALL.get(index));
				return;
			}
			index -= CatBreeds.ALL.size();
			if (index < DogBreeds.ALL.size()) {
				adoptDog(player, DogBreeds.ALL.get(index));
				return;
			}
			index -= DogBreeds.ALL.size();
			if (index < HamsterVariant.values().length) {
				adoptHamster(player, HamsterVariant.values()[index]);
				return;
			}
			index -= HamsterVariant.values().length;
		}
		if (index >= shop.offers().size()) {
			return;
		}
		NpcShop.Offer offer = shop.offers().get(index);
		if (!CoinPurse.charge(player, offer.price())) {
			tooExpensive(player, offer.price());
			return;
		}
		CoinPurse.give(player, offer.item().asItem(), offer.count());
		tradeSound(player);
		if (offer.furniture()) {
			HomesteadAdvancements.grant(player, HomesteadAdvancements.HOME_FIRST_FURNITURE);
		}
	}

	private static void adopt(ServerPlayer player, CatBreeds.Breed breed) {
		if (!CoinPurse.canAfford(player, breed.price())) {
			tooExpensive(player, breed.price());
			return;
		}
		ServerLevel level = player.level();
		Cat cat = EntityTypes.CAT.spawn(level, player.blockPosition(), EntitySpawnReason.EVENT);
		if (cat == null) {
			return;
		}
		CoinPurse.charge(player, breed.price());
		CatBreeds.apply(cat, breed.id());
		cat.tame(player);
		CatCareHelper.setState(cat, CatCareHelper.getState(cat).adjust(0, 0, 0, 15));
		CatBreeds.collect(player, cat);
		level.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.6, cat.getZ(), 8, 0.3, 0.25, 0.3, 0.02);
		tradeSound(player);
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.npc_shop.adopted", Component.translatable(breed.translationKey())));
		HomesteadAdvancements.grant(player, HomesteadAdvancements.CAT_FIRST_ADOPTION);
	}

	private static void adoptDog(ServerPlayer player, ResourceKey<WolfVariant> coat) {
		if (!CoinPurse.canAfford(player, DogBreeds.PRICE)) {
			tooExpensive(player, DogBreeds.PRICE);
			return;
		}
		ServerLevel level = player.level();
		Wolf dog = EntityTypes.WOLF.spawn(level, player.blockPosition(), EntitySpawnReason.EVENT);
		if (dog == null) {
			return;
		}
		CoinPurse.charge(player, DogBreeds.PRICE);
		DogBreeds.apply(dog, coat);
		dog.tame(player);
		dog.setHealth(dog.getMaxHealth());
		level.sendParticles(ParticleTypes.HEART, dog.getX(), dog.getY() + 0.9, dog.getZ(), 8, 0.3, 0.25, 0.3, 0.02);
		tradeSound(player);
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.npc_shop.adopted", Component.translatable(DogBreeds.translationKey(coat))));
	}

	private static void adoptHamster(ServerPlayer player, HamsterVariant coat) {
		if (!CoinPurse.canAfford(player, HamsterVariant.ADOPTION_PRICE)) {
			tooExpensive(player, HamsterVariant.ADOPTION_PRICE);
			return;
		}
		ServerLevel level = player.level();
		HamsterEntity hamster = HomesteadEntities.HAMSTER.spawn(level, player.blockPosition(), EntitySpawnReason.EVENT);
		if (hamster == null) {
			return;
		}
		CoinPurse.charge(player, HamsterVariant.ADOPTION_PRICE);
		hamster.setVariant(coat);
		hamster.tame(player);
		level.sendParticles(ParticleTypes.HEART, hamster.getX(), hamster.getY() + 0.5, hamster.getZ(), 8, 0.3, 0.25, 0.3, 0.02);
		tradeSound(player);
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.npc_shop.adopted", Component.translatable(coat.translationKey())));
	}

	/** Sells from an inventory slot. {@code expected} guards against the slot changing since the player clicked. */
	public static void sell(ServerPlayer player, int slot, Item expected, boolean wholeStack) {
		if (slot < 0 || slot >= player.getInventory().getNonEquipmentItems().size() || !canTrade(player, NpcShop.STORE)) {
			return;
		}
		ItemStack stack = player.getInventory().getItem(slot);
		SellPrice price = SellPrice.of(stack);
		if (price == null || !stack.is(expected) || stack.getCount() < price.items()) {
			return;
		}
		Component name = stack.getHoverName();
		int amount = wholeStack ? stack.getCount() / price.items() * price.items() : price.items();
		int coins = MarketDemand.withBonus(price.coinsFor(amount), stack, MarketDemand.featured(player.level().getServer()));
		player.getInventory().removeItem(slot, amount);
		CoinPurse.give(player, HomesteadItems.HOMESTEAD_COIN, coins);
		tradeSound(player);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.npc_shop.sold", amount, name, coins));
	}

	/** Hands out Wallet coins as items, for trades with ordinary villagers. */
	public static void withdraw(ServerPlayer player, int amount) {
		if (!WithdrawCoinsPayload.AMOUNTS.contains(amount) || !player.isAlive() || player.isSpectator()) {
			return;
		}
		int withdrawn = CoinPurse.withdrawToInventory(player, amount);
		if (withdrawn > 0) {
			player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5f, 1.3f);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.wallet.withdrawn", withdrawn, CoinPurse.wallet(player)));
		}
	}

	public static void treatNearbyCats(ServerPlayer player) {
		if (!canTrade(player, NpcShop.VET)) {
			return;
		}
		List<Cat> sick = player.level().getEntitiesOfClass(
				Cat.class,
				player.getBoundingBox().inflate(VET_CAT_RADIUS),
				cat -> CatCareHelper.getState(cat).isSick() && (cat.isOwnedBy(player) || !cat.isTame())
		);
		if (sick.isEmpty()) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.vet.none_sick"));
			return;
		}
		for (Cat cat : sick) {
			if (!CoinPurse.charge(player, VET_TREATMENT_PRICE)) {
				tooExpensive(player, VET_TREATMENT_PRICE);
				return;
			}
			CatHealth.cure(cat, player);
		}
		tradeSound(player);
	}

	private static boolean canTrade(ServerPlayer player, @Nullable NpcShop shop) {
		return shop != null && player.isAlive() && !player.isSpectator() && isStaffed(player, shop);
	}

	private static void tooExpensive(ServerPlayer player, int price) {
		player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.7f, 1.0f);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.npc_shop.too_expensive", price));
	}

	private static void tradeSound(ServerPlayer player) {
		player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 0.7f, 1.1f);
	}
}
