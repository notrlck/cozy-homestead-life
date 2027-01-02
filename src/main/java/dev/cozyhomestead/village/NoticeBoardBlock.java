package dev.cozyhomestead.village;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.home.FurnitureBlock;
import dev.cozyhomestead.network.OpenNoticeBoardPayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.season.Seasons;
import dev.cozyhomestead.shop.MarketDemand;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/** Shows the season, the coming village events, the market's demand, and the player's friends nearby. */
public class NoticeBoardBlock extends FurnitureBlock {
	private static final double FRIEND_RADIUS = 64.0;
	private static final int FRIENDS_SHOWN = 6;

	public NoticeBoardBlock(Properties properties) {
		super(properties, Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0));
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player instanceof ServerPlayer serverPlayer) {
			open(serverPlayer, pos);
		}
		return InteractionResult.SUCCESS;
	}

	private static void open(ServerPlayer player, BlockPos pos) {
		MinecraftServer server = player.level().getServer();
		Season season = Seasons.current(server);
		List<Integer> events = IntStream.range(0, VillageEvent.WEEK)
				.mapToObj(ahead -> VillageEvent.on(server, ahead))
				.map(event -> event == null ? -1 : event.ordinal())
				.toList();
		List<OpenNoticeBoardPayload.Friend> friends = player.level()
				.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(FRIEND_RADIUS)).stream()
				.map(villager -> new OpenNoticeBoardPayload.Friend(
						villager.getName().getString(), VillagerFriends.get(villager, player.getUUID()).points()))
				.filter(friend -> friend.points() > 0)
				.sorted(Comparator.comparingInt(OpenNoticeBoardPayload.Friend::points).reversed())
				.limit(FRIENDS_SHOWN)
				.toList();
		ServerPlayNetworking.send(player, new OpenNoticeBoardPayload(
				pos,
				PetBonds.today(player.level()),
				season == null ? -1 : season.ordinal(),
				Seasons.dayOfSeason(server),
				MarketDemand.featured(server).ordinal(),
				MarketDemand.featured(server, 1).ordinal(),
				events,
				VillageContests.status(player).ordinal(),
				VillageContests.fishCaught(player),
				friends
		));
	}

	/** Enters today's contest and shows the updated board. */
	public static void joinContest(ServerPlayer player, BlockPos pos) {
		if (player.isAlive() && !player.isSpectator() && player.blockPosition().distSqr(pos) <= 64.0
				&& player.level().getBlockState(pos).is(HomesteadBlocks.NOTICE_BOARD)) {
			VillageContests.join(player);
			open(player, pos);
		}
	}
}
