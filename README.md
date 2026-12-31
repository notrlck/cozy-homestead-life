# Cozy Homestead Life (`cozyhomestead`)

A slice-of-life Fabric mod for **Minecraft Java Edition 26.2** focused on realistic pet care for cats and hamsters, cozy crops and cast-iron skillet cooking with food quality tiers, and player-run villager shopkeeping.

- **Modrinth:** https://modrinth.com/mod/cozy-homestead-life
- **License:** `LGPL-3.0-only` ([LICENSE](./LICENSE), [COPYING](./COPYING))

---

## Requirements

- **Minecraft:** `26.2`
- **Fabric Loader:** `>=0.19.0` (built & verified on `0.20.1`)
- **Fabric API:** `>=0.161.0` (`0.161.2+26.2`)
- **Java:** `25`

---

## Core Features

- **Realistic Cat Care (`pet/cat`):** Persisted & synced per-cat needs (`hunger`, `happiness`, `cleanliness`, `affection`, `walk_cooldown`), **Cat Bowl** (kibble, wet food, milk), **Cat Litter Box** + **Litter Scoop**, **Scratching Post & Cat Bed**, **Cat Brush**, **Cozy Cat Harness** (walking builds affection & grants a nearby cozy buff), sneaking Blaze3D HUD overlay, and **Pet Care Journal** screen.
- **Hamsters (`pet/hamster`):** Tameable **Hamster** entity with 5 coat variants (`golden`, `cream`, `cinnamon`, `panda`, `frost`), interactive **Hamster Cage** (bedding, water bottle, food dish, occupant persistence), spinning **Hamster Wheel**, **Seed Mix / Veggie Treats**, and state-preserving **Carry Pouch**.
- **Farming & Skillet Cooking (`farming`, `cooking`):** Tomatoes, Strawberries, Culinary Herbs, Lavender, and Cozy Sunflowers with composting support; **Cast-Iron Skillet** over heat sources with 5 JSON recipes and **Normal / Cozy / Artisanal** `FoodQuality` tiers that scale buffs and sell value.
- **Villager Shopkeeping (`shop`):** **Market Stall** with Blaze3D pricing UI, **Shop Open/Closed Sign**, **Tip Jar & Register** (`1 Emerald ↔ 8 Homestead Coins`), daytime villager customer browsing & purchasing AI, and a dusk **Daily Sales Summary** toast & chat report.

---

## Building from Source

```powershell
# Windows (PowerShell)
.\gradlew.bat build --no-configuration-cache

# Regenerate data/assets (tags, loot tables, models, recipes, en_us lang)
.\gradlew.bat runDatagen

# Launch the development client
.\gradlew.bat runClient
```

```bash
# Linux / macOS
./gradlew build --no-configuration-cache
```

The slim release JAR is output to `./build/libs/cozyhomestead-0.1.0.jar` with no bundled dependencies.

---

## Testing in Prism Launcher

1. Create a **Minecraft 26.2** instance in Prism Launcher with **Fabric Loader `0.20.1`** and **Java 25**.
2. Install **Fabric API** (`0.161.2+26.2` or newer).
3. Copy `./build/libs/cozyhomestead-0.1.0.jar` into `<prism-instance>/minecraft/mods/` (replacing any older version), or use the helper task/scripts:
   - Gradle: `PRISM_MODS_DIR="<prism-instance>/minecraft/mods" ./gradlew deployToPrism`
   - PowerShell: `$env:PRISM_MODS_DIR = "<prism-instance>/minecraft/mods"; ./scripts/deploy-prism.ps1`
   - Bash: `PRISM_MODS_DIR="<prism-instance>/minecraft/mods" ./scripts/deploy-prism.sh`
4. Launch and verify `Cozy Homestead Life` loads cleanly. Operators (level 2+) can run `/cozyhomestead debug starter_kit`, `/cozyhomestead debug hungry_cats`, or `/cozyhomestead debug trigger_dusk_summary` to smoke-test each system.

---

## Publishing to Modrinth (Minotaur)

Configured via `com.modrinth.minotaur` for project `cozy-homestead-life` (`fabric`, Minecraft `26.2`, required dependency `fabric-api`). Provide `MODRINTH_TOKEN` via either:

- **Windows User env var (recommended):**
  ```powershell
  [Environment]::SetEnvironmentVariable("MODRINTH_TOKEN", "mrp_your_token_here", "User")
  ```
- **Gitignored local file:** Copy [local.properties.example](./local.properties.example) to `local.properties` (or `.env.local`) and set `MODRINTH_TOKEN=...`.

Then publish or sync the project description from [MODRINTH.md](./MODRINTH.md):

```powershell
.\gradlew.bat modrinth --no-configuration-cache
.\gradlew.bat modrinthSyncBody --no-configuration-cache
```

---

## Minecraft 26.2 Compatibility Notes

- Uses Java 25, Fabric Loom `1.20-SNAPSHOT` (`net.fabricmc.fabric-loom`), Gradle `9.9.4`, and unobfuscated Mojang mappings.
- Keeps `HomesteadBlockIds`, `HomesteadBlockItemIds` (`net.minecraft.references.BlockItemId`), and `HomesteadItemIds` separated for registration and `FabricTagsProvider.builder(TagKey)` datagen.
- Routes all client rendering through Blaze3D (`GuiGraphicsExtractor`, `HudElementRegistry`, `Minecraft.getInstance().gui`).

---

## License

Licensed under the **GNU Lesser General Public License v3.0 only (`LGPL-3.0-only`)**. See [LICENSE](./LICENSE) and [COPYING](./COPYING) for the full license texts.
