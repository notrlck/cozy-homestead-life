package dev.cozyhomestead;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * Central advancement identifiers and safe server-side grant helpers for Cozy Homestead Life.
 */
public final class HomesteadAdvancements {
	public static final Identifier ROOT = HomesteadConstants.id("root");

	// Cat care branch
	public static final Identifier CAT_FIRST_SETUP = HomesteadConstants.id("cat_care/first_setup");
	public static final Identifier CAT_GROOM_AND_WALK = HomesteadConstants.id("cat_care/groom_and_walk");
	public static final Identifier CAT_COZY_BOND = HomesteadConstants.id("cat_care/cozy_bond");
	public static final Identifier DOG_FIRST_FETCH = HomesteadConstants.id("cat_care/first_fetch");
	public static final Identifier CAT_FIRST_ADOPTION = HomesteadConstants.id("cat_care/first_adoption");
	public static final Identifier CAT_FIRST_RESCUE = HomesteadConstants.id("cat_care/first_rescue");
	public static final Identifier CAT_FIRST_CURE = HomesteadConstants.id("cat_care/first_cure");

	// Hamsters branch
	public static final Identifier HAMSTER_FIRST_TAME = HomesteadConstants.id("hamsters/first_tame");
	public static final Identifier HAMSTER_CARRY_POUCH = HomesteadConstants.id("hamsters/carry_pouch");
	public static final Identifier HAMSTER_CAGE_AND_WHEEL = HomesteadConstants.id("hamsters/cage_and_wheel");

	// Kitchen branch
	public static final Identifier KITCHEN_FIRST_COOK = HomesteadConstants.id("homestead_kitchen/first_cook");
	public static final Identifier KITCHEN_COZY_DISH = HomesteadConstants.id("homestead_kitchen/cozy_dish");
	public static final Identifier KITCHEN_ARTISANAL_DISH = HomesteadConstants.id("homestead_kitchen/artisanal_dish");

	// Shopkeeping branch
	public static final Identifier SHOP_OPEN_SHOP = HomesteadConstants.id("shopkeeping/open_shop");
	public static final Identifier SHOP_FIRST_SALE = HomesteadConstants.id("shopkeeping/first_sale");
	public static final Identifier SHOP_DUSK_SUMMARY = HomesteadConstants.id("shopkeeping/dusk_summary");

	// Home branch
	public static final Identifier HOME_FIRST_FURNITURE = HomesteadConstants.id("home/first_furniture");

	// Village branch
	public static final Identifier VILLAGE_FIRST_FRIEND = HomesteadConstants.id("village/first_friend");
	public static final Identifier VILLAGE_CONTEST_WINNER = HomesteadConstants.id("village/contest_winner");

	public static final List<Identifier> ALL = List.of(
			ROOT,
			CAT_FIRST_SETUP,
			CAT_GROOM_AND_WALK,
			CAT_COZY_BOND,
			CAT_FIRST_ADOPTION,
			DOG_FIRST_FETCH,
			CAT_FIRST_RESCUE,
			CAT_FIRST_CURE,
			HAMSTER_FIRST_TAME,
			HAMSTER_CARRY_POUCH,
			HAMSTER_CAGE_AND_WHEEL,
			KITCHEN_FIRST_COOK,
			KITCHEN_COZY_DISH,
			KITCHEN_ARTISANAL_DISH,
			SHOP_OPEN_SHOP,
			SHOP_FIRST_SALE,
			SHOP_DUSK_SUMMARY,
			HOME_FIRST_FURNITURE,
			VILLAGE_FIRST_FRIEND,
			VILLAGE_CONTEST_WINNER
	);

	private HomesteadAdvancements() {
	}

	/**
	 * Awards an advancement (and ensures {@link #ROOT} is unlocked) to a server player.
	 */
	public static boolean grant(ServerPlayer player, Identifier advancementId) {
		if (player == null || player.level().getServer() == null) {
			return false;
		}
		if (!ROOT.equals(advancementId)) {
			grantSingle(player, ROOT);
		}
		return grantSingle(player, advancementId);
	}

	public static int grantAll(ServerPlayer player) {
		int awarded = 0;
		for (Identifier id : ALL) {
			if (grantSingle(player, id)) {
				awarded++;
			}
		}
		return awarded;
	}

	public static int revokeAll(ServerPlayer player) {
		if (player == null || player.level().getServer() == null) {
			return 0;
		}
		int revoked = 0;
		for (Identifier id : ALL) {
			AdvancementHolder holder = player.level().getServer().getAdvancements().get(id);
			if (holder == null) {
				continue;
			}
			AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
			boolean changed = false;
			for (String criterion : progress.getCompletedCriteria()) {
				player.getAdvancements().revoke(holder, criterion);
				changed = true;
			}
			if (changed) {
				revoked++;
			}
		}
		return revoked;
	}

	private static boolean grantSingle(ServerPlayer player, Identifier advancementId) {
		AdvancementHolder holder = player.level().getServer().getAdvancements().get(advancementId);
		if (holder == null) {
			return false;
		}
		AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
		if (progress.isDone()) {
			return false;
		}
		boolean awarded = false;
		for (String criterion : progress.getRemainingCriteria()) {
			if (player.getAdvancements().award(holder, criterion)) {
				awarded = true;
			}
		}
		return awarded;
	}
}
