package dev.cozyhomestead.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class CozyHomesteadDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		HomesteadBlockTagProvider blockTags = pack.addProvider(HomesteadBlockTagProvider::new);
		pack.addProvider((output, registries) -> new HomesteadItemTagProvider(output, registries, blockTags));
		pack.addProvider(HomesteadLootTableProvider::new);
		pack.addProvider(HomesteadModelProvider::new);
		pack.addProvider(HomesteadRecipeProvider::new);
		pack.addProvider(HomesteadAdvancementProvider::new);
		pack.addProvider(HomesteadLangProvider::new);
	}
}
