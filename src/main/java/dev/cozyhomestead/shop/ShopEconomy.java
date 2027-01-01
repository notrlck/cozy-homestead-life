package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.network.DailySalesSummaryPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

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
			BlockPos found = findOpenStockedStall(level, villager.blockPosition(), STALL_SCAN_RADIUS);
			if (found != null) {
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

		attemptPurchase(villager, level, session.targetStall, stall);
		session.reset(320 + villager.getRandom().nextInt(240));
	}

	private static void attemptPurchase(Villager villager, ServerLevel level, BlockPos stallPos, MarketStallBlockEntity stall) {
		int chosenSlot = -1;
		for (int i = 0; i < MarketStallBlockEntity.SLOT_COUNT; i++) {
			ItemStack candidate = stall.getSlot(i);
			if (candidate.isEmpty()) {
				continue;
			}
			int price = stall.getPrice(i);
			if (ShopPreference.isDesiredByVillager(villager, candidate)
					&& ShopPreference.isPriceAcceptable(villager, candidate, price)) {
				chosenSlot = i;
				break;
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

		int tip = ShopPreference.computeTip(villager, bought);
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

		// Record in owner's ShopLedgerData if online
		UUID ownerId = stall.getOwnerUuid();
		if (ownerId != null && level.getServer() != null) {
			ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
			if (owner != null) {
				ShopLedgerData current = owner.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
				owner.setAttached(
						HomesteadAttachments.SHOP_LEDGER,
						current.recordSale(1, totalPaid, bought.getHoverName().getString())
				);
				HomesteadAdvancements.grant(owner, HomesteadAdvancements.SHOP_FIRST_SALE);
			}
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

	private static @Nullable BlockPos findOpenStockedStall(ServerLevel level, BlockPos origin, int radius) {
		BlockPos closest = null;
		double bestDistSq = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
			if (level.getBlockEntity(pos) instanceof MarketStallBlockEntity stall && stall.isOpen() && stall.hasStock()) {
				double distSq = origin.distSqr(pos);
				if (distSq < bestDistSq) {
					bestDistSq = distSq;
					closest = pos.immutable();
				}
			}
		}
		return closest;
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
