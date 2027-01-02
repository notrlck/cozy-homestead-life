package dev.cozyhomestead.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.cat.CatTraining;
import dev.cozyhomestead.shop.CoinPurse;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.feline.Cat;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;

/**
 * The fishing contest and the cat show. Players enter at a Notice Board and compete with three villagers whose results
 * depend only on the day.
 */
public final class VillageContests {
	public static final int CONTEST_END = 12000;
	private static final int RIVALS = 3;
	private static final int[] PRIZES = {30, 18, 10, 4};
	private static final double CAT_RADIUS = 16.0;
	private static final int TICK_INTERVAL = 20;
	private static final int POINTS_PER_TRICK = 4;

	private VillageContests() {
	}

	/** A player's entry in the contest of one day. {@code fishBefore} is the player's catch count on entering. */
	public record Entry(int day, VillageEvent event, int fishBefore, boolean finished) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.INT.fieldOf("day").forGetter(Entry::day),
				VillageEvent.CODEC.fieldOf("event").forGetter(Entry::event),
				Codec.INT.optionalFieldOf("fish_before", 0).forGetter(Entry::fishBefore),
				Codec.BOOL.optionalFieldOf("finished", false).forGetter(Entry::finished)
		).apply(instance, Entry::new));
	}

	/** What the Notice Board offers the player today. */
	public enum Status {
		NO_CONTEST, CAN_JOIN, JOINED, FINISHED;

		public static Status byOrdinal(int ordinal) {
			return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : NO_CONTEST;
		}
	}

	public static Status status(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		VillageEvent event = VillageEvent.today(server);
		if (event != VillageEvent.FISHING_CONTEST && event != VillageEvent.CAT_SHOW) {
			return Status.NO_CONTEST;
		}
		Entry entry = entryFor(player, event);
		if (entry != null) {
			return entry.finished() ? Status.FINISHED : Status.JOINED;
		}
		return timeOfDay(server) < CONTEST_END ? Status.CAN_JOIN : Status.FINISHED;
	}

	private static @Nullable Entry entryFor(ServerPlayer player, VillageEvent event) {
		Entry entry = player.getAttached(HomesteadAttachments.CONTEST_ENTRY);
		return entry != null && entry.event() == event && entry.day() == PetBonds.today(player.level()) ? entry : null;
	}

	private static long timeOfDay(MinecraftServer server) {
		return Math.floorMod(server.overworld().getDefaultClockTime(), 24000L);
	}

	public static int fishCaught(ServerPlayer player) {
		Entry entry = player.getAttached(HomesteadAttachments.CONTEST_ENTRY);
		return entry == null || entry.event() != VillageEvent.FISHING_CONTEST ? 0 : totalFish(player) - entry.fishBefore();
	}

	private static int totalFish(ServerPlayer player) {
		return player.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));
	}

	public static void join(ServerPlayer player) {
		if (status(player) != Status.CAN_JOIN) {
			return;
		}
		VillageEvent event = VillageEvent.today(player.level().getServer());
		int today = PetBonds.today(player.level());
		if (event == VillageEvent.FISHING_CONTEST) {
			player.setAttached(HomesteadAttachments.CONTEST_ENTRY, new Entry(today, event, totalFish(player), false));
			player.sendSystemMessage(Component.translatable("message.cozyhomestead.contest.fishing_joined"));
			return;
		}
		Cat cat = player.level().getEntitiesOfClass(
				Cat.class, player.getBoundingBox().inflate(CAT_RADIUS), candidate -> candidate.isOwnedBy(player)).stream()
				.max(Comparator.comparingInt(VillageContests::showScore))
				.orElse(null);
		if (cat == null) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.contest.no_cat"));
			return;
		}
		player.setAttached(HomesteadAttachments.CONTEST_ENTRY, new Entry(today, event, 0, true));
		player.sendSystemMessage(Component.translatable(
				"message.cozyhomestead.contest.cat_judged", cat.getDisplayName(), showScore(cat)));
		award(player, event, today, showScore(cat));
	}

	/** How well a cat is looked after, 0 to 100. Every learned trick adds to it, a sick cat loses 30. */
	public static int showScore(Cat cat) {
		CatCareState state = CatCareHelper.getState(cat);
		int care = (state.hunger() + state.thirst() + state.cleanliness() + state.happiness() + state.affection()) / 5;
		return Math.clamp(care * 9 / 10 + trickPoints(cat) - (state.isSick() ? 30 : 0), 0, 100);
	}

	private static int trickPoints(Cat cat) {
		return CatTraining.of(cat).learned().size() * POINTS_PER_TRICK;
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % TICK_INTERVAL != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			Entry entry = player.getAttached(HomesteadAttachments.CONTEST_ENTRY);
			if (entry == null || entry.finished()) {
				continue;
			}
			if (entry.day() != PetBonds.today(player.level()) || timeOfDay(server) >= CONTEST_END) {
				player.setAttached(HomesteadAttachments.CONTEST_ENTRY,
						new Entry(entry.day(), entry.event(), entry.fishBefore(), true));
				int caught = totalFish(player) - entry.fishBefore();
				player.sendSystemMessage(Component.translatable("message.cozyhomestead.contest.fishing_over", caught));
				if (caught > 0) {
					award(player, entry.event(), entry.day(), caught);
				}
			}
		}
	}

	/** The best villagers' results on {@code day}. */
	public static int[] rivalScores(VillageEvent event, int day) {
		RandomSource random = RandomSource.create(day * 31L + event.ordinal());
		random.nextInt();
		int[] scores = new int[RIVALS];
		for (int i = 0; i < RIVALS; i++) {
			scores[i] = event == VillageEvent.FISHING_CONTEST ? 3 + random.nextInt(10) : 50 + random.nextInt(38);
		}
		return scores;
	}

	/** 1 for the winner. A draw counts for the player. */
	public static int place(VillageEvent event, int day, int score) {
		int place = 1;
		for (int rival : rivalScores(event, day)) {
			if (rival > score) {
				place++;
			}
		}
		return place;
	}

	private static void award(ServerPlayer player, VillageEvent event, int day, int score) {
		int place = place(event, day, score);
		int prize = PRIZES[place - 1];
		CoinPurse.deposit(player, prize);
		player.sendSystemMessage(Component.translatable("message.cozyhomestead.contest.result",
				Component.translatable(event.translationKey()), place, RIVALS + 1, prize).withStyle(ChatFormatting.GOLD));
		player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.2f);
		if (place == 1) {
			HomesteadAdvancements.grant(player, HomesteadAdvancements.VILLAGE_CONTEST_WINNER);
		}
	}
}
