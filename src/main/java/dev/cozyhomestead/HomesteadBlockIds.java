package dev.cozyhomestead;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;

/**
 * 26.2-aligned block-only ResourceKeys for blocks that do not share a 1:1 BlockItemId
 * (for example crop blocks planted via dedicated seed items in {@link HomesteadItemIds}).
 */
public final class HomesteadBlockIds {
	public static final ResourceKey<Block> TOMATO_CROP = create("tomato_crop");
	public static final ResourceKey<Block> STRAWBERRY_CROP = create("strawberry_crop");
	public static final ResourceKey<Block> HERB_CROP = create("herb_crop");

	private HomesteadBlockIds() {
	}

	private static ResourceKey<Block> create(String path) {
		return ResourceKey.create(Registries.BLOCK, HomesteadConstants.id(path));
	}
}
