# Modrinth Listing — Cozy Homestead Life

## Summary (One-Liner)
Zero-mining slice-of-life Fabric mod for Minecraft 26.2: realistic cat & hamster care, fishing & hunting skillet cooking with quality tiers, villager shopkeeping, custom advancements, and an in-game Field Guide.

## Metadata
- **Project Slug**: `cozy-homestead-life`
- **License**: `LGPL-3.0-only`
- **Loader**: `Fabric`
- **Minecraft Version**: `26.2`
- **Side Compatibility**: `Client & Server required`
- **Categories / Tags**: `Decoration`, `Food`, `Mobs`, `Economy`, `Social`, `Equipment`
- **Required Dependency**:
  - `Fabric API` (`fabric-api`, 26.2 compatible)

## Project Description

**Cozy Homestead Life** brings warm, grounded slice-of-life routines to your Minecraft 26.2 world—combining hands-on pet care, zero-mining surface homesteading, fishing & hunting skillet cooking, and a bustling neighborhood shop.

### Zero-Mining Surface Progression
Live comfortably above ground from day one without cave grinding:
- Craft every station and tool—including the **Cast-Iron Skillet**, **Litter Scoop**, **Tip Jar & Register**, **Shop Sign**, and **Shop Ledger**—using surface materials (riverbank brick, copper, wood, glass, string, ink, or **Homestead Coins**) alongside classic ore recipes.
- Trade **Homestead Coins** directly with **Farmers**, **Fishermen**, **Toolsmiths**, and **Wandering Traders** via native Minecraft 26.2 villager trades for seeds, flowers, fishing rods, skillets, and iron ingots.

### Realistic Cat Care
Keep your feline companions healthy and happy with persisted **Hunger**, **Happiness**, **Cleanliness**, and **Affection** stats:
- Fill **Cat Bowls** with Dry Kibble, Wet Food, Artisan Treats, Cooked Fish, or Milk—hungry cats automatically seek out their bowls.
- Hand-feed fresh **Cooked Cod**, **Cooked Salmon**, or **Herb-Basted Fish** for an extra Happiness & Affection bonus.
- Maintain **Litter Boxes** with a **Litter Scoop** and fresh litter, and place **Scratching Posts** & **Cozy Cat Beds** to boost happiness.
- Groom cats with a **Cat Brush**, clip on a **Cozy Cat Harness** for affection-building walks that grant a nearby cozy buff, and check stats anytime via the sneaking HUD or **Pet Care Journal**.

### Adorable Tameable Hamsters
- Befriend **Hamsters** across 5 detailed 64x32 coat variants (*Golden, Cream, Cinnamon, Panda, Frost*) using Seed Mix and Veggie Treats.
- Build an interactive sculpted **Hamster Cage** stocked with bedding, water, and food, and attach a spinning **Hamster Wheel** for daily exercise.
- Safely transport named hamsters anywhere using the state-preserving **Carry Pouch** (with a live peeking-hamster icon when occupied).

### Fishing, Hunting & Cast-Iron Skillet Cooking
- Grow lush 8-stage **Tomatoes**, **Strawberries**, and **Culinary Herbs**, plus **Lavender** and **Cozy Sunflowers**.
- Cook **12 JSON-driven skillet recipes** over a campfire, smoker, or furnace—watching ingredients physically sizzle in 3D inside the pan with animated bubbling broth and rising steam until the finished dish is plated!
- Menu includes *Tomato Basil Soup*, *Homestead Stew*, *Strawberry Pastry*, *Lavender Herbal Tea*, *Artisan Pet Treats*, *Herb-Basted Fish*, *Woodland Hunter's Stew*, *Lavender-Glazed Poultry*, and *Campfire Herb Roast*.
- Earn **Normal**, **Cozy**, and **Artisanal** quality tiers (with corner badge icons) that boost both consumption buffs and villager shop sale prices.

### Player-Run Villager Shopkeeping
- Stock a **Market Stall** with flowers, fresh produce, pastries, skillet meals, pet goods, fresh fish, pelts, leather, and hunted meats, and customize per-slot prices.
- Flip your **Shop Sign** to **OPEN** during daytime hours—nearby villagers browse your counter, buy items they love with floating particles, leave profession-specific bonus tips (*Fishermen* on fish, *Leatherworkers* on leather/pelts, *Butchers* on meats), and deposit **Homestead Coins** into your **Tip Jar & Register**.
- Exchange Homestead Coins with Emeralds anytime and receive a **Daily Sales Summary** toast & chat report at dusk.

### Custom Advancements & In-Game Homestead Field Guide
- Track **13 custom advancements** under the **Cozy Homestead Life** tab (`L`) spanning Cat Care, Hamsters, Kitchen, and Shopkeeping.
- Craft the **Homestead Field Guide** (`Book + Wheat Seeds`) to browse a 5-tab Blaze3D reference covering every block, recipe, villager trade, and command right inside Minecraft.

---

## Pre-Upload Checklist
- [ ] Run `./gradlew runDatagen --no-configuration-cache` followed by `./gradlew build --no-configuration-cache` cleanly.
- [ ] Run `./scripts/verify-release.ps1` and confirm 0 errors.
- [ ] Upload `./build/libs/cozyhomestead-0.2.0.jar` (not `-sources.jar`).
- [ ] Set **Fabric API** as a required dependency on Modrinth under `LGPL-3.0-only`.
- [ ] Attach screenshots of Cat Care, Hamster Cage/Wheel, Live 3D Skillet Cooking, Herb Garden, and Villager Shopkeeping.
