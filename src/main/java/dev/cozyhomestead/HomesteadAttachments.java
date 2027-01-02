package dev.cozyhomestead;

import com.mojang.serialization.Codec;
import dev.cozyhomestead.needs.PlayerNeeds;
import dev.cozyhomestead.pet.cat.CatAction;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatFamily;
import dev.cozyhomestead.pet.cat.CatTraining;
import dev.cozyhomestead.pet.cat.CatTrick;
import dev.cozyhomestead.pet.cat.CollaredCat;
import dev.cozyhomestead.pet.dog.DogCareState;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.shop.Sale;
import dev.cozyhomestead.shop.SalesBook;
import dev.cozyhomestead.shop.ShopLedgerData;
import dev.cozyhomestead.village.Friendship;
import dev.cozyhomestead.village.VillageContests;
import dev.cozyhomestead.village.VillageEvent;
import dev.cozyhomestead.village.VillagerFriends;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelData;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Fabric Data Attachments for entity-level state that persists across saves and syncs cleanly to clients.
 */
public final class HomesteadAttachments {
	public static final AttachmentType<CatCareState> CAT_CARE = AttachmentRegistry.create(
			HomesteadConstants.id("cat_care"),
			builder -> builder
					.initializer(() -> CatCareState.DEFAULT)
					.persistent(CatCareState.CODEC)
					.syncWith(CatCareState.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	/** What a cat is doing right now, for client animation only; never saved. */
	public static final AttachmentType<CatAction> CAT_ACTION = AttachmentRegistry.create(
			HomesteadConstants.id("cat_action"),
			builder -> builder
					.initializer(() -> CatAction.NONE)
					.syncWith(CatAction.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	public static final AttachmentType<ShopLedgerData> SHOP_LEDGER = AttachmentRegistry.create(
			HomesteadConstants.id("shop_ledger"),
			builder -> builder
					.initializer(() -> ShopLedgerData.DEFAULT)
					.persistent(ShopLedgerData.CODEC)
					.copyOnDeath()
					.syncWith(ShopLedgerData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	/** Breeds this player has adopted, rescued, or tamed, in discovery order. */
	public static final AttachmentType<List<Identifier>> CAT_BREEDS = AttachmentRegistry.create(
			HomesteadConstants.id("cat_breeds"),
			builder -> builder
					.initializer(List::of)
					.persistent(Identifier.CODEC.listOf())
					.copyOnDeath()
					.syncWith(Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()), AttachmentSyncPredicate.targetOnly())
	);

	public static final AttachmentType<PlayerNeeds> PLAYER_NEEDS = AttachmentRegistry.create(
			HomesteadConstants.id("player_needs"),
			builder -> builder
					.initializer(() -> PlayerNeeds.DEFAULT)
					.persistent(PlayerNeeds.CODEC)
					.syncWith(PlayerNeeds.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	/** Recorded Starter Cottage spawn point for newly created worlds (attached to the Overworld). */
	public static final AttachmentType<LevelData.RespawnData> STARTER_COTTAGE_SPAWN = AttachmentRegistry.create(
			HomesteadConstants.id("starter_cottage_spawn"),
			builder -> builder.persistent(LevelData.RespawnData.CODEC)
	);

	/** Tracks whether a player has already received the first-join cottage welcome. */
	public static final AttachmentType<Boolean> WELCOMED = AttachmentRegistry.create(
			HomesteadConstants.id("welcomed"),
			builder -> builder
					.initializer(() -> false)
					.persistent(Codec.BOOL)
					.copyOnDeath()
	);

	/** Persistent Homestead Coin wallet balance that stays with the player across deaths. */
	public static final AttachmentType<Integer> WALLET = AttachmentRegistry.create(
			HomesteadConstants.id("wallet"),
			builder -> builder
					.initializer(() -> 0)
					.persistent(Codec.INT)
					.copyOnDeath()
					.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
	);

	/** Whether the player is inside the Cozy Home aura, for the HUD; recalculated on the server, never saved. */
	public static final AttachmentType<Boolean> COZY_HOME = AttachmentRegistry.create(
			HomesteadConstants.id("cozy_home"),
			builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly())
	);

	/** The Minecraft day a pet was tamed or adopted. */
	public static final AttachmentType<Integer> ADOPTED_DAY = AttachmentRegistry.create(
			HomesteadConstants.id("adopted_day"),
			builder -> builder
					.persistent(Codec.INT)
					.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all())
	);

	/** The Minecraft day a cat last brought its owner a gift. */
	public static final AttachmentType<Integer> LAST_GIFT_DAY = AttachmentRegistry.create(
			HomesteadConstants.id("last_gift_day"),
			builder -> builder.persistent(Codec.INT)
	);

	public static final AttachmentType<DogCareState> DOG_CARE = AttachmentRegistry.create(
			HomesteadConstants.id("dog_care"),
			builder -> builder
					.initializer(() -> DogCareState.DEFAULT)
					.persistent(DogCareState.CODEC)
					.syncWith(DogCareState.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	/** The dog's {@code moveDist} when the current stretch on a lead began; never saved. */
	public static final AttachmentType<Float> DOG_WALK_START = AttachmentRegistry.create(HomesteadConstants.id("dog_walk_start"));

	/** Game time at which a pet was last petted; never saved. */
	public static final AttachmentType<Long> LAST_PETTED = AttachmentRegistry.create(HomesteadConstants.id("last_petted"));

	/** The Cat Bed reserved for a cat. */
	public static final AttachmentType<GlobalPos> CAT_BED = AttachmentRegistry.create(
			HomesteadConstants.id("cat_bed"),
			builder -> builder.persistent(GlobalPos.CODEC)
	);

	/** Parents, grandparents, and kittens of a cat, recorded at each birth. */
	public static final AttachmentType<CatFamily> CAT_FAMILY = AttachmentRegistry.create(
			HomesteadConstants.id("cat_family"),
			builder -> builder.persistent(CatFamily.CODEC)
	);

	public static final AttachmentType<CatTraining> CAT_TRAINING = AttachmentRegistry.create(
			HomesteadConstants.id("cat_training"),
			builder -> builder.persistent(CatTraining.CODEC)
	);

	/** A trick the cat was just asked for and has not started yet; never saved. */
	public static final AttachmentType<CatTrick> REQUESTED_TRICK = AttachmentRegistry.create(
			HomesteadConstants.id("requested_trick")
	);

	/** The collar item a cat wears, handed back when it is taken off. */
	public static final AttachmentType<ItemStack> CAT_COLLAR = AttachmentRegistry.create(
			HomesteadConstants.id("cat_collar"),
			builder -> builder.persistent(ItemStack.CODEC)
	);

	/** Where the player's collared cats were last seen. */
	public static final AttachmentType<List<CollaredCat>> COLLARED_CATS = AttachmentRegistry.create(
			HomesteadConstants.id("collared_cats"),
			builder -> builder.persistent(CollaredCat.CODEC.listOf()).copyOnDeath()
	);

	/** Collared cats that died while their owner was offline, by owner (attached to the Overworld). */
	public static final AttachmentType<Map<UUID, List<UUID>>> CATS_LOST_WHILE_AWAY = AttachmentRegistry.create(
			HomesteadConstants.id("cats_lost_while_away"),
			builder -> builder.persistent(Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.CODEC.listOf()))
	);

	/** How many extra steps the featured demand has been rotated by command (attached to the Overworld). */
	public static final AttachmentType<Integer> DEMAND_OFFSET = AttachmentRegistry.create(
			HomesteadConstants.id("demand_offset"),
			builder -> builder.persistent(Codec.INT)
	);

	/** The latest sales at the player's stalls, newest first, for the Tip Register screen. */
	public static final AttachmentType<List<Sale>> SALES_HISTORY = AttachmentRegistry.create(
			HomesteadConstants.id("sales_history"),
			builder -> builder
					.initializer(List::of)
					.persistent(Sale.CODEC.listOf())
					.copyOnDeath()
					.syncWith(Sale.STREAM_CODEC.apply(ByteBufCodecs.list()), AttachmentSyncPredicate.targetOnly())
	);

	/** Sales waiting for offline stall owners (attached to the Overworld). */
	public static final AttachmentType<Map<UUID, SalesBook.Away>> SALES_WHILE_AWAY = AttachmentRegistry.create(
			HomesteadConstants.id("sales_while_away"),
			builder -> builder.persistent(Codec.unboundedMap(UUIDUtil.STRING_CODEC, SalesBook.Away.CODEC))
	);

	/** A villager's friendships, by player. */
	public static final AttachmentType<Map<UUID, Friendship>> FRIENDSHIPS = AttachmentRegistry.create(
			HomesteadConstants.id("friendships"),
			builder -> builder.persistent(VillagerFriends.CODEC)
	);

	/** The season as last announced to a player. */
	public static final AttachmentType<Season> SEASON = AttachmentRegistry.create(
			HomesteadConstants.id("season"),
			builder -> builder
					.persistent(Season.CODEC)
					.copyOnDeath()
					.syncWith(Season.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	/** Days by which the seasons were moved by command (attached to the Overworld). */
	public static final AttachmentType<Integer> SEASON_OFFSET = AttachmentRegistry.create(
			HomesteadConstants.id("season_offset"),
			builder -> builder.persistent(Codec.INT)
	);

	/** A village event moved by command (attached to the Overworld). */
	public static final AttachmentType<VillageEvent.Scheduled> SCHEDULED_EVENT = AttachmentRegistry.create(
			HomesteadConstants.id("scheduled_event"),
			builder -> builder.persistent(VillageEvent.Scheduled.CODEC)
	);

	/** The contest a player entered last. */
	public static final AttachmentType<VillageContests.Entry> CONTEST_ENTRY = AttachmentRegistry.create(
			HomesteadConstants.id("contest_entry"),
			builder -> builder.persistent(VillageContests.Entry.CODEC).copyOnDeath()
	);

	private HomesteadAttachments() {
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead data attachments");
	}
}
