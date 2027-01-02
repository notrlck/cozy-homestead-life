package dev.cozyhomestead.home;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.shop.VillageShopHouses;
import dev.cozyhomestead.village.VillageTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Places new worlds' initial spawn inside a village's Starter Cottage and welcomes players on first join.
 * Existing worlds without a recorded starter cottage spawn are left untouched.
 */
public final class VillageStarterSpawn {
	/** Local coordinates of the cozy rug inside the 11x12x12 Starter Cottage template. */
	private static final BlockPos COTTAGE_RUG_OFFSET = new BlockPos(5, 1, 7);
	private static final int VILLAGE_SEARCH_RADIUS_CHUNKS = 100;
	private static final int[][] SEARCH_OFFSETS = {
			{0, 0},
			{512, 0},
			{-512, 0},
			{0, 512},
			{0, -512}
	};

	private VillageStarterSpawn() {
	}

	public static void configureInitialSpawn(ServerLevel level, ServerLevelData serverLevelData, boolean isDebug) {
		if (isDebug || level.dimension() != Level.OVERWORLD) {
			return;
		}
		BlockPos origin = serverLevelData.getRespawnData().pos();
		PoolElementStructurePiece cottage = findStarterCottage(level, origin);
		if (cottage == null) {
			HomesteadConstants.LOGGER.info("No living village Starter Cottage found near {}; keeping default spawn.", origin);
			return;
		}

		BlockPos rugPos = cottage.getPosition().offset(COTTAGE_RUG_OFFSET.rotate(cottage.getRotation()));
		float yaw = cottage.getRotation().rotate(Direction.NORTH).toYRot();

		// Force-generate the cottage chunk so we can verify standing headroom
		level.getChunk(rugPos);
		BlockPos spawnPos = rugPos;
		if (!level.getBlockState(rugPos.above()).getCollisionShape(level, rugPos.above()).isEmpty()) {
			spawnPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rugPos);
		}

		LevelData.RespawnData respawn = LevelData.RespawnData.of(level.dimension(), spawnPos, yaw, 0.0f);
		serverLevelData.setSpawn(respawn);
		level.setAttached(HomesteadAttachments.STARTER_COTTAGE_SPAWN, respawn);
		HomesteadConstants.LOGGER.info("Placed world spawn at village Starter Cottage: {}", spawnPos);
	}

	public static void onPlayerJoin(ServerPlayer player, MinecraftServer server) {
		if (Boolean.TRUE.equals(player.getAttached(HomesteadAttachments.WELCOMED))) {
			return;
		}
		player.setAttached(HomesteadAttachments.WELCOMED, true);
		if (!player.getInventory().contains(stack -> stack.is(HomesteadItems.HOMESTEAD_GUIDE))) {
			ItemStack guide = new ItemStack(HomesteadItems.HOMESTEAD_GUIDE, 1);
			if (!player.getInventory().add(guide)) {
				player.drop(guide, false);
			}
		}

		ServerLevel overworld = server.overworld();
		LevelData.RespawnData starterSpawn = overworld.getAttached(HomesteadAttachments.STARTER_COTTAGE_SPAWN);
		if (starterSpawn == null) {
			// A world from before the mod, or one without a cottage
			player.sendSystemMessage(Component.translatable("message.cozyhomestead.welcome"));
			return;
		}

		BlockPos pos = starterSpawn.pos();
		overworld.getChunk(pos);
		player.teleportTo(
				overworld,
				pos.getX() + 0.5,
				pos.getY() + 0.1,
				pos.getZ() + 0.5,
				Set.of(),
				starterSpawn.yaw(),
				0.0f,
				true
		);

		player.sendSystemMessage(Component.translatable("message.cozyhomestead.welcome_cottage"));
	}

	/** Looks at the nearest village from several points and returns the cottage of the one on the gentlest terrain. */
	private static @Nullable PoolElementStructurePiece findStarterCottage(ServerLevel level, BlockPos origin) {
		Set<ChunkPos> villages = new LinkedHashSet<>();
		for (int[] offset : SEARCH_OFFSETS) {
			BlockPos probe = origin.offset(offset[0], 0, offset[1]);
			BlockPos villagePos = level.findNearestMapStructure(StructureTags.VILLAGE, probe, VILLAGE_SEARCH_RADIUS_CHUNKS, false);
			if (villagePos != null) {
				villages.add(ChunkPos.containing(villagePos));
			}
		}
		var chunks = level.getChunkSource();
		return villages.stream()
				.sorted(Comparator.comparingInt(village ->
						VillageTerrain.survey(chunks.getGenerator(), chunks.randomState(), level, village).roughness()))
				.map(village -> findCottage(level, village))
				.filter(Objects::nonNull)
				.findFirst().orElse(null);
	}

	private static @Nullable PoolElementStructurePiece findCottage(ServerLevel level, ChunkPos village) {
		for (StructureStart start : level.structureManager().startsForStructure(village, structure -> true)) {
			if (!start.isValid()) {
				continue;
			}
			for (StructurePiece piece : start.getPieces()) {
				if (VillageShopHouses.isCottagePiece(piece) && piece instanceof PoolElementStructurePiece poolPiece) {
					return poolPiece;
				}
			}
		}
		return null;
	}
}
