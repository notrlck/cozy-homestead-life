# Modrinth Listing Draft — Cozy Homestead Life

## Summary (One-Liner)
Realistic slice-of-life pet care for cats & hamsters, cozy crops and skillet cooking with quality tiers, and player-run villager shopkeeping for Minecraft 26.2.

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

**Cozy Homestead Life** brings warm, grounded slice-of-life routines to your Minecraft 26.2 world—combining hands-on pet care, garden-to-skillet cooking, and a bustling neighborhood shop.

### Realistic Cat Care
Keep your feline companions healthy and happy with persisted **Hunger**, **Happiness**, **Cleanliness**, and **Affection** stats:
- Fill **Cat Bowls** with Dry Kibble, Wet Food, Artisan Treats, or Milk—hungry cats automatically seek out their bowls.
- Maintain **Litter Boxes** with a **Litter Scoop** and fresh litter as waste accumulates.
- Place **Scratching Posts** and **Cozy Cat Beds** to boost happiness and keep cats close to home.
- Groom cats with a **Cat Brush**, clip on a **Cozy Cat Harness** for affection-building walks that grant a nearby cozy buff, and check stats anytime via the sneaking HUD or **Pet Care Journal**.

### Adorable Tameable Hamsters
- Befriend **Hamsters** across 5 coat variants (*Golden, Cream, Cinnamon, Panda, Frost*) using Seed Mix and Veggie Treats.
- Build an interactive **Hamster Cage** stocked with bedding, water, and food, and attach a spinning **Hamster Wheel** for daily exercise.
- Safely transport named hamsters anywhere using the state-preserving **Carry Pouch**.

### Cozy Farming & Cast-Iron Skillet Cooking
- Grow **Tomatoes**, **Strawberries**, **Culinary Herbs**, **Lavender**, and **Cozy Sunflowers**.
- Cook JSON-driven recipes—*Tomato Basil Soup*, *Homestead Stew*, *Strawberry Pastry*, *Lavender Herbal Tea*, and *Artisan Pet Treats*—on a **Cast-Iron Skillet** over a campfire, smoker, or furnace.
- Earn **Normal**, **Cozy**, and **Artisanal** quality tiers that boost both consumption buffs and villager shop sale prices.

### Player-Run Villager Shopkeeping
- Stock a **Market Stall** with flowers, fresh produce, pastries, meals, and pet goods, and customize per-slot prices.
- Flip your **Shop Sign** to **OPEN** during daytime hours—nearby villagers walk over, browse your counter, buy items they love with floating particle effects, and deposit **Homestead Coins** (and tips!) into your **Tip Jar & Register**.
- Exchange Homestead Coins with Emeralds anytime and receive a **Daily Sales Summary** toast & chat report at dusk.

---

## Pre-Upload Checklist
- [ ] Run `./gradlew runDatagen` followed by `./gradlew build` cleanly.
- [ ] Upload `./build/libs/cozyhomestead-0.1.0.jar` (not `-sources.jar`).
- [ ] Set **Fabric API** as a required dependency on Modrinth.
- [ ] Attach screenshots of Cat Care, Hamster Cage/Wheel, Skillet Cooking, and Villager Shopkeeping.
