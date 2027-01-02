package dev.cozyhomestead.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.cozyhomestead.shop.VillageShopHouses;
import dev.cozyhomestead.village.VillageTerrain;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Keeps villages off rough terrain, see {@link VillageTerrain}, and re-rolls the layout of the rare village that had
 * no room for every shop house, see {@link VillageShopHouses}.
 */
@Mixin(Structure.class)
public abstract class StructureMixin {
	/** World generation, the spawn search, and {@code /locate} all ask here, so they agree on where villages are. */
	@ModifyReturnValue(method = "findValidGenerationPoint", at = @At("RETURN"))
	private Optional<Structure.GenerationStub> cozyhomestead$rejectRoughVillageSite(
			Optional<Structure.GenerationStub> original, Structure.GenerationContext context) {
		if (original.isEmpty()) {
			return original;
		}
		Holder<Structure> holder = context.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder((Structure) (Object) this);
		return VillageShopHouses.isVillage(holder) && !VillageTerrain.isWalkable(context) ? Optional.empty() : original;
	}

	@WrapMethod(method = "generate")
	private StructureStart cozyhomestead$ensureShopHouses(
			Holder<Structure> structure, ResourceKey<Level> dimension, RegistryAccess registries, ChunkGenerator generator,
			BiomeSource biomes, RandomState randomState, StructureTemplateManager templates, long seed, ChunkPos chunk,
			int references, LevelHeightAccessor heights, Predicate<Holder<Biome>> validBiome, Operation<StructureStart> original) {
		return VillageShopHouses.rerollUntilComplete(structure, seed, rolledSeed -> original.call(
				structure, dimension, registries, generator, biomes, randomState, templates, rolledSeed, chunk,
				references, heights, validBiome));
	}
}
