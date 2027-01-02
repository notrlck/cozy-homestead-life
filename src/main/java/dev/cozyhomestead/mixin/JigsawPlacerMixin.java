package dev.cozyhomestead.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.cozyhomestead.shop.VillageShopHouses;
import net.minecraft.core.Registry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Offers the villager shop houses first at village house plots, see {@link VillageShopHouses}.
 */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
public abstract class JigsawPlacerMixin {
	@Shadow
	@Final
	private Registry<StructureTemplatePool> pools;

	@Shadow
	@Final
	private List<? super PoolElementStructurePiece> pieces;

	@WrapOperation(
			method = "tryPlacingChildren",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/levelgen/structure/pools/StructureTemplatePool;getShuffledTemplates(Lnet/minecraft/util/RandomSource;)Ljava/util/List;",
					ordinal = 0
			)
	)
	private List<StructurePoolElement> cozyhomestead$offerShopHouses(
			StructureTemplatePool pool, RandomSource random, Operation<List<StructurePoolElement>> original) {
		return VillageShopHouses.offerFirst(pools.getResourceKey(pool), pieces, original.call(pool, random));
	}
}
