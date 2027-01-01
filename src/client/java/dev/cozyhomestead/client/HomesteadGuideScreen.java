package dev.cozyhomestead.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Tabbed Blaze3D in-game Homestead Field Guide covering Cat Care, Hamsters,
 * Kitchen, Shopkeeping, and Operator Commands.
 */
public class HomesteadGuideScreen extends Screen {
	private static final int TAB_COUNT = 5;
	private static final String[] TAB_KEYS = {
			"screen.cozyhomestead.guide.tab.cat_care",
			"screen.cozyhomestead.guide.tab.hamsters",
			"screen.cozyhomestead.guide.tab.kitchen",
			"screen.cozyhomestead.guide.tab.shopkeeping",
			"screen.cozyhomestead.guide.tab.commands"
	};

	private static final List<List<String>> TAB_LINES = List.of(
			List.of(
					"REALISTIC CAT CARE",
					"- Stats: Hunger, Happiness, Cleanliness, Affection.",
					"- Cat Bowl: Fill with Kibble, Wet Food, Cooked Fish, Milk.",
					"- Fresh Fish Bonus: Hand-feed Cooked Cod/Salmon or",
					"  Herb-Basted Fish for extra Happiness & Affection!",
					"- Litter Box: Clean waste with a Brick or Iron Scoop;",
					"  refill with Clean Litter or Sand.",
					"- Scratching Post & Bed: Boosts happiness & home stay.",
					"- Brush & Cozy Harness: Cleanliness, affection & buffs.",
					"- Inspect: Sneak-look for HUD, or use Pet Care Journal."
			),
			List.of(
					"HAMSTERS & ENCLOSURES",
					"- 5 Coat Variants: Golden, Cream, Cinnamon, Panda, Frost.",
					"- Taming: Feed Hamster Seed Mix or Veggie Treats.",
					"- Carry Pouch: Right-click a hamster to scoop it up",
					"  preserving its name, coat, hunger, happiness & bond!",
					"- Hamster Cage: Place pouch on cage to house your pal.",
					"  Refill Bedding, Water Bottle, and Seed Mix dish.",
					"- Hamster Wheel: Place beside a cage or in a playroom",
					"  so hamsters run for happiness & enclosure bond!"
			),
			List.of(
					"ZERO-MINING KITCHEN, FISHING & HUNTING",
					"- Skillet: Craft from Brick, Copper, Iron, or Coin trade.",
					"- Classic Dishes: Tomato Basil Soup, Homestead Stew,",
					"  Strawberry Pastry, Lavender Tea, Artisan Pet Treats.",
					"- Fishing & Hunting Skillet Recipes:",
					"  * Cod/Salmon + Herbs + Tomato -> Herb-Basted Fish",
					"  * Rabbit/Mutton + Herbs + Carrot/Tomato -> Hunter's Stew",
					"  * Chicken + Dried Lavender + Tomato -> Glazed Poultry",
					"  * Beef/Pork + Herbs + Potato -> Campfire Herb Roast",
					"- Quality: Campfire/Smoker + Herbs/Lavender -> Artisanal!"
			),
			List.of(
					"VILLAGER SHOPKEEPING & SURFACE TRADES",
					"- Zero-Mining Gear: Craft Register/Sign/Ledger from",
					"  Wood, Glass, Brick, String, Ink, or Homestead Coins.",
					"- Market Stall: Stock meals, herbs, flowers, fish,",
					"  pelts, leather, rabbit hide & hunted meats for Coins!",
					"- Bonus Tips: Fishermen tip on fish; Leatherworkers on",
					"  pelts/leather; Butchers on meats & hearty stews.",
					"- Villager Coin Trades: Farmers, Fishermen, Toolsmiths",
					"  & Wandering Traders accept Coins for seeds, rods & iron.",
					"- Dusk Summary: Daily sales toast & chat report at dusk!"
			),
			List.of(
					"ADVANCEMENTS & DEBUG COMMANDS",
					"- Open Advancements (L) -> Cozy Homestead Life tab",
					"  for 13 milestones across all 4 gameplay branches.",
					"",
					"Operator Commands (Permission Level 2+):",
					"- /cozyhomestead debug starter_kit",
					"  Grants blocks, tools, seeds & spawn eggs to test.",
					"- /cozyhomestead debug hungry_cats",
					"  Lowers nearby cats' stats to test bowl/litter AI.",
					"- /cozyhomestead debug trigger_dusk_summary",
					"  Sends a sample Dusk Daily Sales Summary toast.",
					"- /cozyhomestead debug grant_advancements",
					"  Grants all 13 Cozy Homestead advancements."
			)
	);

	private int activeTab;

	public HomesteadGuideScreen(int initialTab) {
		super(Component.translatable("screen.cozyhomestead.guide.title"));
		this.activeTab = Math.max(0, Math.min(TAB_COUNT - 1, initialTab));
	}

	@Override
	protected void init() {
		int panelW = 310;
		int panelH = 206;
		int left = (this.width - panelW) / 2;
		int top = (this.height - panelH) / 2;

		int tabW = 58;
		for (int i = 0; i < TAB_COUNT; i++) {
			final int index = i;
			addRenderableWidget(Button.builder(Component.translatable(TAB_KEYS[i]), btn -> this.activeTab = index)
					.bounds(left + 8 + i * (tabW + 1), top + 24, tabW, 18)
					.build());
		}

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + (panelW - 80) / 2, top + panelH - 24, 80, 18)
				.build());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int panelW = 310;
		int panelH = 206;
		int left = (this.width - panelW) / 2;
		int top = (this.height - panelH) / 2;

		// Cozy oak frame + warm parchment interior
		graphics.fill(left, top, left + panelW, top + panelH, 0xF02B2017);
		graphics.outline(left, top, panelW, panelH, 0xFFE2B778);
		graphics.fill(left + 8, top + 46, left + panelW - 8, top + panelH - 28, 0xFF382B20);
		graphics.outline(left + 8, top + 46, panelW - 16, panelH - 74, 0xFF7A5B3E);

		// Title + active tab indicator strip
		graphics.text(this.font, this.title, left + 10, top + 8, 0xFFFFE9C6, true);
		int tabW = 58;
		int highlightX = left + 8 + activeTab * (tabW + 1);
		graphics.fill(highlightX, top + 43, highlightX + tabW, top + 45, 0xFFF2C84B);

		// Tab content lines
		List<String> lines = TAB_LINES.get(activeTab);
		for (int i = 0; i < lines.size(); i++) {
			int color = (i == 0) ? 0xFFF5CF6B : 0xFFEFE4D6;
			graphics.text(this.font, lines.get(i), left + 14, top + 52 + i * 11, color, i == 0);
		}

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
