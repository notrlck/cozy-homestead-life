package dev.cozyhomestead;

import dev.cozyhomestead.home.SeatEntity;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class HomesteadEntities {
	public static final ResourceKey<EntityType<?>> HAMSTER_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, HomesteadConstants.id("hamster"));

	public static final EntityType<HamsterEntity> HAMSTER = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			HAMSTER_KEY,
			EntityType.Builder.of(HamsterEntity::new, MobCategory.CREATURE)
					.sized(0.45f, 0.35f)
					.clientTrackingRange(8)
					.build(HAMSTER_KEY)
	);

	public static final ResourceKey<EntityType<?>> SEAT_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, HomesteadConstants.id("seat"));

	public static final EntityType<SeatEntity> SEAT = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			SEAT_KEY,
			EntityType.Builder.<SeatEntity>of(SeatEntity::new, MobCategory.MISC)
					.sized(0.01f, 0.01f)
					.noSummon()
					.noLootTable()
					.build(SEAT_KEY)
	);

	private HomesteadEntities() {
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(HAMSTER, HamsterEntity.createAttributes());
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead entities");
	}
}
