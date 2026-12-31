# Cozy Homestead Life (`cozyhomestead`)

A slice-of-life Fabric mod for **Minecraft Java Edition 26.2** focused on realistic pet care (cats & hamsters), cozy crops and cast-iron skillet cooking, and player-run villager shopkeeping.

## Features

### 1. Realistic Cat Care (`pet/cat`)
- **Persisted & Synced Per-Cat Needs**: Tracks `hunger`, `happiness`, `cleanliness`, `affection`, and `walk_cooldown` using Fabric Data Attachments (`cozyhomestead:cat_care`).
- **Interactive Stations**:
  - **Cat Bowl**: Fill with Dry Kibble, Wet Cat Food, Artisan Pet Treats, or a Milk Bucket. Hungry cats automatically pathfind to nearby bowls to eat.
  - **Cat Litter Box**: Cats use clean litter boxes to stay clean; waste accumulates over time and can be cleaned with a **Litter Scoop** and refilled with **Clean Litter** or sand.
  - **Cat Scratching Post & Cozy Cat Bed**: Cats visit nearby furniture to restore happiness and stay closer to home.
- **Care Tools & Inspection**:
  - **Cat Grooming Brush**: Restores cleanliness, happiness, and builds affection.
  - **Cozy Cat Harness**: Clips a walking leash onto a cat; walking builds affection and grants nearby players a cozy Regeneration + Luck buff.
  - **Sneak HUD & Pet Care Journal**: Sneak while looking at a cat or hamster for a compact Blaze3D care overlay, or use the **Pet Care Journal** to open the full pet profile screen.

### 2. Hamsters (`pet/hamster`)
- **Tameable Hamster Entity**: Features 5 coat variants (`golden`, `cream`, `cinnamon`, `panda`, `frost`) plus `hunger`, `happiness`, and `enclosure_bond`. Tame and feed with **Hamster Seed Mix** or **Veggie Treats**.
- **Hamster Cage**: Interactive block-entity enclosure with bedding, water bottle, and food dish. Stores a housed hamster with live periodic care ticks.
- **Hamster Wheel**: Spinning exercise wheel sought out by free-roaming hamsters and passively used when placed beside an occupied cage.
- **Hamster Carry Pouch**: Right-click a hamster to scoop it into a pouch (preserving custom name, coat variant, and stats via DataComponent), deposit it into a cage, or release it anywhere.

### 3. Farming, Crops & Skillet Cooking (`farming`, `cooking`)
- **Cozy Crops & Flowers**: Tomatoes, Strawberries, Culinary Herbs, Lavender, and Cozy Sunflowers, complete with datagen loot tables, crop/item models, tags, and `CompostableRegistry` entries.
- **Cast-Iron Skillet**: Place over a heat source (Campfire, Soul Campfire, Lit Furnace, Lit Smoker, or Magma Block) and add 1–3 ingredients for JSON-driven recipes:
  - *Tomato Basil Soup*, *Homestead Stew*, *Strawberry Pastry*, *Lavender Herbal Tea*, and *Artisan Pet Treats*.
- **Food Quality Tiers**: Meals receive a `FoodQuality` DataComponent (`Normal`, `Cozy`, or `Artisanal`) influenced by cozy heat sources and aromatic herbs/lavender, scaling both consumption buffs and villager stall sale prices.

### 4. Villager Shopkeeping (`shop`)
- **Market Stall**: 4 display slots with customizable per-slot coin prices (sneak-click or use the **Shopkeeper's Ledger** to open the Blaze3D pricing screen).
- **Shop Open/Closed Sign**: Toggles open/closed state for all Market Stalls within an 8-block radius.
- **Tip Jar & Register**: Automatically collects **Homestead Coins** and quality tips from nearby stalls and exchanges **1 Emerald ↔ 8 Homestead Coins**.
- **Daytime Villager Customers**: Nearby adult villagers detect open stalls during daytime hours, walk over, browse stocked goods matching their preferences, purchase fairly priced items with floating particle feedback, and deposit payment.
- **Daily Sales Summary**: Sends a dusk toast and chat report summarizing items sold, coins earned, and featured item.

---

## Requirements & Toolchain (Minecraft 26.2)

- **Minecraft**: `26.2` (unobfuscated Mojang mappings)
- **Java**: `25`
- **Fabric Loader**: `>=0.19.0` (built & tested against `0.20.1`)
- **Fabric API**: `>=0.161.0` (`0.161.2+26.2`)
- **Fabric Loom**: `1.20-SNAPSHOT` (`net.fabricmc.fabric-loom`)
- **Gradle**: `9.9.4` via `./gradlew`

### Notes on Verified 26.2 APIs
- **Toolchain**: Minecraft 26.2 unobfuscated builds require **Java 25**, **Fabric Loom 1.20.x** (`net.fabricmc.fabric-loom`), **Gradle 9.9.4**, and **Fabric Loader 0.20.1** (older Loom 1.17 / Gradle 9.5.1 builds do not support 26.2's unobfuscated format). `fabric.mod.json` declares `fabricloader >=0.19.0` for broad compatibility.
- **Separated IDs & Datagen**: Block/Item registration and tag providers follow Mojang 26.2's separated `HomesteadBlockIds`, `HomesteadBlockItemIds` (`net.minecraft.references.BlockItemId`), and `HomesteadItemIds` pattern with `FabricTagsProvider.builder(TagKey)` instead of removed `valueLookupBuilder` APIs.
- **Serialization**: BlockEntities and Entities use 26.2's `ValueInput` / `ValueOutput` APIs, and `RecipeSerializer` is a record taking `(MapCodec, StreamCodec)`.
- **Rendering & UI**: All overlays and screens route strictly through Blaze3D (`GuiGraphicsExtractor`, `HudElementRegistry`, `Minecraft.getInstance().gui.toastManager()`), with zero raw OpenGL calls.

---

## Building from Source

```bash
# Regenerate data & assets (loot tables, tags, recipes, models, en_us lang)
./gradlew runDatagen

# Compile and package the slim release JAR into ./build/libs/
./gradlew build

# Launch the development Minecraft client
./gradlew runClient
```

The release JAR is written to `./build/libs/cozyhomestead-0.1.0.jar` and contains no bundled dependencies.

---

## Testing in Prism Launcher

1. **Create a fresh instance** in Prism Launcher targeting **Minecraft 26.2** with **Fabric Loader** matching `gradle.properties` (`0.20.1`) and **Java 25**.
2. **Install Fabric API** (`0.161.2+26.2` or newer for 26.2) into the instance's Mods tab.
3. **Deploy the built JAR** into your instance's `mods/` folder (replacing any older `cozyhomestead-*.jar`):
   - **Via Gradle**:
     ```bash
     PRISM_MODS_DIR="/path/to/prism-instance/minecraft/mods" ./gradlew deployToPrism
     ```
   - **Via helper script**:
     - PowerShell: `$env:PRISM_MODS_DIR = "<prism-instance>/minecraft/mods"; ./scripts/deploy-prism.ps1`
     - Bash: `PRISM_MODS_DIR="<prism-instance>/minecraft/mods" ./scripts/deploy-prism.sh`
   - **Manual**: Copy `./build/libs/cozyhomestead-0.1.0.jar` into `<prism-instance>/minecraft/mods/`.
4. **Verify Load**: Launch the instance, confirm **Cozy Homestead Life** appears in the Mods list (or check `latest.log` for `Cozy Homestead Life initialized for Minecraft 26.2`).
5. **Smoke-Test Checklist** (operators can run `/cozyhomestead debug starter_kit` for quick supplies):
   - **Cat Care**: Spawn & tame a cat, place a **Cat Bowl** (fill with Dry Kibble), **Litter Box**, and **Scratching Post**. Run `/cozyhomestead debug hungry_cats`, watch the cat pathfind and eat, brush it with the **Cat Brush**, clip the **Cat Harness** to walk it, and sneak-look or use the **Pet Care Journal** to view stats.
   - **Hamsters**: Spawn a **Hamster**, tame with **Hamster Seed Mix**, scoop it into a **Carry Pouch**, place it into a **Hamster Cage** beside a **Hamster Wheel**, and verify stats persist when retrieved.
   - **Farming & Cooking**: Plant **Tomato / Strawberry / Herb Seeds**, place a **Cast-Iron Skillet** over a lit **Campfire**, add Tomato + Culinary Herbs + Bowl, wait for it to cook, and inspect the resulting meal's **Food Quality** tier.
   - **Shopkeeping**: Place a **Market Stall**, **Tip Jar & Register**, and **Shop Sign** near a village during daytime. Stock the stall with cooked meals or flowers, flip the **Shop Sign** to **OPEN**, watch a villager walk over and buy an item, withdraw coins from the register, and test the dusk report via `/cozyhomestead debug trigger_dusk_summary`.

### Debug Commands
Operator-only commands (requires GameMaster / permission level 2+):
- `/cozyhomestead debug starter_kit` — Grants a smoke-test kit covering all four systems.
- `/cozyhomestead debug hungry_cats` — Lowers nearby cats' care needs so AI pathfinding triggers immediately.
- `/cozyhomestead debug trigger_dusk_summary` — Sends a sample Daily Sales Summary toast and chat report.

These commands are gated behind operator permissions and are safe to keep in release builds (or remove `HomesteadCommands.initialize()` in `CozyHomesteadMod` prior to publishing if desired).

---

## Publishing to Modrinth (Minotaur)

This project is configured with the [Modrinth Minotaur](https://github.com/modrinth/minotaur) Gradle plugin (`com.modrinth.minotaur`) targeting project slug `cozy-homestead-life` (`fabric`, Minecraft `26.2`, required dependency `fabric-api`).

### 1. Configure `MODRINTH_TOKEN` (choose one)

- **Option A — Windows User environment variable (recommended):**
  Run this once in PowerShell (replace `mrp_your_token_here` with your Modrinth personal access token, then open a new terminal):
  ```powershell
  [Environment]::SetEnvironmentVariable("MODRINTH_TOKEN", "mrp_your_token_here", "User")
  ```
- **Option B — Gitignored local file:**
  Copy `local.properties.example` to `local.properties` (or create `.env.local`) in the repository root and set:
  ```properties
  MODRINTH_TOKEN=mrp_your_token_here
  ```
  Both `local.properties` and `.env.local` are listed in `.gitignore` and will never be committed.

### 2. Publish & Sync Description (Windows)

```powershell
# Upload the built JAR from ./build/libs/ as an alpha release to Modrinth
.\gradlew.bat modrinth --no-configuration-cache

# Sync the Modrinth project page body from MODRINTH.md
.\gradlew.bat modrinthSyncBody --no-configuration-cache
```

---

## License

Licensed under the **GNU Lesser General Public License v3.0 only (`LGPL-3.0-only`)**. See [LICENSE](./LICENSE) and [COPYING](./COPYING) for the full license texts.
