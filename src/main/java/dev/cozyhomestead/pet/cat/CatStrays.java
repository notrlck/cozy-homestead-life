package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

/**
 * Occasional stray cats near villages and dirt paths. Feeding one a few times earns its trust and rescues it.
 */
public final class CatStrays {
	private static final int SPAWN_INTERVAL = 1200;
	private static final int SPAWN_CHANCE = 4;
	private static final double STRAY_CAP_RADIUS = 64.0;
	private static final int TRUST_TO_RESCUE = 55;
	private static final int TRUST_PER_FEEDING = 18;

	private CatStrays() {
	}

	public static void tickSpawning(ServerLevel level) {
		if (!level.dimension().equals(Level.OVERWORLD) || level.getGameTime() % SPAWN_INTERVAL != 0) {
			return;
		}
		RandomSource random = level.getRandom();
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() || random.nextInt(SPAWN_CHANCE) != 0 || hasStrayNearby(level, player)) {
				continue;
			}
			BlockPos pos = findSpawnPos(level, player, random);
			if (pos != null && spawnStray(level, pos) != null) {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.stray.nearby"));
			}
		}
	}

	private static boolean hasStrayNearby(ServerLevel level, ServerPlayer player) {
		return !level.getEntitiesOfClass(
				Cat.class,
				player.getBoundingBox().inflate(STRAY_CAP_RADIUS),
				cat -> CatCareHelper.getState(cat).stray()
		).isEmpty();
	}

	private static @Nullable BlockPos findSpawnPos(ServerLevel level, ServerPlayer player, RandomSource random) {
		for (int attempt = 0; attempt < 8; attempt++) {
			double angle = random.nextDouble() * Math.PI * 2.0;
			double distance = 20.0 + random.nextDouble() * 20.0;
			int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
			int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
			if (!level.isLoaded(new BlockPos(x, player.getBlockY(), z))) {
				continue;
			}
			BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			boolean standable = level.getFluidState(pos.below()).isEmpty()
					&& level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
					&& !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
			if (standable && (level.isCloseToVillage(pos, 2) || isNearPath(level, pos))) {
				return pos;
			}
		}
		return null;
	}

	private static boolean isNearPath(ServerLevel level, BlockPos pos) {
		for (BlockPos scan : BlockPos.betweenClosed(pos.offset(-4, -2, -4), pos.offset(4, 0, 4))) {
			if (level.getBlockState(scan).is(Blocks.DIRT_PATH)) {
				return true;
			}
		}
		return false;
	}

	public static @Nullable Cat spawnStray(ServerLevel level, BlockPos pos) {
		Cat cat = EntityTypes.CAT.spawn(level, pos, EntitySpawnReason.EVENT);
		if (cat == null) {
			return null;
		}
		RandomSource random = level.getRandom();
		CatBreeds.apply(cat, CatBreeds.random(random));
		CatAilment ailment = random.nextInt(3) == 0
				? CatAilment.values()[1 + random.nextInt(CatAilment.values().length - 1)]
				: CatAilment.NONE;
		CatCareHelper.setState(cat, new CatCareState(
				25 + random.nextInt(20), 30, 25 + random.nextInt(20), 5, 0, 0, 35, 80, ailment, true
		));
		return cat;
	}

	/** Feeding a stray builds trust instead of vanilla's random taming roll. */
	public static InteractionResult tryFeed(Cat cat, Player player, ItemStack stack) {
		CatCareState state = CatCareHelper.getState(cat);
		if (!state.stray() || cat.isTame() || !(stack.is(HomesteadTags.Items.CAT_FOOD) || stack.is(ItemTags.CAT_FOOD))) {
			return InteractionResult.PASS;
		}
		if (!(player instanceof ServerPlayer serverPlayer) || !(cat.level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		// A stray someone is caring for should not despawn halfway through its rescue
		cat.setPersistenceRequired();
		cat.playSound(SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().eatSound().value(), 0.8f, 1.1f);

		CatCareState fed = state.adjust(25, 12, 0, TRUST_PER_FEEDING);
		if (fed.affection() >= TRUST_TO_RESCUE) {
			CatCareHelper.setState(cat, fed.withStray(false));
			cat.tame(player);
			CatBreeds.collect(serverPlayer, cat);
			level.sendParticles(ParticleTypes.HEART, cat.getX(), cat.getY() + 0.6, cat.getZ(), 9, 0.35, 0.25, 0.35, 0.02);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.stray.rescued", Component.translatable(CatBreeds.translationKey(cat))));
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_FIRST_RESCUE);
		} else {
			CatCareHelper.setState(cat, fed);
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cat.getX(), cat.getY() + 0.5, cat.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
			player.sendOverlayMessage(Component.translatable(
					"message.cozyhomestead.stray.trust", fed.affection(), TRUST_TO_RESCUE));
		}
		return InteractionResult.SUCCESS;
	}
}
