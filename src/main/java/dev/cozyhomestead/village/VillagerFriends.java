package dev.cozyhomestead.village;

import com.mojang.serialization.Codec;
import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.network.OpenVillagerFriendPayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.ShopPreference;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Friendships with villagers. Each villager has a name, one favorite thing, and now and then a small request; all
 * three follow from its UUID, so only the friendship itself is stored.
 */
public final class VillagerFriends {
	public static final Codec<Map<UUID, Friendship>> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Friendship.CODEC);

	public static final int ACTION_GIFT = 0;
	public static final int ACTION_REQUEST = 1;

	private static final int FAVORITE_GIFT_POINTS = 10;
	private static final int GIFT_POINTS = 4;
	private static final int REQUEST_POINTS = 8;
	private static final int FAVORITE_PURCHASE_POINTS = 3;
	private static final int PURCHASE_POINTS = 1;
	private static final int PRESENT_INTERVAL_DAYS = 3;
	private static final double REACH = 8.0;

	private static final List<String> NAMES = List.of(
			"Hazel", "Rowan", "Clover", "Basil", "Marigold", "Bramble", "Juniper", "Oswald", "Poppy", "Alder",
			"Fern", "Barnaby", "Willow", "Tobias", "Maple", "Edith", "Sorrel", "Wilfred", "Primrose", "Cedric",
			"Ivy", "Linden", "Agnes", "Birch", "Nettie", "Ambrose", "Olive", "Percy", "Saffron", "Mabel",
			"Thistle", "Gilbert", "Dahlia", "Rufus", "Winnie", "Ash", "Beatrix", "Florian", "Tansy", "Humphrey");

	private VillagerFriends() {
	}

	/** A favor a villager asks for on one day, paid better than the stall. */
	public record Request(Item item, int count, int reward) {
	}

	// Holder keeps the lists from touching items before registration
	private static final class Wishes {
		private static final List<Item> FAVORITES = List.of(
				HomesteadItems.TOMATO_BASIL_SOUP, HomesteadItems.STRAWBERRY_PASTRY, HomesteadItems.LAVENDER_HERBAL_TEA,
				HomesteadItems.HOMESTEAD_STEW, HomesteadItems.HERB_BASTED_FISH, HomesteadItems.FLUFFY_PANCAKES,
				HomesteadItems.HERB_BREAD, HomesteadItems.LAVENDER_COOKIES, HomesteadItems.STRAWBERRY_PIE,
				HomesteadItems.STRAWBERRY, HomesteadItems.TOMATO, HomesteadBlocks.LAVENDER.asItem(),
				HomesteadBlocks.COZY_SUNFLOWER.asItem(), Items.COOKED_SALMON, Items.PUMPKIN_PIE, Items.COOKIE);
		private static final List<Item> REQUESTS = List.of(
				HomesteadItems.TOMATO_BASIL_SOUP, HomesteadItems.HOMESTEAD_STEW, HomesteadItems.LAVENDER_HERBAL_TEA,
				HomesteadItems.GARDEN_OMELETTE, HomesteadItems.HERB_BREAD, HomesteadItems.TOMATO,
				HomesteadItems.STRAWBERRY, HomesteadItems.CULINARY_HERBS, HomesteadBlocks.LAVENDER.asItem(),
				Items.COD, Items.SALMON, Items.BREAD);
	}

	public static Friendship get(Villager villager, UUID playerId) {
		return villager.getAttachedOrElse(HomesteadAttachments.FRIENDSHIPS, Map.of()).getOrDefault(playerId, Friendship.NONE);
	}

	public static void set(Villager villager, UUID playerId, Friendship friendship) {
		Map<UUID, Friendship> updated = new HashMap<>(villager.getAttachedOrElse(HomesteadAttachments.FRIENDSHIPS, Map.of()));
		updated.put(playerId, friendship);
		villager.setAttached(HomesteadAttachments.FRIENDSHIPS, Map.copyOf(updated));
	}

	public static Item favorite(Villager villager) {
		return Wishes.FAVORITES.get(Math.floorMod(villager.getUUID().hashCode(), Wishes.FAVORITES.size()));
	}

	/** The villager's request for {@code day}; it has one on about every other day. */
	public static @Nullable Request request(Villager villager, int day) {
		RandomSource random = RandomSource.create(villager.getUUID().getLeastSignificantBits() ^ day * 0x9E3779B97F4A7C15L);
		if (random.nextInt(2) == 0) {
			return null;
		}
		Item item = Wishes.REQUESTS.get(random.nextInt(Wishes.REQUESTS.size()));
		int price = ShopPreference.suggestedPrice(new ItemStack(item));
		int count = price >= 6 ? 1 + random.nextInt(3) : 3 + random.nextInt(4);
		return new Request(item, count, (price * count * 3 + 1) / 2);
	}

	/** Gives the villager its name, unless a player already named it. */
	public static void introduce(Villager villager) {
		if (!villager.hasCustomName()) {
			villager.setCustomName(Component.literal(
					NAMES.get((int) Math.floorMod(villager.getUUID().getMostSignificantBits(), (long) NAMES.size()))));
		}
	}

	/** Sneaking and using a villager opens the friendship screen instead of trades. */
	public static InteractionResult interact(Player player, Villager villager, ItemStack held) {
		if (!player.isSecondaryUseActive() || villager.isBaby() || !villager.isAlive() || villager.isSleeping()
				|| held.is(Items.NAME_TAG) || held.is(Items.LEAD)) {
			return InteractionResult.PASS;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			introduce(villager);
			villager.getLookControl().setLookAt(player);
			offerPresent(serverPlayer, villager);
			sendScreen(serverPlayer, villager);
		}
		return InteractionResult.SUCCESS;
	}

	private static void sendScreen(ServerPlayer player, Villager villager) {
		int today = PetBonds.today(player.level());
		Friendship friendship = get(villager, player.getUUID());
		Request request = request(villager, today);
		ItemStack favorite = friendship.level() == Friendship.Level.STRANGER ? ItemStack.EMPTY : new ItemStack(favorite(villager));
		ServerPlayNetworking.send(player, new OpenVillagerFriendPayload(
				villager.getId(),
				villager.getName().getString(),
				friendship.points(),
				favorite,
				request == null ? ItemStack.EMPTY : new ItemStack(request.item(), request.count()),
				request == null ? 0 : request.reward(),
				friendship.lastGiftDay() == today,
				friendship.lastRequestDay() == today
		));
	}

	public static void act(ServerPlayer player, int entityId, int action) {
		if (!(player.level().getEntity(entityId) instanceof Villager villager) || !villager.isAlive() || villager.isBaby()
				|| !player.isAlive() || player.isSpectator() || villager.distanceToSqr(player) > REACH * REACH) {
			return;
		}
		switch (action) {
			case ACTION_GIFT -> gift(player, villager);
			case ACTION_REQUEST -> fulfill(player, villager);
			default -> {
				return;
			}
		}
		sendScreen(player, villager);
	}

	private static void gift(ServerPlayer player, Villager villager) {
		int today = PetBonds.today(player.level());
		Friendship friendship = get(villager, player.getUUID());
		ItemStack held = player.getMainHandItem();
		if (friendship.lastGiftDay() == today || held.isEmpty()) {
			return;
		}
		boolean favorite = held.is(favorite(villager));
		if (!favorite && !ShopPreference.isDesiredByVillager(villager, held)) {
			villager.level().playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 0.7f, 1.0f);
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.friend.no_thanks", villager.getName()));
			return;
		}
		player.sendOverlayMessage(Component.translatable(
				favorite ? "message.cozyhomestead.friend.loves_gift" : "message.cozyhomestead.friend.likes_gift",
				villager.getName(), held.getHoverName()));
		held.consume(1, player);
		improve(player, villager, friendship.giftedOn(today), favorite ? FAVORITE_GIFT_POINTS : GIFT_POINTS);
	}

	private static void fulfill(ServerPlayer player, Villager villager) {
		int today = PetBonds.today(player.level());
		Friendship friendship = get(villager, player.getUUID());
		Request request = request(villager, today);
		if (request == null || friendship.lastRequestDay() == today) {
			return;
		}
		if (player.getInventory().countItem(request.item()) < request.count()) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.friend.request_missing",
					request.count(), new ItemStack(request.item()).getHoverName()));
			return;
		}
		player.getInventory().clearOrCountMatchingItems(
				stack -> stack.is(request.item()), request.count(), player.inventoryMenu.getCraftSlots());
		CoinPurse.deposit(player, request.reward());
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.friend.request_done", villager.getName(), request.reward()));
		improve(player, villager, friendship.helpedOn(today), REQUEST_POINTS);
	}

	private static void improve(ServerPlayer player, Villager villager, Friendship friendship, int points) {
		Friendship updated = friendship.plus(points);
		set(villager, player.getUUID(), updated);
		ServerLevel level = player.level();
		level.sendParticles(ParticleTypes.HEART, villager.getX(), villager.getY() + 2.0, villager.getZ(), 4, 0.3, 0.2, 0.3, 0.02);
		level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.8f, 1.1f);
		announceLevel(player, villager, friendship.level(), updated.level());
	}

	private static void announceLevel(ServerPlayer player, Villager villager, Friendship.Level before, Friendship.Level after) {
		if (after == before) {
			return;
		}
		player.sendSystemMessage(Component.translatable("message.cozyhomestead.friend.level",
				villager.getName(), Component.translatable(after.translationKey())));
		if (after.compareTo(Friendship.Level.FRIEND) >= 0) {
			HomesteadAdvancements.grant(player, HomesteadAdvancements.VILLAGE_FIRST_FRIEND);
		}
	}

	private static void offerPresent(ServerPlayer player, Villager villager) {
		int today = PetBonds.today(player.level());
		Friendship friendship = get(villager, player.getUUID());
		if (friendship.level() != Friendship.Level.BEST_FRIEND || today - friendship.lastPresentDay() < PRESENT_INTERVAL_DAYS) {
			return;
		}
		List<ItemStack> presents = List.of(
				new ItemStack(Items.COOKIE, 4),
				new ItemStack(HomesteadBlocks.COZY_SUNFLOWER, 2),
				new ItemStack(HomesteadItems.STRAWBERRY, 4),
				new ItemStack(HomesteadItems.DRIED_LAVENDER, 3),
				new ItemStack(Items.HONEY_BOTTLE));
		ItemStack present = presents.get(villager.getRandom().nextInt(presents.size()));
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.friend.present", villager.getName(), present.getHoverName(), present.getCount()));
		if (!player.getInventory().add(present)) {
			player.drop(present, false);
		}
		set(villager, player.getUUID(), friendship.presentOn(today));
	}

	/** Regular customers warm to the stall's owner, more so when they find their favorite there. */
	public static void onPurchase(Villager villager, UUID ownerId, ItemStack bought) {
		introduce(villager);
		Friendship before = get(villager, ownerId);
		Friendship after = before.plus(bought.is(favorite(villager)) ? FAVORITE_PURCHASE_POINTS : PURCHASE_POINTS);
		set(villager, ownerId, after);
		if (villager.level() instanceof ServerLevel level
				&& level.getServer().getPlayerList().getPlayer(ownerId) instanceof ServerPlayer owner) {
			announceLevel(owner, villager, before.level(), after.level());
		}
	}
}
