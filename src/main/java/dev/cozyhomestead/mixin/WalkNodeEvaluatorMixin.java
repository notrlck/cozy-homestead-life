package dev.cozyhomestead.mixin;

import dev.cozyhomestead.shop.VillageShopHouses;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Villagers may not open the door of a player's Starter Cottage ({@link DoorBlockMixin}), so their routes must not lead
 * through it either. Otherwise they walk up to the door and stay there.
 */
@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin extends NodeEvaluator {
	@Inject(
			method = "getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;",
			at = @At("RETURN"),
			cancellable = true
	)
	private void cozyhomestead$blockCottageDoor(
			PathfindingContext context, int x, int y, int z, CallbackInfoReturnable<PathType> cir) {
		PathType type = cir.getReturnValue();
		if ((type == PathType.DOOR_WOOD_CLOSED || type == PathType.DOOR_OPEN)
				&& this.mob instanceof Villager villager
				&& villager.level() instanceof ServerLevel level
				&& VillageShopHouses.isInPlayerCottage(level, new BlockPos(x, y, z))) {
			cir.setReturnValue(PathType.BLOCKED);
		}
	}
}
