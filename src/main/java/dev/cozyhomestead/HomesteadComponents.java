package dev.cozyhomestead;

import dev.cozyhomestead.cooking.FoodQuality;
import dev.cozyhomestead.pet.hamster.HamsterState;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.UnaryOperator;

public final class HomesteadComponents {
	public static final DataComponentType<HamsterState> HAMSTER_STATE = register(
			"hamster_state",
			builder -> builder
					.persistent(HamsterState.CODEC)
					.networkSynchronized(HamsterState.STREAM_CODEC)
	);

	public static final DataComponentType<FoodQuality> FOOD_QUALITY = register(
			"food_quality",
			builder -> builder
					.persistent(FoodQuality.CODEC)
					.networkSynchronized(FoodQuality.STREAM_CODEC)
	);

	private HomesteadComponents() {
	}

	private static <T> DataComponentType<T> register(String path, UnaryOperator<DataComponentType.Builder<T>> configurator) {
		return Registry.register(
				BuiltInRegistries.DATA_COMPONENT_TYPE,
				HomesteadConstants.id(path),
				configurator.apply(DataComponentType.builder()).build()
		);
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead data components");
	}
}
