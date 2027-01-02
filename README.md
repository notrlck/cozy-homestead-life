# Cozy Homestead Life (`cozyhomestead`)

A slice-of-life Fabric mod for **Minecraft Java Edition 26.2** focused on realistic pet care for cats and hamsters, cozy crops and cast-iron skillet cooking with food quality tiers, village shops and player-run shopkeeping, and a home worth decorating.

- **Download:** https://github.com/notrlck/cozy-homestead-life/releases
- **License:** `LGPL-3.0-only` ([LICENSE](./LICENSE), [COPYING](./COPYING))

---

## Requirements

- **Minecraft:** `26.2`
- **Fabric Loader:** `>=0.19.0` (built & verified on `0.20.1`)
- **Fabric API:** `>=0.161.0` (`0.161.2+26.2`)
- **Java:** `25`

---

## Core Features

- **Realistic Cat Care (`pet/cat`):** Persisted & synced per-cat needs (hunger, thirst, bathroom, happiness, cleanliness, affection), **Pet Bowl**, **Pet Water Fountain**, **Cat Litter Box** + **Litter Scoop**, **Scratching Post & Cozy Pet Bed**, **Pet Grooming Brush**, **Cozy Cat Harness** (walking builds affection & grants a nearby cozy buff), toys, sneaking Blaze3D HUD overlay, and **Pet Care Journal** screen. Kittens with inherited coats and a family tree, four tricks to teach, and **Cat Collars** to find your cats.
- **Cat Breeds, Strays & Vet (`pet/cat`):** 16 collectible breeds, rescuable strays, gentle illnesses with matching medicine, and a **Vet Clinic**.
- **Dogs & Petting (`pet/dog`, `pet`):** Adopt or tame dogs with needs of their own, play with the **Fetch Ball**, walk them on a Lead, and pet every cat, dog, and hamster.
- **Pet Bonds (`pet`):** Adoption day and days together for cats and hamsters, daily gifts from happy cats, **Pet Beds** assigned to a specific cat, and cats that run for shelter in the rain.
- **Hamsters (`pet/hamster`):** Tameable **Hamster** entity with 5 coat variants (`golden`, `cream`, `cinnamon`, `panda`, `frost`), interactive **Hamster Cage** (bedding, water bottle, food dish, occupant persistence), spinning **Hamster Wheel**, **Seed Mix / Veggie Treats**, state-preserving **Carry Pouch**, and **Hamster Tunnels** between cages.
- **Farming & Skillet Cooking (`farming`, `cooking`):** Tomatoes, Strawberries, Culinary Herbs, Lavender, and Cozy Sunflowers with composting support; **Cast-Iron Skillet** over heat sources (campfire, furnace, smoker, or the switchable **Cozy Stove**, which also bakes) with 18 JSON recipes and **Normal / Cozy / Artisanal** `FoodQuality` tiers that scale buffs and sell value.
- **Villager Shopkeeping (`shop`):** **Market Stall** with Blaze3D pricing UI, **Shop Open/Closed Sign**, **Tip Jar & Register** (`1 Emerald ↔ 8 Homestead Coins`), daytime villager customer browsing & purchasing AI, and a dusk **Daily Sales Summary** toast & chat report. One category a day sells for 25% more, rainy days favor tea, soups, and stews, and lifetime sales raise the stall through 3 reputation tiers.
- **Village Shops (`shop`):** New villages get a **General Store**, **Pet Store**, and **Vet Clinic** with their own villagers. Coins live in a persistent **Wallet** and can be withdrawn as items from any shop screen.
- **Home & Needs (`home`, `needs`):** New worlds start in a two-story village **Starter Cottage**, and villages generate on gentle terrain only. Thirst, Bathroom, and Hygiene are shown above Health and Hunger. 17 furniture and decor blocks, and a **Cozy Home** aura near 4 or more of them that slows needs and brings short buffs.
- **Village Life (`village`, `season`):** Friendships with villagers, four seasons, a weekly Fishing Contest, Market Day, and Cat Show, and a **Notice Board**.
- **Settings:** `config/cozyhomestead.json` changes the speed of needs (`needs_speed_percent`), cat illness (`cat_illness_percent`), the aura (`cozy_home_aura`), season length (`season_days`), and events (`village_events`). 0 switches needs, illness, or seasons off.
- **Natural Worldgen (`HomesteadWorldgen`):** Wild hamsters, lavender patches, and Cozy Sunflower patches in gentle surface biomes.

---

## Building from Source

```powershell
# Windows (PowerShell)
.\gradlew.bat build --no-configuration-cache

# Regenerate data/assets (tags, loot tables, models, recipes, en_us lang)
.\gradlew.bat runDatagen

# Run the in-game tests (Git Bash)
bash ./scripts/run-gametests.sh

# Launch the development client
.\gradlew.bat runClient
```

```bash
# Linux / macOS
./gradlew build --no-configuration-cache
```

The slim release JAR is output to `./build/libs/cozyhomestead-0.3.0-beta.jar` with no bundled dependencies.

### In-Game Tests

The tests in `src/gametest` start real game clients and check the mod in a fresh world. They are not part of the release or sources JAR. With Java 25 in `JAVA_HOME`, run from Git Bash, Linux, or macOS:

```bash
./scripts/run-gametests.sh                    # every part, at most 4 games at once
./scripts/run-gametests.sh partShop partCats  # only these parts
```

The script prints failures and pass/fail counts per part and exits with 1 on any failure. Logs and screenshots are in `build/gametest-runs/`. To add a part, register it with one line in `GameTestRunner`. `partTerrain` and `partCatAnimEmf` are skipped unless their extra mods are in `run/gametest-extras/<part>/mods` (and resource packs in `.../resourcepacks`).

---

## Testing in Prism Launcher

1. Create a **Minecraft 26.2** instance in Prism Launcher with **Fabric Loader `0.20.1`** and **Java 25**.
2. Install **Fabric API** (`0.161.2+26.2` or newer).
3. Copy `./build/libs/cozyhomestead-0.3.0-beta.jar` into `<prism-instance>/minecraft/mods/` (replacing any older version), or use the helper task/scripts:
   - Gradle: `PRISM_MODS_DIR="<prism-instance>/minecraft/mods" ./gradlew deployToPrism`
   - PowerShell: `$env:PRISM_MODS_DIR = "<prism-instance>/minecraft/mods"; ./scripts/deploy-prism.ps1`
   - Bash: `PRISM_MODS_DIR="<prism-instance>/minecraft/mods" ./scripts/deploy-prism.sh`
4. Launch and verify `Cozy Homestead Life` loads cleanly. Operators (level 2+) can run `/cozyhomestead debug starter_kit`, `/cozyhomestead debug hungry_cats`, `/cozyhomestead debug economy_status`, `/cozyhomestead debug rotate_demand`, or `/cozyhomestead debug trigger_dusk_summary` to smoke-test each system.

---

## Minecraft 26.2 Compatibility Notes

- Uses Java 25, Fabric Loom `1.20-SNAPSHOT` (`net.fabricmc.fabric-loom`), Gradle `9.9.4`, and unobfuscated Mojang mappings.
- Keeps `HomesteadBlockIds`, `HomesteadBlockItemIds` (`net.minecraft.references.BlockItemId`), and `HomesteadItemIds` separated for registration and `FabricTagsProvider.builder(TagKey)` datagen.
- Routes all client rendering through Blaze3D (`GuiGraphicsExtractor`, `HudElementRegistry`, `Minecraft.getInstance().gui`).

---

## Use of AI

Much of this mod, including code, textures, models, buildings, and documentation, was created with generative AI tools, directed and playtested by the author.

---

## License

Licensed under the **GNU Lesser General Public License v3.0 only (`LGPL-3.0-only`)**. See [LICENSE](./LICENSE) and [COPYING](./COPYING) for the full license texts.
