package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.network.DailySalesSummaryPayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.village.VillageEvent;
import dev.cozyhomestead.village.VillagerFriends;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Coordinates villager customer browsing/purchasing during daytime hours
 * and dispatches the Daily Sales Summary toast/chat report at dusk.
 */
public final class ShopEconomy {
	public static final int COINS_PER_EMERALD = 8;
	private static final int STALL_SCAN_RADIUS = 18;
	private static final int REGISTER_LINK_RADIUS = 8;
	private static final long SHOP_OPEN_TIME = 1000L;
	private static final long SHOP_CLOSE_TIME = 12000L;
	private static final long DUSK_REPORT_END = 12800L;
	private static final int MAX_ROUTES_TRIED = 3;
	private static final int UNREACHABLE_COOLDOWN = 200;

	private static final Map<Villager, ShoppingSession> SESSIONS = new WeakHashMap<>();

	private ShopEconomy() {
	}

	public static void tickVillagerCustomer(Villager villager, ServerLevel level) {
		if (villager.isBaby() || villager.isSleeping() || !villager.isAlive()) {
			return;
		}
		long timeOfDay = Math.floorMod(level.getDefaultClockTime(), 24000L);
		if (timeOfDay < SHOP_OPEN_TIME || timeOfDay >= SHOP_CLOSE_TIME) {
			SESSIONS.remove(villager);
			return;
		}

		ShoppingSession session = SESSIONS.computeIfAbsent(villager, v -> new ShoppingSession());
		if (session.cooldownTicks > 0) {
			session.cooldownTicks--;
			return;
		}

		if (session.targetStall == null) {
			// Scan periodically rather than every tick
			if ((villager.tickCount + villager.getId()) % 40 != 0) {
				return;
			}
			List<BlockPos> stalls = findOpenStockedStalls(level, villager.blockPosition(), STALL_SCAN_RADIUS);
			BlockPos found = stalls.stream().limit(MAX_ROUTES_TRIED).filter(pos -> canWalkTo(villager, pos)).findFirst().orElse(null);
			if (found == null) {
				session.cooldownTicks = stalls.isEmpty() ? 0 : UNREACHABLE_COOLDOWN;
			} else {
				session.targetStall = found;
				session.browseTicks = 0;
				villager.getNavigation().moveTo(found.getX() + 0.5, found.getY(), found.getZ() + 0.5, 0.55);
			}
			return;
		}

		if (!(level.getBlockEntity(session.targetStall) instanceof MarketStallBlockEntity stall)
				|| !stall.isOpen()
				|| !stall.hasStock()) {
			session.reset(120);
			return;
		}

		double distSq = villager.blockPosition().distSqr(session.targetStall);
		if (distSq > 6.25) {
			if (villager.getNavigation().isDone()) {
				villager.getNavigation().moveTo(
						session.targetStall.getX() + 0.5,
						session.targetStall.getY(),
						session.targetStall.getZ() + 0.5,
						0.55
				);
			}
			session.browseTicks++;
			if (session.browseTicks > 260) {
				session.reset(180);
			}
			return;
		}

		// Arrived at stall: look at goods and browse briefly
		villager.getNavigation().stop();
		villager.getLookControl().setLookAt(
				session.targetStall.getX() + 0.5,
				session.targetStall.getY() + 0.9,
				session.targetStall.getZ() + 0.5
		);
		session.browseTicks++;
		if (session.browseTicks < 45) {
			return;
		}

		boolean marketDay = VillageEvent.today(level.getServer()) == VillageEvent.MARKET_DAY;
		StallTier tier = SalesBook.tier(level.getServer(), stall.getOwnerUuid());
		attemptPurchase(villager, level, session.targetStall, stall, tier, marketDay);
		int delay = tier.returnDelay(320 + villager.getRandom().nextInt(240));
		session.reset(marketDay ? delay / 2 : delay);
	}

	/**
	 * Customers go for their favorite first, then warm food in the rain, then the featured category, then the first
	 * thing they like.
	 */
	private static int appeal(Villager villager, ServerLevel level, ItemStack stack, DemandCategory featured) {
		return (stack.is(VillagerFriends.favorite(villager)) ? 4 : 0)
				+ (MarketDemand.isRainyDayFavorite(level, stack) ? 2 : 0)
				+ (featured.matches(stack) ? 1 : 0);
	}

	private static void attemptPurchase(
			Villager villager,
			ServerLevel level,
			BlockPos stallPos,
			MarketStallBlockEntity stall,
			StallTier tier,
			boolean marketDay
	) {
		DemandCategory featured = MarketDemand.featured(level.getServer());
		int chosenSlot = -1;
		int bestAppeal = -1;
		for (int i = 0; i < MarketStallBlockEntity.SLOT_COUNT; i++) {
			ItemStack candidate = stall.getSlot(i);
			if (candidate.isEmpty()) {
				continue;
			}
			int price = stall.getPrice(i);
			if (ShopPreference.isDesiredByVillager(villager, candidate)
					&& ShopPreference.isPriceAcceptable(villager, candidate, price)
					&& appeal(villager, level, candidate, featured) > bestAppeal) {
				chosenSlot = i;
				bestAppeal = appeal(villager, level, candidate, featured);
			}
		}

		if (chosenSlot < 0) {
			return;
		}

		int askingPrice = stall.getPrice(chosenSlot);
		ItemStack bought = stall.purchaseOneFromSlot(chosenSlot);
		if (bought.isEmpty()) {
			return;
		}

		UUID ownerId = stall.getOwnerUuid();
		int featuredBonus = MarketDemand.withBonus(askingPrice, bought, featured) - askingPrice;
		int tip = ShopPreference.computeTip(villager, bought)
				+ featuredBonus
				+ MarketDemand.weatherTip(level, bought)
				+ MarketDemand.seasonalTip(level, bought)
				+ (marketDay ? 1 : 0)
				+ (ownerId == null ? 0 : VillagerFriends.get(villager, ownerId).level().tip())
				+ tier.rollExtraTip(villager.getRandom());
		int totalPaid = askingPrice + tip;

		RegisterBlockEntity register = findNearbyRegister(level, stallPos, REGISTER_LINK_RADIUS);
		if (register != null) {
			register.deposit(askingPrice, tip);
		} else {
			stall.addFallbackCoins(totalPaid);
		}

		// Floating emerald / coin celebration particles & sound
		level.sendParticles(
				ParticleTypes.HAPPY_VILLAGER,
				stallPos.getX() + 0.5,
				stallPos.getY() + 1.25,
				stallPos.getZ() + 0.5,
				6,
				0.3,
				0.25,
				0.3,
				0.02
		);
		level.sendParticles(
				ParticleTypes.WAX_ON,
				villager.getX(),
				villager.getY() + 1.6,
				villager.getZ(),
				5,
				0.25,
				0.2,
				0.25,
				0.02
		);
		level.playSound(null, stallPos, SoundEvents.VILLAGER_TRADE, SoundSource.NEUTRAL, 0.85f, 1.05f);

		if (ownerId != null) {
			VillagerFriends.onPurchase(villager, ownerId, bought);
			SalesBook.record(level.getServer(), ownerId, new Sale(
					PetBonds.today(level), bought.getHoverName().getString(), villager.getName().getString(), askingPrice, tip));
		}
	}

	/**
	 * Dispatches the dusk Daily Sales Summary toast/chat payload once per overworld day.
	 */
	public static void tickLevelDuskSummary(ServerLevel level) {
		if (!level.dimension().equals(Level.OVERWORLD)) {
			return;
		}
		long clock = level.getDefaultClockTime();
		long timeOfDay = Math.floorMod(clock, 24000L);
		if (timeOfDay < SHOP_CLOSE_TIME || timeOfDay > DUSK_REPORT_END) {
			return;
		}
		long dayNumber = Math.floorDiv(clock, 24000L);

		for (ServerPlayer player : level.players()) {
			ShopLedgerData ledger = player.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
			if (ledger.lastSummaryDay() < dayNumber && ledger.itemsSoldToday() > 0) {
				ServerPlayNetworking.send(player, new DailySalesSummaryPayload(
						dayNumber + 1,
						ledger.itemsSoldToday(),
						ledger.coinsEarnedToday(),
						ledger.lastBestSeller()
				));
				player.setAttached(HomesteadAttachments.SHOP_LEDGER, ledger.completeDaySummary(dayNumber));
				HomesteadAdvancements.grant(player, HomesteadAdvancements.SHOP_DUSK_SUMMARY);
			}
		}
	}

	/** Otherwise a stall behind walls or a closed cottage door leaves its customers standing outside. */
	private static boolean canWalkTo(Villager villager, BlockPos stall) {
		Path path = villager.getNavigation().createPath(stall, 2);
		return path != null && path.canReach();
	}

	/** Open stalls with goods, closest first. */
	private static List<BlockPos> findOpenStockedStalls(ServerLevel level, BlockPos origin, int radius) {
		List<BlockPos> stalls = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
			if (level.getBlockEntity(pos) instanceof MarketStallBlockEntity stall && stall.isOpen() && stall.hasStock()) {
				stalls.add(pos.immutable());
			}
		}
		stalls.sort(Comparator.comparingDouble(origin::distSqr));
		return stalls;
	}

	private static @Nullable RegisterBlockEntity findNearbyRegister(ServerLevel level, BlockPos origin, int radius) {
		RegisterBlockEntity closest = null;
		double bestDistSq = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -2, -radius), origin.offset(radius, 2, radius))) {
			if (level.getBlockEntity(pos) instanceof RegisterBlockEntity register) {
				double distSq = origin.distSqr(pos);
				if (distSq < bestDistSq) {
					bestDistSq = distSq;
					closest = register;
				}
			}
		}
		return closest;
	}

	private static final class ShoppingSession {
		private @Nullable BlockPos targetStall;
		private int browseTicks;
		private int cooldownTicks;

		private void reset(int cooldown) {
			this.targetStall = null;
			this.browseTicks = 0;
			this.cooldownTicks = cooldown;
		}
	}
}
