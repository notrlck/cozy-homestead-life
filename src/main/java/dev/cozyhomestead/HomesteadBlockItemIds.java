package dev.cozyhomestead;

import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;

/**
 * 26.2-aligned paired Block + BlockItem identifiers using Mojang's {@link BlockItemId}.
 * Keeps block/item registration and tag datagen decoupled from removed valueLookupBuilder APIs.
 */
public final class HomesteadBlockItemIds {
	// Cat care blocks
	public static final BlockItemId CAT_BOWL = create("cat_bowl");
	public static final BlockItemId LITTER_BOX = create("litter_box");
	public static final BlockItemId CAT_SCRATCHING_POST = create("cat_scratching_post");
	public static final BlockItemId CAT_BED = create("cat_bed");

	// Hamster enclosure blocks
	public static final BlockItemId HAMSTER_CAGE = create("hamster_cage");
	public static final BlockItemId HAMSTER_WHEEL = create("hamster_wheel");

	// Cozy flowers
	public static final BlockItemId LAVENDER = create("lavender");
	public static final BlockItemId COZY_SUNFLOWER = create("cozy_sunflower");

	// Kitchen station
	public static final BlockItemId COOKING_SKILLET = create("cooking_skillet");

	// Shopkeeping blocks
	public static final BlockItemId MARKET_STALL = create("market_stall");
	public static final BlockItemId TIP_REGISTER = create("tip_register");
	public static final BlockItemId SHOP_SIGN = create("shop_sign");

	private HomesteadBlockItemIds() {
	}

	private static BlockItemId create(String path) {
		Identifier id = HomesteadConstants.id(path);
		return BlockItemId.create(id, id);
	}
}
