# Changelog

All notable changes to **Cozy Homestead Life** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
