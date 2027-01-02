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
	public static final BlockItemId CAT_WATER_FOUNTAIN = create("cat_water_fountain");
	public static final BlockItemId YARN_BALL = create("yarn_ball");
	public static final BlockItemId CATNIP_MOUSE = create("catnip_mouse");

	// Hamster enclosure blocks
	public static final BlockItemId HAMSTER_CAGE = create("hamster_cage");
	public static final BlockItemId HAMSTER_WHEEL = create("hamster_wheel");
	public static final BlockItemId HAMSTER_TUNNEL = create("hamster_tunnel");

	// Cozy flowers
	public static final BlockItemId LAVENDER = create("lavender");
	public static final BlockItemId COZY_SUNFLOWER = create("cozy_sunflower");

	// Kitchen station
	public static final BlockItemId COOKING_SKILLET = create("cooking_skillet");
	public static final BlockItemId COZY_STOVE = create("cozy_stove");

	// Shopkeeping blocks
	public static final BlockItemId MARKET_STALL = create("market_stall");
	public static final BlockItemId TIP_REGISTER = create("tip_register");
	public static final BlockItemId SHOP_SIGN = create("shop_sign");
	public static final BlockItemId STORE_COUNTER = create("store_counter");
	public static final BlockItemId ADOPTION_COUNTER = create("adoption_counter");
	public static final BlockItemId VET_COUNTER = create("vet_counter");

	// Home furniture
	public static final BlockItemId COZY_CHAIR = create("cozy_chair");
	public static final BlockItemId DINING_TABLE = create("dining_table");
	public static final BlockItemId COZY_SOFA = create("cozy_sofa");
	public static final BlockItemId COZY_RUG = create("cozy_rug");
	public static final BlockItemId COZY_LAMP = create("cozy_lamp");
	public static final BlockItemId KITCHEN_SINK = create("kitchen_sink");
	public static final BlockItemId BATHTUB = create("bathtub");
	public static final BlockItemId TOILET = create("toilet");
	public static final BlockItemId COZY_BOOKSHELF = create("cozy_bookshelf");
	public static final BlockItemId POTTED_PLANT = create("potted_plant");
	public static final BlockItemId WINDOW_CURTAINS = create("window_curtains");
	public static final BlockItemId WALL_CLOCK = create("wall_clock");
	public static final BlockItemId DOORMAT = create("doormat");

	public static final BlockItemId PHOTO_FRAME = create("photo_frame");
	public static final BlockItemId SEASONAL_WREATH = create("seasonal_wreath");
	public static final BlockItemId NOTICE_BOARD = create("notice_board");

	private HomesteadBlockItemIds() {
	}

	private static BlockItemId create(String path) {
		Identifier id = HomesteadConstants.id(path);
		return BlockItemId.create(id, id);
	}
}
