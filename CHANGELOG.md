# Changelog

All notable changes to **Cozy Homestead Life** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.3.0-beta] - 2027-01-02

### Added
- **Villager Friendships**: Sneak and right-click a villager to get to know them. Give one gift a day, bring what they ask for in return for coins, and discover their favorite item. Friends tip more at your Market Stall, and best friends give presents.
- **Seasons**: Spring, summer, autumn, and winter last 7 days each. Strawberries, tomatoes, and herbs grow faster in their favorite season, and crops under open sky grow slowly in winter. Each season has goods that earn an extra tip. Cats get thirstier in summer and prefer their beds in winter.
- **Village Events**: A Fishing Contest on day 3, a Market Day on day 5, and a Cat Show on day 7 of each week, with coin prizes. The new Notice Board shows the week, the demand, and your friends nearby, and takes contest entries.
- **Kittens and Family**: Kittens take after a parent or surprise with another breed, grow faster with good care, and follow a happy parent. The Pet Care Journal shows the family tree.
- **Dogs**: Adopt one of nine coats at the Pet Store or tame a wolf. Dogs have needs like cats, share the Pet Bowl and Pet Water Fountain, fetch the new Fetch Ball, enjoy walks on a Lead, and sleep in a free Pet Bed at night.
- **Hamster adoption**: The Pet Store has a Hamsters tab with all five colors.
- **Petting**: Sneak and right-click a tame cat, dog, or hamster with an empty hand.
- **Cat Tricks**: Teach Sit Pretty, Spin, High Five, and Roll Over with treats and a Feather Wand. Tricks earn points at the Cat Show.
- **Cat Collar**: Names a cat and adds it to the Find My Cats list in the Pet Care Journal.
- **Hamster Tunnel**: Connects cages, so hamsters visit each other during the day. You can watch them walk through the tubes.
- **Baking and Breakfast**: The Cozy Stove bakes Herb Bread, Lavender Cookies, and Strawberry Pie. The skillet makes Fluffy Pancakes, Garden Omelette, and Berry Oatmeal.
- **Photo Frame and Seasonal Wreath**: The frame takes a picture of one of your pets nearby. The wreath changes with the season.
- **Colors**: Dye sofas, rugs, curtains, and cat beds in sage, rose, sky, or lavender.
- **Crafting recipes** for all furniture and decor.
- **Tip Register screen** with the history of your last 40 sales.
- **Settings file** `config/cozyhomestead.json` for the speed of needs, cat illness, the Cozy Home aura, season length, and village events. `/cozyhomestead debug reload_config` reads it again.
- **Debug Commands**: `set_season`, `start_event`, and `reload_config`.
- Three advancements, *Good Neighbors*, *Blue Ribbon*, and *Good Dog!*
- In-game tests: `./scripts/run-gametests.sh`.

### Changed
- **Two-story Starter Cottage**: Living room, kitchen, and bathroom downstairs; landing with a reading nook, bedroom, and pet room upstairs. Layered walls, roofs, and floors use materials that match each village type. Only villages in newly generated chunks get it.
- **Villages on gentle terrain**: The five village types no longer generate on steep hillsides or in lakes, so villages are rarer but easy to walk through. New worlds start in the village on the gentlest terrain of those near spawn. Worlds with the Amplified type keep their villages.
- Cat Bowl, Cozy Cat Bed, Cat Water Fountain, Cat Brush, and Wet Cat Food are now called Pet Bowl, Cozy Pet Bed, Pet Water Fountain, Pet Grooming Brush, and Wet Pet Food.
- Curtains open and close, whole rows at once. The Wall Clock shows the time.
- Market Stall sales made while their owner is offline are added to the owner's ledger at the next login.
- Players who join a world without a Starter Cottage get a Field Guide too.
- The Field Guide has 10 tabs.

### Fixed
- Breaking a Market Stall, Tip Register, or Cast-Iron Skillet no longer loses its contents.
- Villagers no longer get stuck outside the Starter Cottage. They do not claim beds or workplaces in it or look for a way through its door, and customers only walk to a Market Stall they can reach.
- Shopkeepers, Cat Breeders, and Veterinarians of newly generated villages no longer lose their job.
- A desert village on a cramped spot could get only one of its four houses. It now always uses the best layout found, with the Starter Cottage first. In rare cases one shop is still missing.

## [0.2.1] - 2027-01-02

### Added
- **Village Shops**: Newly generated villages get a General Store, a Pet Store, and a Vet Clinic, each run by its own villager (Shopkeeper, Cat Breeder, Veterinarian). Every item of the mod can be bought, and almost any item can be sold for Homestead Coins. Shop counters are craftable and employ a nearby jobless villager anywhere.
- **Starter Cottage**: New worlds start inside a furnished cottage in a village, with supplies in a chest and a Field Guide. Villagers leave the cottage to the player.
- **Wallet**: Coins are kept in a persistent Wallet shown in the HUD. Every shop screen has buttons to withdraw 1, 8, or 64 coins for trades with ordinary villagers; `/cozyhomestead wallet withdraw <amount>` does the same.
- **Player Needs**: Thirst, Bathroom, and Hygiene, shown centered above Health and Hunger. An empty need only causes a mild debuff, never damage.
- **Home Furniture**: Cozy Chair, Sofa, Dining Table, Rug, Lamp, Kitchen Sink, Bathtub, a Toilet to sit on, and the Cozy Stove, a heat source for the skillet that can be switched on and off.
- **Home Decor**: Cozy Bookshelf, Potted Plant, Window Curtains, Wall Clock, and Doormat, sold at the General Store.
- **Cozy Home Aura**: With 4 or more furniture or decor blocks nearby, needs drain at half speed and a short Regeneration and Luck buff arrives now and then, twice as often while sitting or sleeping. A small house icon beside the needs bar shows when it is active.
- **Cat Breeds, Strays, and Vet Care**: 16 breeds to adopt and collect, stray cats to rescue, thirst and bathroom needs for cats, three gentle illnesses with matching medicine, a Pet First-Aid Kit, a Cat Water Fountain, and cat toys. Cats now visibly eat, drink, scratch, dig, play, and sleep.
- **Pet Bonds**: The Pet Care Journal and the sneak HUD show the day a cat or hamster joined the family and how many days you have been together. Happy, bonded cats bring their owner one small gift a day.
- **Assigned Cat Beds**: Sneak-click a Cat Bed, or use a Pet Care Journal on it, to choose which cat it belongs to.
- **Daily Demand**: Each day one category (Fish, Hunted Goods, Kitchen Meals, Herbs & Flowers, or Pet Goods) earns 25% more coins, both at your Market Stall and at the General Store. The stall, the store, and the Shop Ledger show the category of the day.
- **Stall Reputation**: Lifetime sales raise a stall from Neighborhood Stall to Village Favorite (40 sales) and Homestead Emporium (150 sales). Customers return sooner and tip more often.
- **Rainy Days**: Cats run for shelter and stay dry while it rains, but still follow an owner who leaves. Lavender Herbal Tea, soups, and stews are in demand at the Market Stall and earn an extra tip.
- **Natural Worldgen**: Wild hamsters in plains, sunflower plains, flower forests, and meadows. Lavender patches in plains, meadows, and flower forests; Cozy Sunflower patches in plains and sunflower plains. Only newly generated chunks are affected by the flower patches.
- **Debug Commands**: `/cozyhomestead debug economy_status` and `/cozyhomestead debug rotate_demand`.

### Changed
- Cats left out in the rain catch a cold slightly more often, and more so in a thunderstorm.
- Furniture outlines now turn with the block.
- The Field Guide has 7 tabs and covers all of the above.

### Fixed
- Shop buttons now refresh when the Wallet balance changes.
- Some desert villages were generated without one of the shops or the Starter Cottage.

## [0.2.0] - 2027-01-01

### Added
- **Zero-Mining Progression**: Surface-friendly alternatives (riverbank brick, copper, wood, glass, string, ink, and Homestead Coins) for all iron/gold-gated recipes (`litter_scoop`, `cooking_skillet`, `tip_register`, `shop_sign`, `shop_ledger`), a shapeless `culinary_herbs -> 2x herb_seeds` recipe, and 10 native Minecraft 26.2 data-driven Homestead Coin villager trades for Farmers, Fishermen, Toolsmiths, and Wandering Traders.
- **Fishing & Hunting Kitchen**: 4 new cooked meals (*Herb-Basted Fish*, *Woodland Hunter's Stew*, *Lavender-Glazed Poultry*, and *Campfire Herb Roast*) bringing the Cast-Iron Skillet to 12 total JSON cooking recipes, complete with a live 3D skillet contents renderer (displaying sizzling ingredients and plated finished dishes), a 4-frame animated simmer texture, cozy steam/ember/herb particles, and Normal/Cozy/Artisanal quality badges.
- **Cat Care & Shopkeeping Expansion**: Hand-feeding tamed cats fresh Cooked Cod, Cooked Salmon, or Herb-Basted Fish now grants extra Happiness & Affection bonuses (and cooked fish can also fill Cat Bowls). Market Stalls now support fish, pelts, leather, rabbit hides/feet, and hunted meats with balanced Homestead Coin pricing plus profession-specific bonus tips from Fishermen, Leatherworkers, and Butchers.
- **Visual Overhaul, Advancements & Field Guide**: 64x32 UV-mapped coat textures for all 5 hamster variants, sculpted 3D station models and directional Cast-Iron Skillet, botanical 8-stage textures for herbs, tomatoes, and strawberries, 13 custom advancements across 4 gameplay branches, a 5-tab Blaze3D **Homestead Field Guide** (`homestead_guide`), operator `/cozyhomestead debug grant_advancements` & `revoke_advancements` commands, and automated JAR/datapack verification via `./scripts/verify-release.ps1`.

## [0.1.0] - 2026-12-28

### Added
- **Project & 26.2 Foundation**: Fabric 26.2 project setup with separated `BlockIds`, `BlockItemIds`, and `ItemIds`, custom DataComponents (`hamster_state`, `food_quality`), Fabric Data Attachments (`cat_care`, `shop_ledger`), networking payloads, and full datagen providers.
- **Realistic Cat Care**: Per-cat persisted/synced needs (`hunger`, `happiness`, `cleanliness`, `affection`, `walk_cooldown`), Cat Bowl, Litter Box, Scratching Post, Cat Bed, Cat Brush, Cozy Cat Harness walking buff, Pet Care Journal screen, sneaking HUD overlay, and cat AI goals.
- **Hamsters**: Tameable Hamster entity with 5 coat variants, Hamster Cage with bedding/water/food supplies, spinning Hamster Wheel, Seed Mix & Veggie Treats, and state-preserving Carry Pouch.
- **Farming & Cooking**: Tomatoes, Strawberries, Culinary Herbs, Lavender, Cozy Sunflowers, composting entries, Cast-Iron Skillet station with 5 JSON cooking recipes, and Normal/Cozy/Artisanal food quality tiers.
- **Villager Shopkeeping**: Market Stall with Blaze3D pricing UI, Tip Jar & Register with Emerald ↔ Homestead Coin conversion, Shop Open/Closed Sign, daytime villager customer browsing & purchasing AI, and dusk Daily Sales Summary toast/chat report.
- **Testing & Release Tooling**: Operator-gated `/cozyhomestead debug` commands, Prism Launcher deployment task/scripts, and LGPL-3.0-only licensing.
