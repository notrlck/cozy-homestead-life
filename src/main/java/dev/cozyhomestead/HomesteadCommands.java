package dev.cozyhomestead;

import com.mojang.brigadier.CommandDispatcher;
import dev.cozyhomestead.network.DailySalesSummaryPayload;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Operator-gated debug & smoke-test commands under {@code /cozyhomestead debug ...}.
 * Requires GameMaster (permission level 2+) so they are safe to leave in release builds.
 */
public final class HomesteadCommands {
	private HomesteadCommands() {
	}

	public static void initialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("cozyhomestead")
				.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.literal("debug")
						.then(Commands.literal("starter_kit")
								.executes(ctx -> giveStarterKit(ctx.getSource())))
						.then(Commands.literal("hungry_cats")
								.executes(ctx -> makeNearbyCatsNeedCare(ctx.getSource())))
						.then(Commands.literal("trigger_dusk_summary")
								.executes(ctx -> triggerTestSummary(ctx.getSource())))
						.then(Commands.literal("grant_advancements")
								.executes(ctx -> grantAllAdvancements(ctx.getSource())))
						.then(Commands.literal("revoke_advancements")
								.executes(ctx -> revokeAllAdvancements(ctx.getSource())))));
	}

	private static int giveStarterKit(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		List<ItemStack> kit = List.of(
				new ItemStack(HomesteadItems.HOMESTEAD_GUIDE, 1),
				new ItemStack(HomesteadBlocks.CAT_BOWL, 1),
				new ItemStack(HomesteadItems.DRY_KIBBLE, 16),
				new ItemStack(HomesteadBlocks.LITTER_BOX, 1),
				new ItemStack(HomesteadItems.LITTER_SCOOP, 1),
				new ItemStack(HomesteadBlocks.CAT_SCRATCHING_POST, 1),
				new ItemStack(HomesteadItems.CAT_BRUSH, 1),
				new ItemStack(HomesteadItems.CAT_HARNESS, 1),
				new ItemStack(HomesteadItems.PET_JOURNAL, 1),
				new ItemStack(HomesteadBlocks.HAMSTER_CAGE, 1),
				new ItemStack(HomesteadBlocks.HAMSTER_WHEEL, 1),
				new ItemStack(HomesteadItems.CARRY_POUCH, 1),
				new ItemStack(HomesteadItems.HAMSTER_SEED_MIX, 16),
				new ItemStack(HomesteadItems.HAMSTER_SPAWN_EGG, 2),
				new ItemStack(HomesteadBlocks.COOKING_SKILLET, 1),
				new ItemStack(Items.CAMPFIRE, 1),
				new ItemStack(HomesteadItems.TOMATO, 8),
				new ItemStack(HomesteadItems.CULINARY_HERBS, 8),
				new ItemStack(Items.BOWL, 8),
				new ItemStack(HomesteadBlocks.MARKET_STALL, 1),
				new ItemStack(HomesteadBlocks.TIP_REGISTER, 1),
				new ItemStack(HomesteadBlocks.SHOP_SIGN, 1),
				new ItemStack(HomesteadItems.SHOP_LEDGER, 1)
		);
		for (ItemStack stack : kit) {
			if (!player.getInventory().add(stack)) {
				player.drop(stack, false);
			}
		}
		source.sendSuccess(() -> Component.literal("Granted Cozy Homestead starter smoke-test kit."), false);
		return 1;
	}

	private static int makeNearbyCatsNeedCare(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		List<Cat> cats = player.level().getEntitiesOfClass(Cat.class, player.getBoundingBox().inflate(16.0));
		for (Cat cat : cats) {
			CatCareState state = CatCareHelper.getState(cat);
			CatCareHelper.setState(cat, new CatCareState(40, 45, 45, state.affection(), 0, 0));
		}
		int count = cats.size();
		source.sendSuccess(() -> Component.literal("Set " + count + " nearby cat(s) to hungry/needing care for AI testing."), false);
		return count;
	}

	private static int triggerTestSummary(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		long day = Math.floorDiv(player.level().getDefaultClockTime(), 24000L) + 1;
		ServerPlayNetworking.send(player, new DailySalesSummaryPayload(day, 6, 42, "Tomato Basil Soup"));
		HomesteadAdvancements.grant(player, HomesteadAdvancements.SHOP_DUSK_SUMMARY);
		source.sendSuccess(() -> Component.literal("Sent test Daily Sales Summary toast/chat report."), false);
		return 1;
	}

	private static int grantAllAdvancements(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		int awarded = HomesteadAdvancements.grantAll(player);
		source.sendSuccess(() -> Component.literal(
				"Granted " + awarded + " Cozy Homestead advancement(s) (" + HomesteadAdvancements.ALL.size() + " total)."
		), false);
		return awarded;
	}

	private static int revokeAllAdvancements(CommandSourceStack source) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		int revoked = HomesteadAdvancements.revokeAll(player);
		source.sendSuccess(() -> Component.literal("Revoked " + revoked + " Cozy Homestead advancement(s)."), false);
		return revoked;
	}
}
