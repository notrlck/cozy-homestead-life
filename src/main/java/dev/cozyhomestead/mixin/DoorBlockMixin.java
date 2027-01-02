package dev.cozyhomestead.mixin;

import dev.cozyhomestead.shop.VillageShopHouses;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents villagers from opening doors belonging to a player's Starter Cottage.
 */
@Mixin(DoorBlock.class)
public abstract class DoorBlockMixin {
	@Inject(method = "setOpen", at = @At("HEAD"), cancellable = true)
	private void cozyhomestead$blockVillagerCottageDoor(
			@Nullable Entity entity,
			Level level,
			BlockState state,
			BlockPos pos,
			boolean open,
			CallbackInfo ci
	) {
		if (open
				&& entity instanceof Villager
				&& level instanceof ServerLevel serverLevel
				&& VillageShopHouses.isInPlayerCottage(serverLevel, pos)) {
			ci.cancel();
		}
	}
}
