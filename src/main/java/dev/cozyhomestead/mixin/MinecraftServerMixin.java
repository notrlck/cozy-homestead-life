package dev.cozyhomestead.mixin;

import dev.cozyhomestead.home.VillageStarterSpawn;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.LevelLoadListener;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Moves initial world spawn into the nearest living village's Starter Cottage on newly created worlds.
 */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
	@Inject(method = "setInitialSpawn", at = @At("TAIL"))
	private static void cozyhomestead$spawnInVillageCottage(
			ServerLevel level,
			ServerLevelData serverLevelData,
			boolean generateBonusChest,
			boolean isDebug,
			LevelLoadListener loadListener,
			CallbackInfo ci
	) {
		VillageStarterSpawn.configureInitialSpawn(level, serverLevelData, isDebug);
	}
}
