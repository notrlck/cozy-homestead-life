# Changelog

All notable changes to **Cozy Homestead Life** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0] - 2026-12-28

### Added
- **Project & 26.2 Foundation**: Fabric 26.2 project setup with separated `BlockIds`, `BlockItemIds`, and `ItemIds`, custom DataComponents (`hamster_state`, `food_quality`), Fabric Data Attachments (`cat_care`, `shop_ledger`), networking payloads, and full datagen providers.
- **Realistic Cat Care**: Per-cat persisted/synced needs (`hunger`, `happiness`, `cleanliness`, `affection`, `walk_cooldown`), Cat Bowl, Litter Box, Scratching Post, Cat Bed, Cat Brush, Cozy Cat Harness walking buff, Pet Care Journal screen, sneaking HUD overlay, and cat AI goals.
- **Hamsters**: Tameable Hamster entity with 5 coat variants, Hamster Cage with bedding/water/food supplies, spinning Hamster Wheel, Seed Mix & Veggie Treats, and state-preserving Carry Pouch.
- **Farming & Cooking**: Tomatoes, Strawberries, Culinary Herbs, Lavender, Cozy Sunflowers, composting entries, Cast-Iron Skillet station with 5 JSON cooking recipes, and Normal/Cozy/Artisanal food quality tiers.
- **Villager Shopkeeping**: Market Stall with Blaze3D pricing UI, Tip Jar & Register with Emerald ↔ Homestead Coin conversion, Shop Open/Closed Sign, daytime villager customer browsing & purchasing AI, and dusk Daily Sales Summary toast/chat report.
- **Testing & Release Tooling**: Operator-gated `/cozyhomestead debug` commands, Prism Launcher deployment task/scripts, and LGPL-3.0-only licensing.
