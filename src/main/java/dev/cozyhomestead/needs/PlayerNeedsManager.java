package dev.cozyhomestead.needs;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadConfig;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.cooking.CozyMealItem;
import dev.cozyhomestead.home.CozyHome;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Slowly drains player needs and applies gentle debuffs while one is empty. Needs never deal damage.
 */
public final class PlayerNeedsManager {
	private static final int THIRST_INTERVAL = 360;
	private static final int BLADDER_INTERVAL = 480;
	private static final int HYGIENE_INTERVAL = 600;
	private static final int COZY_HOME_SLOWDOWN = 2;
	private static final int UPKEEP_INTERVAL = 40;
	private static final int DEBUFF_DURATION = 100;

	private PlayerNeedsManager() {
	}

	public static PlayerNeeds get(Player player) {
		return player.getAttachedOrCreate(HomesteadAttachments.PLAYER_NEEDS);
	}

	public static void set(Player player, PlayerNeeds needs) {
		if (!needs.equals(get(player))) {
			player.setAttached(HomesteadAttachments.PLAYER_NEEDS, needs);
		}
	}

	public static void adjust(Player player, int thirst, int bladder, int hygiene) {
		set(player, get(player).adjust(thirst, bladder, hygiene));
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isAlive() && !player.isSpectator() && !player.getAbilities().instabuild) {
				tickPlayer(player);
			}
		}
	}

	private static void tickPlayer(ServerPlayer player) {
		CozyHome.tick(player);
		int speed = HomesteadConfig.get().needsSpeedPercent();
		if (speed == 0) {
			return;
		}
		int age = player.tickCount;
		int slowdown = CozyHome.isCozy(player) ? COZY_HOME_SLOWDOWN : 1;
		int thirst = isDue(age, THIRST_INTERVAL * slowdown, speed) ? (player.isSprinting() ? -2 : -1) : 0;
		int bladder = isDue(age, BLADDER_INTERVAL * slowdown, speed) ? -1 : 0;
		int hygiene = isDue(age, HYGIENE_INTERVAL * slowdown, speed) ? -1 : 0;
		boolean upkeep = age % UPKEEP_INTERVAL == 0;
		if (upkeep && player.isInWater()) {
			hygiene += 5;
		} else if (upkeep && player.isInWaterOrRain()) {
			hygiene += 1;
		}
		if (thirst != 0 || bladder != 0 || hygiene != 0) {
			adjust(player, thirst, bladder, hygiene);
		}
		if (upkeep) {
			PlayerNeeds needs = get(player);
			if (needs.thirst() == 0) {
				debuff(player, MobEffects.MINING_FATIGUE);
			}
			if (needs.bladder() == 0) {
				debuff(player, MobEffects.SLOWNESS);
			}
			if (needs.hygiene() == 0) {
				debuff(player, MobEffects.UNLUCK);
			}
		}
	}

	private static boolean isDue(int age, int interval, int speedPercent) {
		return age % Math.max(1, interval * 100 / speedPercent) == 0;
	}

	private static void debuff(ServerPlayer player, Holder<MobEffect> effect) {
		player.addEffect(new MobEffectInstance(effect, DEBUFF_DURATION, 0, true, false, true));
	}

	/** Called as a player finishes eating or drinking {@code stack}, before it is consumed. */
	public static void onConsumed(ServerPlayer player, ItemStack stack) {
		if (stack.is(Items.POTION) || stack.is(Items.MILK_BUCKET)) {
			adjust(player, 35, -12, 0);
		} else if (stack.is(HomesteadItems.LAVENDER_HERBAL_TEA)) {
			adjust(player, 50, -12, 0);
		} else if (stack.is(Items.HONEY_BOTTLE)) {
			adjust(player, 15, -5, 0);
		} else if (stack.is(HomesteadItems.TOMATO_BASIL_SOUP)
				|| stack.is(Items.MUSHROOM_STEW)
				|| stack.is(Items.BEETROOT_SOUP)
				|| stack.is(Items.RABBIT_STEW)
				|| stack.is(Items.SUSPICIOUS_STEW)) {
			adjust(player, 20, -8, 0);
		} else if (stack.is(Items.MELON_SLICE) || stack.is(HomesteadItems.STRAWBERRY) || stack.is(HomesteadItems.TOMATO)) {
			adjust(player, 6, -2, 0);
		} else if (stack.getItem() instanceof CozyMealItem) {
			adjust(player, 0, -5, 0);
		}
	}
}
