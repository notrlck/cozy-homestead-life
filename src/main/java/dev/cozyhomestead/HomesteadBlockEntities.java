package dev.cozyhomestead;

import dev.cozyhomestead.cooking.CozyStoveBlockEntity;
import dev.cozyhomestead.cooking.SkilletBlockEntity;
import dev.cozyhomestead.home.PhotoFrameBlockEntity;
import dev.cozyhomestead.home.WallClockBlockEntity;
import dev.cozyhomestead.pet.cat.CatBowlBlockEntity;
import dev.cozyhomestead.pet.cat.LitterBoxBlockEntity;
import dev.cozyhomestead.pet.hamster.HamsterCageBlockEntity;
import dev.cozyhomestead.pet.hamster.HamsterWheelBlockEntity;
import dev.cozyhomestead.shop.MarketStallBlockEntity;
import dev.cozyhomestead.shop.RegisterBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class HomesteadBlockEntities {
	public static final BlockEntityType<CatBowlBlockEntity> CAT_BOWL = register(
			"cat_bowl",
			FabricBlockEntityTypeBuilder.create(CatBowlBlockEntity::new, HomesteadBlocks.CAT_BOWL).build()
	);
	public static final BlockEntityType<LitterBoxBlockEntity> LITTER_BOX = register(
			"litter_box",
			FabricBlockEntityTypeBuilder.create(LitterBoxBlockEntity::new, HomesteadBlocks.LITTER_BOX).build()
	);
	public static final BlockEntityType<HamsterCageBlockEntity> HAMSTER_CAGE = register(
			"hamster_cage",
			FabricBlockEntityTypeBuilder.create(HamsterCageBlockEntity::new, HomesteadBlocks.HAMSTER_CAGE).build()
	);
	public static final BlockEntityType<HamsterWheelBlockEntity> HAMSTER_WHEEL = register(
			"hamster_wheel",
			FabricBlockEntityTypeBuilder.create(HamsterWheelBlockEntity::new, HomesteadBlocks.HAMSTER_WHEEL).build()
	);
	public static final BlockEntityType<SkilletBlockEntity> SKILLET = register(
			"cooking_skillet",
			FabricBlockEntityTypeBuilder.create(SkilletBlockEntity::new, HomesteadBlocks.COOKING_SKILLET).build()
	);
	public static final BlockEntityType<MarketStallBlockEntity> MARKET_STALL = register(
			"market_stall",
			FabricBlockEntityTypeBuilder.create(MarketStallBlockEntity::new, HomesteadBlocks.MARKET_STALL).build()
	);
	public static final BlockEntityType<RegisterBlockEntity> TIP_REGISTER = register(
			"tip_register",
			FabricBlockEntityTypeBuilder.create(RegisterBlockEntity::new, HomesteadBlocks.TIP_REGISTER).build()
	);

	public static final BlockEntityType<CozyStoveBlockEntity> COZY_STOVE = register(
			"cozy_stove",
			FabricBlockEntityTypeBuilder.create(CozyStoveBlockEntity::new, HomesteadBlocks.COZY_STOVE).build()
	);
	public static final BlockEntityType<WallClockBlockEntity> WALL_CLOCK = register(
			"wall_clock",
			FabricBlockEntityTypeBuilder.create(WallClockBlockEntity::new, HomesteadBlocks.WALL_CLOCK).build()
	);
	public static final BlockEntityType<PhotoFrameBlockEntity> PHOTO_FRAME = register(
			"photo_frame",
			FabricBlockEntityTypeBuilder.create(PhotoFrameBlockEntity::new, HomesteadBlocks.PHOTO_FRAME).build()
	);

	private HomesteadBlockEntities() {
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(String path, BlockEntityType<T> type) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, HomesteadConstants.id(path), type);
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead block entities");
	}
}
