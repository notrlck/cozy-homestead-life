package dev.cozyhomestead;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.cozyhomestead.needs.PlayerNeeds;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import dev.cozyhomestead.network.DailySalesSummaryPayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatAilment;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatHealth;
import dev.cozyhomestead.pet.cat.CatStrays;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.DemandCategory;
import dev.cozyhomestead.shop.MarketDemand;
import dev.cozyhomestead.shop.ShopLedgerData;
import dev.cozyhomestead.shop.ShopLedgerItem;
import dev.cozyhomestead.village.VillageEvent;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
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
				.then(Commands.literal("wallet")
						.then(Commands.literal("withdraw")
								.then(Commands.argument("amount", IntegerArgumentType.integer(1, 6400))
										.executes(ctx -> withdrawCoins(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "amount"))))))
				.then(Commands.literal("debug")
						.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.literal("starter_kit")
								.executes(ctx -> giveStarterKit(ctx.getSource())))
						.then(Commands.literal("hungry_cats")
								.executes(ctx -> makeNearbyCatsNeedCare(ctx.getSource())))
						.then(Commands.literal("spawn_stray")
								.executes(ctx -> spawnStray(ctx.getSource())))
						.then(makeCatSickCommand())
						.then(Commands.literal("set_needs")
								.then(Commands.argument("thirst", IntegerArgumentType.integer(0, PlayerNeeds.MAX))
										// A single value sets all three needs
										.executes(ctx -> {
											int value = IntegerArgumentType.getInteger(ctx, "thirst");
											return setNeeds(ctx.getSource(), new PlayerNeeds(value, value, value));
										})
										.then(Commands.argument("bathroom", IntegerArgumentType.integer(0, PlayerNeeds.MAX))
												.then(Commands.argument("hygiene", IntegerArgumentType.integer(0, PlayerNeeds.MAX))
														.executes(ctx -> setNeeds(ctx.getSource(), new PlayerNeeds(
																IntegerArgumentType.getInteger(ctx, "thirst"),
																IntegerArgumentType.getInteger(ctx, "bathroom"),
																IntegerArgumentType.getInteger(ctx, "hygiene")
														)))))))
						.then(Commands.literal("trigger_dusk_summary")
								.executes(ctx -> triggerTestSummary(ctx.getSource())))
						.then(Commands.literal("economy_status")
								.executes(ctx -> economyStatus(ctx.getSource())))
						.then(Commands.literal("rotate_demand")
								.executes(ctx -> rotateDemand(ctx.getSource())))
						.then(Commands.literal("reload_config")
								.executes(ctx -> reloadConfig(ctx.getSource())))
						.then(setSeasonCommand())
						.then(startEventCommand())
						.then(Commands.literal("grant_advancements")
								.executes(ctx -> grantAllAdvancements(ctx.getSource())))
						.then(Commands.literal("revoke_advancements")
								.executes(ctx -> revokeAllAdvancements(ctx.getSource())))));
	}

	private static int withdrawCoins(CommandSourceStack source, int amount) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		int withdrawn = CoinPurse.withdrawToInventory(player, amount);
		if (withdrawn <= 0) {
			source.sendFailure(Component.literal("Your Wallet has no Homestead Coins to withdraw."));
			return 0;
		}
		source.sendSuccess(() -> Component.translatable(
				"message.cozyhomestead.wallet.withdrawn", withdrawn, CoinPurse.wallet(player)), false);
		return withdrawn;
	}

	private static LiteralArgumentBuilder<CommandSourceStack> makeCatSickCommand() {
		LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("make_cat_sick")
				.executes(ctx -> makeCatSick(ctx.getSource(), CatAilment.COLD));
		for (CatAilment ailment : CatAilment.values()) {
			if (ailment != CatAilment.NONE) {
				command.then(Commands.literal(ailment.getSerializedName())
						.executes(ctx -> makeCatSick(ctx.getSource(), ailment)));
			}
		}
		return command;
	}

	private static int spawnStray(CommandSourceStack source) {
		BlockPos pos = BlockPos.containing(source.getPosition());
		Cat cat = CatStrays.spawnStray(source.getLevel(), pos);
		if (cat == null) {
			source.sendFailure(Component.literal("Could not spawn a stray cat here."));
			return 0;
		}
		source.sendSuccess(() -> Component.literal("Spawned a stray ").append(Component.translatable(CatBreeds.translationKey(cat)))
				.append(". Feed it cat food or fish to rescue it."), false);
		return 1;
	}

	private static int makeCatSick(CommandSourceStack source, CatAilment ailment) {
		Cat nearest = source.getLevel().getEntitiesOfClass(Cat.class, AABB.ofSize(source.getPosition(), 32.0, 32.0, 32.0)).stream()
				.min(Comparator.comparingDouble(cat -> cat.distanceToSqr(source.getPosition())))
				.orElse(null);
		if (nearest == null) {
			source.sendFailure(Component.literal("No cat within 16 blocks."));
			return 0;
		}
		CatHealth.makeSick(nearest, ailment);
		source.sendSuccess(() -> Component.literal("Gave the nearest cat: ").append(Component.translatable(ailment.translationKey())), false);
		return 1;
	}

	private static int setNeeds(CommandSourceStack source, PlayerNeeds needs) {
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return 0;
		}
		PlayerNeedsManager.set(player, needs);
		source.sendSuccess(() -> Component.literal("Set needs: thirst " + needs.thirst() + ", bathroom " + needs.bladder()
				+ ", hygiene " + needs.hygiene() + "."), false);
		return 1;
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
				new ItemStack(HomesteadItems.FEATHER_WAND, 1),
				new ItemStack(HomesteadBlocks.YARN_BALL, 1),
				new ItemStack(HomesteadBlocks.CATNIP_MOUSE, 1),
				new ItemStack(HomesteadItems.CAT_HARNESS, 1),
				new ItemStack(HomesteadItems.PET_JOURNAL, 1),
				new ItemStack(HomesteadBlocks.HAMSTER_CAGE, 1),
				new ItemStack(HomesteadBlocks.HAMSTER_WHEEL, 1),
				new ItemStack(HomesteadItems.CARRY_POUCH, 1),
				new ItemStack(HomesteadItems.HAMSTER_SEED_MIX, 16),
				new ItemStack(HomesteadItems.HAMSTER_SPAWN_EGG, 2),
				new ItemStack(HomesteadBlocks.COOKING_SKILLET, 1),
				new ItemStack(HomesteadBlocks.COZY_STOVE, 1),
				new ItemStack(HomesteadItems.TOMATO, 8),
				new ItemStack(HomesteadItems.CULINARY_HERBS, 8),
				new ItemStack(Items.BOWL, 8),
				new ItemStack(HomesteadBlocks.MARKET_STALL, 1),
				new ItemStack(HomesteadBlocks.TIP_REGISTER, 1),
				new ItemStack(HomesteadBlocks.SHOP_SIGN, 1),
				new ItemStack(HomesteadItems.SHOP_LEDGER, 1),
				new ItemStack(HomesteadItems.HOMESTEAD_COIN, 64),
				new ItemStack(HomesteadBlocks.STORE_COUNTER, 1),
				new ItemStack(HomesteadBlocks.ADOPTION_COUNTER, 1),
				new ItemStack(HomesteadBlocks.VET_COUNTER, 1),
				new ItemStack(HomesteadBlocks.CAT_WATER_FOUNTAIN, 1),
				new ItemStack(HomesteadBlocks.TOILET, 1),
				new ItemStack(HomesteadBlocks.BATHTUB, 1),
				new ItemStack(HomesteadBlocks.KITCHEN_SINK, 1),
				new ItemStack(HomesteadItems.PET_FIRST_AID_KIT, 2)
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
			CatCareHelper.setState(cat, new CatCareState(
					40, 45, 45, state.affection(), 0, 0, 40, 30, state.ailment(), state.stray()));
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

	private static int economyStatus(CommandSourceStack source) {
		MinecraftServer server = source.getServer();
		source.sendSuccess(() -> Component.literal("Day " + PetBonds.today(server.overworld()) + " demand: ")
				.append(Component.translatable(MarketDemand.featured(server).translationKey()))
				.append(" (+25%), tomorrow: ")
				.append(Component.translatable(MarketDemand.featured(server, 1).translationKey()))
				.append(source.getLevel().isRaining() ? ". Raining: soups, stews, and tea earn extra tips." : ". No rain bonus."), false);
		ServerPlayer player = source.getPlayer();
		if (player != null) {
			ShopLedgerData ledger = player.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
			source.sendSuccess(() -> ShopLedgerItem.reputationLine(ledger)
					.append(" | Sold: " + ledger.totalItemsSold() + " | Earned: " + ledger.totalCoinsEarned()
							+ " | Wallet: " + CoinPurse.wallet(player)), false);
		}
		return 1;
	}

	private static int rotateDemand(CommandSourceStack source) {
		DemandCategory featured = MarketDemand.rotate(source.getServer());
		source.sendSuccess(() -> Component.literal("Featured demand is now: ")
				.append(Component.translatable(featured.translationKey())), true);
		return 1;
	}

	private static int reloadConfig(CommandSourceStack source) {
		HomesteadConfig config = HomesteadConfig.load();
		source.sendSuccess(() -> Component.literal("Settings: needs " + config.needsSpeedPercent() + "%, cat illness "
				+ config.catIllnessPercent() + "%, cozy home " + config.cozyHomeAura() + ", season days " + config.seasonDays()
				+ ", village events " + config.villageEvents() + "."), true);
		return 1;
	}

	private static LiteralArgumentBuilder<CommandSourceStack> setSeasonCommand() {
		LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("set_season");
		for (Season season : Season.values()) {
			command.then(Commands.literal(season.getSerializedName()).executes(ctx -> {
				Seasons.set(ctx.getSource().getServer(), season);
				ctx.getSource().sendSuccess(() -> Component.literal("Season: ").append(Component.translatable(season.translationKey())), true);
				return 1;
			}));
		}
		return command;
	}

	private static LiteralArgumentBuilder<CommandSourceStack> startEventCommand() {
		LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("start_event");
		for (VillageEvent event : VillageEvent.values()) {
			command.then(Commands.literal(event.getSerializedName()).executes(ctx -> {
				ServerLevel overworld = ctx.getSource().getServer().overworld();
				overworld.setAttached(HomesteadAttachments.SCHEDULED_EVENT, new VillageEvent.Scheduled(PetBonds.today(overworld), event));
				ctx.getSource().sendSuccess(() -> Component.literal("Today's event: ").append(Component.translatable(event.translationKey())), true);
				return 1;
			}));
		}
		return command;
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
