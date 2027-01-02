package dev.cozyhomestead.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Tabbed Blaze3D in-game Homestead Field Guide covering Cat Care, Kittens & Tricks, Dogs, Hamsters, Kitchen,
 * Shopkeeping, Home & Needs, Breeds & Vet, Village & Seasons, and Operator Commands.
 */
public class HomesteadGuideScreen extends Screen {
	private static final int TAB_COUNT = 10;
	private static final int TABS_PER_ROW = 5;
	private static final int TAB_W = 57;
	private static final int PANEL_W = 310;
	private static final int PANEL_H = 232;
	private static final int CONTENT_TOP = 66;
	private static final int LINE_HEIGHT = 10;
	private static final String[] TAB_KEYS = {
			"screen.cozyhomestead.guide.tab.cat_care",
			"screen.cozyhomestead.guide.tab.kittens",
			"screen.cozyhomestead.guide.tab.dogs",
			"screen.cozyhomestead.guide.tab.hamsters",
			"screen.cozyhomestead.guide.tab.kitchen",
			"screen.cozyhomestead.guide.tab.shopkeeping",
			"screen.cozyhomestead.guide.tab.needs",
			"screen.cozyhomestead.guide.tab.breeds_vet",
			"screen.cozyhomestead.guide.tab.village",
			"screen.cozyhomestead.guide.tab.commands"
	};

	private static final List<List<String>> TAB_LINES = List.of(
			List.of(
					"REALISTIC CAT CARE",
					"- Happy, bonded cats bring you one small gift a day!",
					"- Pet Bowl: Kibble, Wet Food, Cooked Fish, Milk, Water.",
					"- Water Fountain: Endless fresh water for thirsty pets.",
					"- Fresh Fish Bonus: Hand-feed Cooked Cod/Salmon or",
					"  Herb-Basted Fish for extra Happiness & Affection!",
					"- Litter Box: Clean waste with a Brick or Iron Scoop;",
					"  refill with Clean Litter or Sand.",
					"- Scratching Post & Bed: Boosts happiness & home stay.",
					"  Sneak-click a bed (or use a Journal) to pick its cat.",
					"- Brush, Harness, Journal: Right-click a cat to use.",
					"- Toys: Wave a Feather Wand at a cat, or leave out a",
					"  Yarn Ball or Catnip Mouse for it to play with.",
					"- Inspect: Sneak-look for HUD, or use Pet Care Journal."
			),
			List.of(
					"KITTENS, TRICKS & COLLARS",
					"- Kittens: Two happy, healthy, well-fed cats can have",
					"  one. It takes after a parent, or is a surprise breed!",
					"- Good care makes kittens grow faster. They follow a",
					"  happy parent. Family Tree: in the Pet Care Journal.",
					"- Tricks: Sneak + give an Artisan Pet Treat, Cod or",
					"  Salmon, then sneak + Feather Wand to practice.",
					"  With no treats left the cat performs what it knows.",
					"- Tricks earn extra points at the Cat Show!",
					"- Collar: Use it on your cat. Name the collar on an",
					"  Anvil to name the cat. Sneak + Shears takes it off.",
					"- Find My Cats: Sneak + use the Journal in the air to",
					"  see where your collared cats are."
			),
			List.of(
					"DOGS & PETTING",
					"- Petting: Sneak + right-click a tame cat, dog or",
					"  hamster with an empty hand. They love it!",
					"- Dogs: Adopt one at the Pet Store, or tame a wolf",
					"  with Bones. Tame dogs have needs like cats.",
					"- Food & Water: Dogs share the Pet Bowl and Pet",
					"  Water Fountain. Or feed them meat or treats.",
					"- Fetch: Throw a Fetch Ball (Leather + String +",
					"  Wool). Your dog brings it back to you.",
					"- Walks: Lead a dog around to make it happy.",
					"- Brush dogs with the Pet Grooming Brush.",
					"- At night dogs sleep in a free Pet Bed nearby.",
					"- Inspect: Sneak-look, or use the Pet Care Journal."
			),
			List.of(
					"HAMSTERS & ENCLOSURES",
					"- Wild: Plains, Sunflower Plains, Flower Forests, Meadows.",
					"- 5 Coat Variants: Golden, Cream, Cinnamon, Panda, Frost.",
					"- Taming: Feed Hamster Seed Mix or Veggie Treats,",
					"  or adopt one at the Pet Store.",
					"- Carry Pouch: Right-click a hamster to scoop it up",
					"  with its name & stats. Use the pouch again to let it out.",
					"- Hamster Cage: Place pouch on cage to house your pal.",
					"  Add Bedding, Water & Seed Mix; new cages are empty.",
					"- Let Out: Sneak + right-click the cage, empty hand.",
					"- Bedtime: Tame hamsters sleep in a free cage with",
					"  bedding nearby and come out in the morning.",
					"- Hamster Wheel: Place beside a cage or in a playroom",
					"  so hamsters run for happiness & enclosure bond!",
					"- Hamster Tunnels join cages for daytime visits."
			),
			List.of(
					"ZERO-MINING KITCHEN, FISHING & HUNTING",
					"- Skillet: Craft from Brick, Copper, Iron, or Coin trade.",
					"- Cozy Stove: Right-click to light. Heats a Skillet on",
					"  top and bakes what you put into its oven:",
					"  * 2 Wheat + Herbs -> Herb Bread",
					"  * Wheat + Sugar + Dried Lavender -> Cookies",
					"  * Strawberry + Wheat + Egg -> Strawberry Pie",
					"- Skillet: Strawberry + Wheat + Egg -> Pancakes",
					"  * Cod/Salmon + Herbs + Tomato -> Herb-Basted Fish",
					"  * Rabbit/Mutton + Herbs + Veg -> Hunter's Stew",
					"  * Chicken + Dried Lavender + Tomato -> Glazed Poultry",
					"  * Beef/Pork + Herbs + Potato -> Campfire Herb Roast",
					"- Quality: Campfire or Smoker + Herbs -> Artisanal!"
			),
			List.of(
					"VILLAGER SHOPKEEPING & SURFACE TRADES",
					"- Daily Demand: One category sells for 25% more. See it",
					"  in the Stall, General Store & Shop Ledger.",
					"- Reputation: 40 sales = Village Favorite, 150 sales =",
					"  Homestead Emporium. Quicker customers, more tips.",
					"- Rain: Lavender Tea, soups & stews earn extra tips.",
					"- Market Stall: Stock meals, herbs, flowers, fish,",
					"  pelts, leather, rabbit hide & hunted meats for Coins!",
					"- Bonus Tips: Fishermen tip on fish; Leatherworkers on",
					"  pelts/leather; Butchers on meats & hearty stews.",
					"- Villager Coin Trades: Farmers, Fishermen, Toolsmiths",
					"  & Wandering Traders take Coins for seeds & tools.",
					"- Dusk Summary: Daily sales toast & chat report at dusk!"
			),
			List.of(
					"HOME, NEEDS & SHOPKEEPERS",
					"- Needs & Wallet: Centered above Health and Hunger.",
					"  Empty needs only cause mild debuffs, never damage.",
					"- Thirst: Water Bottles, Milk, Tea, Soups, or a Sink.",
					"- Bathroom: Sit on a Toilet. Hygiene: Bathtub or a swim.",
					"- New Worlds: Start at a Starter Cottage in a village with",
					"  a General Store, Pet Store & Vet Clinic.",
					"- Shop Counter + jobless villager = a shop anywhere.",
					"- Wallet: Holds your Coins. Withdraw 1, 8 or 64 in any",
					"  shop screen to trade with ordinary villagers.",
					"- Cozy Home: 4+ furniture or decor blocks nearby slow",
					"  your needs and bring short Regeneration & Luck.",
					"- Dye sofas, rugs, curtains & cat beds. Click curtains,",
					"  clocks & Photo Frames to use them."
			),
			List.of(
					"CAT BREEDS, STRAYS & VET CLINIC",
					"- Adoption Counter: Employs a Cat Breeder selling 16",
					"  breeds. Track them in Pet Care Journal > Cat Breeds.",
					"- Strays: Appear near villages & dirt paths. Feed cat",
					"  food or fish a few times to rescue one.",
					"- Illness: Rare, from neglect or getting wet in the rain.",
					"  Cats run for cover, so give them a roof nearby.",
					"  * Cold (sneezing) -> Cat Cold Drops",
					"  * Tummy Ache (purple swirls) -> Tummy Tonic",
					"  * Low Energy (slow, pale flecks) -> Vitamin Paste",
					"- Pet First-Aid Kit: Craftable, cures any illness.",
					"- Vet Clinic Counter: Employs a Veterinarian who sells",
					"  medicine & treats nearby sick cats for 10 Coins each."
			),
			List.of(
					"VILLAGE, FRIENDS & SEASONS",
					"- Friends: Sneak + right-click a villager. Give one",
					"  gift a day and bring what they ask for, for Coins.",
					"  Friends tip more at your stall. Best friends bring",
					"  you presents. Each has one favorite thing!",
					"- Notice Board: Events, season, demand & friends.",
					"- Week: Day 3 Fishing Contest, day 5 Market Day,",
					"  day 7 Cat Show. Enter at a Notice Board before dusk.",
					"- Seasons last 7 days. Strawberries love spring,",
					"  tomatoes summer, herbs autumn. In winter crops grow",
					"  slowly outdoors: give them a roof.",
					"- In season: flowers, fish, hunted goods, then meals",
					"  earn an extra tip. A Seasonal Wreath changes too."
			),
			List.of(
					"ADVANCEMENTS & DEBUG COMMANDS",
					"- Open Advancements (L) -> Cozy Homestead Life tab",
					"  for 20 milestones across 6 gameplay branches.",
					"/cozyhomestead wallet withdraw <amount>: Get Coins.",
					"Operator Commands: /cozyhomestead debug ...",
					"- starter_kit: Blocks, tools, seeds, coins to test.",
					"- hungry_cats: Lowers needs. spawn_stray: Stray cat.",
					"- make_cat_sick [cold|tummy_ache|low_energy]",
					"- set_needs <all> or <thirst> <bathroom> <hygiene>",
					"- trigger_dusk_summary: Sample sales toast.",
					"- economy_status / rotate_demand: Daily demand & tier.",
					"- set_season / start_event / reload_config",
					"- grant_advancements / revoke_advancements"
			)
	);

	private int activeTab;

	public HomesteadGuideScreen(int initialTab) {
		super(Component.translatable("screen.cozyhomestead.guide.title"));
		this.activeTab = Math.max(0, Math.min(TAB_COUNT - 1, initialTab));
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;

		for (int i = 0; i < TAB_COUNT; i++) {
			final int index = i;
			addRenderableWidget(Button.builder(Component.translatable(TAB_KEYS[i]), btn -> this.activeTab = index)
					.bounds(tabX(left, i), tabY(top, i), TAB_W, 18)
					.build());
		}

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + (PANEL_W - 80) / 2, top + PANEL_H - 24, 80, 18)
				.build());
	}

	private static int tabX(int left, int index) {
		return left + 8 + index % TABS_PER_ROW * (TAB_W + 2);
	}

	private static int tabY(int top, int index) {
		return top + 20 + index / TABS_PER_ROW * 21;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;

		// Cozy oak frame + warm parchment interior
		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF02B2017);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFE2B778);
		graphics.fill(left + 8, top + CONTENT_TOP - 4, left + PANEL_W - 8, top + PANEL_H - 27, 0xFF382B20);
		graphics.outline(left + 8, top + CONTENT_TOP - 4, PANEL_W - 16, PANEL_H - CONTENT_TOP - 23, 0xFF7A5B3E);

		// Title + active tab indicator strip
		graphics.text(this.font, this.title, left + 10, top + 7, 0xFFFFE9C6, true);
		int highlightX = tabX(left, activeTab);
		int highlightY = tabY(top, activeTab) + 18;
		graphics.fill(highlightX, highlightY, highlightX + TAB_W, highlightY + 2, 0xFFF2C84B);

		// Tab content lines
		List<String> lines = TAB_LINES.get(activeTab);
		for (int i = 0; i < lines.size(); i++) {
			int color = (i == 0) ? 0xFFF5CF6B : 0xFFEFE4D6;
			graphics.text(this.font, lines.get(i), left + 14, top + CONTENT_TOP + i * LINE_HEIGHT, color, i == 0);
		}

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
