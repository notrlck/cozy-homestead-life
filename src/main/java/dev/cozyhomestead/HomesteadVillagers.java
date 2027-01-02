package dev.cozyhomestead;

import com.google.common.collect.ImmutableSet;
import dev.cozyhomestead.shop.NpcShop;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.level.block.Block;

import java.util.function.Predicate;

/**
 * Villager professions for the NPC shops. They have no vanilla trades; interacting opens the shop screen instead.
 * The job sites are made claimable by {@code data/minecraft/tags/point_of_interest_type/acquirable_job_site.json}.
 */
public final class HomesteadVillagers {
	private HomesteadVillagers() {
	}

	public static void initialize() {
		register(NpcShop.STORE, HomesteadBlocks.STORE_COUNTER, SoundEvents.VILLAGER_WORK_FARMER);
		register(NpcShop.ADOPTION, HomesteadBlocks.ADOPTION_COUNTER, SoundEvents.VILLAGER_WORK_LEATHERWORKER);
		register(NpcShop.VET, HomesteadBlocks.VET_COUNTER, SoundEvents.VILLAGER_WORK_CLERIC);
	}

	private static void register(NpcShop shop, Block counter, SoundEvent workSound) {
		Identifier id = shop.profession().identifier();
		PoiHelper.register(id, 1, 1, counter);
		ResourceKey<PoiType> jobSite = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id);
		Predicate<Holder<PoiType>> isJobSite = poi -> poi.is(jobSite);
		Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, shop.profession(), new VillagerProfession(
				Component.translatable(shop.titleKey()),
				isJobSite,
				isJobSite,
				ImmutableSet.of(),
				ImmutableSet.of(),
				workSound,
				Int2ObjectMaps.emptyMap()
		));
	}
}
