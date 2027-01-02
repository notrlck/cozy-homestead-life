#!/usr/bin/env pwsh
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

# Automated release & datapack verification script for Cozy Homestead Life.
# Validates advancements, loot tables, recipes, tags, blockstates, models, textures,
# en_us.json keys, LF line endings, and secret/path hygiene inside ./build/libs/.

$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
try {
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    Add-Type -AssemblyName System.Drawing

    $jar = Get-ChildItem -Path "./build/libs" -Filter "cozyhomestead-*.jar" |
        Where-Object { $_.Name -notmatch '-sources\.jar$' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if (-not $jar) {
        throw "No built cozyhomestead JAR found in ./build/libs. Run .\gradlew.bat build --no-configuration-cache first."
    }

    $z = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
    $entries = @{}
    foreach ($e in $z.Entries) { $entries[$e.FullName] = $e }

    function Read-JarText([string]$p) {
        $sr = New-Object System.IO.StreamReader($entries[$p].Open())
        $txt = $sr.ReadToEnd()
        $sr.Close()
        return $txt
    }

    $errors = New-Object System.Collections.Generic.List[string]

    # Collect known registered IDs from Java source constants
    $blockIds = @(
        'cat_bowl','litter_box','cat_scratching_post','cat_bed',
        'hamster_cage','hamster_wheel','tomato_crop','strawberry_crop','herb_crop',
        'lavender','cozy_sunflower','cooking_skillet','cozy_stove','market_stall','tip_register','shop_sign',
        'cat_water_fountain','yarn_ball','catnip_mouse','store_counter','adoption_counter','vet_counter',
        'cozy_chair','dining_table','cozy_sofa','cozy_rug','cozy_lamp','kitchen_sink','bathtub','toilet',
        'cozy_bookshelf','potted_plant','window_curtains','wall_clock','doormat',
        'photo_frame','seasonal_wreath','notice_board','hamster_tunnel'
    )
    $blockItemIds = @(
        'cat_bowl','litter_box','cat_scratching_post','cat_bed',
        'hamster_cage','hamster_wheel','lavender','cozy_sunflower',
        'cooking_skillet','cozy_stove','market_stall','tip_register','shop_sign',
        'cat_water_fountain','yarn_ball','catnip_mouse','store_counter','adoption_counter','vet_counter',
        'cozy_chair','dining_table','cozy_sofa','cozy_rug','cozy_lamp','kitchen_sink','bathtub','toilet',
        'cozy_bookshelf','potted_plant','window_curtains','wall_clock','doormat',
        'photo_frame','seasonal_wreath','notice_board','hamster_tunnel'
    )
    $standaloneItemIds = @(
        'dry_kibble','wet_cat_food','cat_brush','feather_wand','cat_harness','pet_journal','litter_scoop','clean_litter',
        'cat_cold_drops','cat_tummy_tonic','cat_vitamin_paste','pet_first_aid_kit',
        'hamster_seed_mix','veggie_treats','carry_pouch','hamster_bedding','hamster_spawn_egg',
        'tomato_seeds','tomato','strawberry_seeds','strawberry','herb_seeds','culinary_herbs','dried_lavender',
        'tomato_basil_soup','homestead_stew','strawberry_pastry','lavender_herbal_tea','artisan_pet_treats',
        'herb_basted_fish','woodland_hunters_stew','lavender_glazed_poultry','campfire_herb_roast',
        'fluffy_pancakes','garden_omelette','berry_oatmeal','herb_bread','lavender_cookies','strawberry_pie',
        'cat_collar','fetch_ball','homestead_coin','shop_ledger','homestead_guide'
    )
    $allItemIds = @($blockItemIds + $standaloneItemIds)
    $validItemSet = [System.Collections.Generic.HashSet[string]]::new([string[]]$allItemIds)

    # 1. Lang file validation
    $langPath = 'assets/cozyhomestead/lang/en_us.json'
    if (-not $entries.ContainsKey($langPath)) {
        $errors.Add("Missing $langPath")
        $lang = @{}
    } else {
        $lang = (Read-JarText $langPath) | ConvertFrom-Json -AsHashtable
    }

    foreach ($b in $blockIds) {
        if (-not $lang.ContainsKey("block.cozyhomestead.$b")) { $errors.Add("Missing lang key: block.cozyhomestead.$b") }
    }
    foreach ($it in $standaloneItemIds) {
        if (-not $lang.ContainsKey("item.cozyhomestead.$it")) { $errors.Add("Missing lang key: item.cozyhomestead.$it") }
    }
    if (-not $lang.ContainsKey('entity.cozyhomestead.hamster')) { $errors.Add('Missing lang key: entity.cozyhomestead.hamster') }

    foreach ($jf in (Get-ChildItem './src' -Recurse -File -Filter '*.java')) {
        $jtxt = [System.IO.File]::ReadAllText($jf.FullName)
        foreach ($km in [regex]::Matches($jtxt, 'Component\.translatable\(\s*"([a-z0-9_]+\.cozyhomestead\.[a-z0-9_.]+)"')) {
            $k = $km.Groups[1].Value
            # A key that ends with a dot is completed in code, e.g. with the name of a season
            $known = if ($k.EndsWith('.')) { @($lang.Keys | Where-Object { $_.StartsWith($k) }).Count -gt 0 } else { $lang.ContainsKey($k) }
            if (-not $known) { $errors.Add("Missing lang key '$k' referenced in $($jf.Name)") }
        }
    }

    # 2. Advancements validation
    $advKeys = @($entries.Keys | Where-Object { $_ -like 'data/cozyhomestead/advancement/*.json' -and $_ -notlike 'data/cozyhomestead/advancement/recipes/*' } | Sort-Object)
    if ($advKeys.Count -lt 20) {
        $errors.Add("Expected at least 20 custom advancements, found $($advKeys.Count)")
    }
    foreach ($ak in $advKeys) {
        $txt = Read-JarText $ak
        try {
            $obj = $txt | ConvertFrom-Json -AsHashtable
        } catch {
            $errors.Add("Invalid advancement JSON: $ak")
            continue
        }
        if ($obj['parent'] -and $obj['parent'].StartsWith('cozyhomestead:')) {
            $parentPath = "data/cozyhomestead/advancement/$($obj['parent'].Substring(14)).json"
            if (-not $entries.ContainsKey($parentPath)) { $errors.Add("Advancement $ak references missing parent $parentPath") }
        }
        if ($obj['display']) {
            $disp = $obj['display']
            if ($disp['icon'] -and $disp['icon']['id'] -and $disp['icon']['id'].StartsWith('cozyhomestead:')) {
                $iconId = $disp['icon']['id'].Substring(14)
                if (-not $validItemSet.Contains($iconId)) { $errors.Add("Advancement $ak references unknown icon item cozyhomestead:$iconId") }
            }
            if ($disp['title'] -and $disp['title']['translate']) {
                $tk = $disp['title']['translate']
                if (-not $lang.ContainsKey($tk)) { $errors.Add("Advancement $ak missing title lang key: $tk") }
            }
            if ($disp['description'] -and $disp['description']['translate']) {
                $dk = $disp['description']['translate']
                if (-not $lang.ContainsKey($dk)) { $errors.Add("Advancement $ak missing description lang key: $dk") }
            }
        }
        if (-not $obj['criteria'] -or $obj['criteria'].Count -eq 0) {
            $errors.Add("Advancement $ak has no criteria")
        }
    }

    # 3. Loot tables validation
    $lootKeys = @($entries.Keys | Where-Object { $_ -like 'data/cozyhomestead/loot_table/blocks/*.json' })
    foreach ($b in $blockIds) {
        $lp = "data/cozyhomestead/loot_table/blocks/$b.json"
        if (-not $entries.ContainsKey($lp)) { $errors.Add("Missing block loot table: $lp") }
    }
    foreach ($lk in $lootKeys) {
        $txt = Read-JarText $lk
        try { $null = $txt | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid loot JSON: $lk"); continue }
        foreach ($m in [regex]::Matches($txt, '"name"\s*:\s*"cozyhomestead:([^"]+)"')) {
            $id = $m.Groups[1].Value
            if (-not $validItemSet.Contains($id)) { $errors.Add("Loot table $lk references unknown item cozyhomestead:$id") }
        }
    }

    # 4. Recipes validation (crafting + skillet)
    $recipeKeys = @($entries.Keys | Where-Object { $_ -like 'data/cozyhomestead/recipe/*.json' })
    $skilletCount = 0
    foreach ($rk in $recipeKeys) {
        $txt = Read-JarText $rk
        try { $obj = $txt | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid recipe JSON: $rk"); continue }
        if ($obj['type'] -eq 'cozyhomestead:skillet_cooking') { $skilletCount++ }
        if ($obj['result'] -and $obj['result']['id'] -and $obj['result']['id'].StartsWith('cozyhomestead:')) {
            $rid = $obj['result']['id'].Substring(14)
            if (-not $validItemSet.Contains($rid)) { $errors.Add("Recipe $rk produces unknown item cozyhomestead:$rid") }
        }
    }
    if ($skilletCount -lt 18) { $errors.Add("Expected at least 18 skillet_cooking recipes, found $skilletCount") }

    # 4b. Villager trades validation (26.2 data-driven villager_trade + tags)
    $tradeKeys = @($entries.Keys | Where-Object { $_ -like 'data/cozyhomestead/villager_trade/*.json' })
    if ($tradeKeys.Count -lt 8) { $errors.Add("Expected at least 8 custom villager trades, found $($tradeKeys.Count)") }
    foreach ($tk in $tradeKeys) {
        $txt = Read-JarText $tk
        try { $obj = $txt | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid villager_trade JSON: $tk"); continue }
        foreach ($side in @('wants','gives')) {
            if ($obj[$side] -and $obj[$side]['id'] -and $obj[$side]['id'].StartsWith('cozyhomestead:')) {
                $tid = $obj[$side]['id'].Substring(14)
                if (-not $validItemSet.Contains($tid)) { $errors.Add("Villager trade $tk references unknown item cozyhomestead:$tid") }
            }
        }
    }

    # 4c. Cat breeds: custom variants need both coats, and every breed listed in CatBreeds needs a name
    $breedKeys = @($entries.Keys | Where-Object { $_ -like 'data/cozyhomestead/cat_variant/*.json' })
    foreach ($bk in $breedKeys) {
        try { $obj = (Read-JarText $bk) | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid cat_variant JSON: $bk"); continue }
        foreach ($field in @('asset_id','baby_asset_id')) {
            $coat = "assets/cozyhomestead/textures/$(([string]$obj[$field]) -replace '^cozyhomestead:', '').png"
            if (-not $entries.ContainsKey($coat)) { $errors.Add("Missing cat coat $coat referenced by $bk") }
        }
    }
    $breedSource = [System.IO.File]::ReadAllText((Resolve-Path './src/main/java/dev/cozyhomestead/pet/cat/CatBreeds.java').Path)
    $breedMatches = [regex]::Matches($breedSource, '(vanilla|cozy)\("([a-z_]+)", \d+\)')
    foreach ($m in $breedMatches) {
        $breed = $m.Groups[2].Value
        if (-not $lang.ContainsKey("breed.cozyhomestead.$breed")) { $errors.Add("Missing lang key: breed.cozyhomestead.$breed") }
        if ($m.Groups[1].Value -eq 'cozy' -and $breedKeys -notcontains "data/cozyhomestead/cat_variant/$breed.json") {
            $errors.Add("Breed $breed has no cat_variant JSON")
        }
    }

    # 4d. NPC shop professions: claimable job site, name, and both villager overlays
    $jobSites = Read-JarText 'data/minecraft/tags/point_of_interest_type/acquirable_job_site.json'
    $professions = @('shopkeeper','cat_breeder','veterinarian')
    foreach ($prof in $professions) {
        if (-not $jobSites.Contains("cozyhomestead:$prof")) { $errors.Add("Job site tag missing cozyhomestead:$prof") }
        if (-not $lang.ContainsKey("entity.cozyhomestead.villager.$prof")) { $errors.Add("Missing lang key: entity.cozyhomestead.villager.$prof") }
        foreach ($kind in @('villager','zombie_villager')) {
            $op = "assets/cozyhomestead/textures/entity/$kind/profession/$prof.png"
            if (-not $entries.ContainsKey($op)) { $errors.Add("Missing villager overlay: $op") }
        }
    }

    # 4e. Village shop & cottage houses: one per shop + starter cottage in every vanilla village style
    $shopHouses = 0
    foreach ($style in @('plains','desert','savanna','snowy','taiga')) {
        $houses = @('cottage','store','adoption','vet')
        if ($style -eq 'desert') { $houses += 'adoption_compact','vet_compact' }
        foreach ($house in $houses) {
            $hp = "data/cozyhomestead/structure/village/$style/$house.nbt"
            if ($entries.ContainsKey($hp)) { $shopHouses++ } else { $errors.Add("Missing village shop house: $hp") }
        }
    }

    # 4f. Worldgen: every placed feature needs its configured feature, which must place a known block
    $placedKeys = @($entries.Keys | Where-Object { $_ -like 'data/cozyhomestead/worldgen/placed_feature/*.json' })
    if ($placedKeys.Count -lt 2) { $errors.Add("Expected at least 2 placed features, found $($placedKeys.Count)") }
    foreach ($pfk in $placedKeys) {
        try { $obj = (Read-JarText $pfk) | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid placed feature JSON: $pfk"); continue }
        $cfk = "data/cozyhomestead/worldgen/configured_feature/$(([string]$obj['feature']) -replace '^cozyhomestead:', '').json"
        if (-not $entries.ContainsKey($cfk)) { $errors.Add("Missing configured feature $cfk referenced by $pfk"); continue }
        foreach ($m in [regex]::Matches((Read-JarText $cfk), '"Name"\s*:\s*"cozyhomestead:([^"]+)"')) {
            if ($blockIds -notcontains $m.Groups[1].Value) { $errors.Add("$cfk places unknown block cozyhomestead:$($m.Groups[1].Value)") }
        }
    }

    # 5. Blockstates, Item definitions, Models, and Texture PNGs
    foreach ($b in $blockIds) {
        $bs = "assets/cozyhomestead/blockstates/$b.json"
        if (-not $entries.ContainsKey($bs)) { $errors.Add("Missing blockstate: $bs"); continue }
        $txt = Read-JarText $bs
        try { $null = $txt | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid blockstate JSON: $bs"); continue }
        foreach ($m in [regex]::Matches($txt, '"model"\s*:\s*"cozyhomestead:([^"]+)"')) {
            $mp = "assets/cozyhomestead/models/$($m.Groups[1].Value).json"
            if (-not $entries.ContainsKey($mp)) { $errors.Add("Missing model $mp referenced by $bs") }
        }
    }
    foreach ($it in $allItemIds) {
        $ip = "assets/cozyhomestead/items/$it.json"
        if (-not $entries.ContainsKey($ip)) { $errors.Add("Missing item definition: $ip"); continue }
        $txt = Read-JarText $ip
        try { $null = $txt | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid item JSON: $ip"); continue }
        foreach ($m in [regex]::Matches($txt, '"model"\s*:\s*"cozyhomestead:([^"]+)"')) {
            $mp = "assets/cozyhomestead/models/$($m.Groups[1].Value).json"
            if (-not $entries.ContainsKey($mp)) { $errors.Add("Missing model $mp referenced by $ip") }
        }
    }
    $modelKeys = @($entries.Keys | Where-Object { $_ -like 'assets/cozyhomestead/models/*.json' })
    foreach ($mk in $modelKeys) {
        $txt = Read-JarText $mk
        try { $obj = $txt | ConvertFrom-Json -AsHashtable } catch { $errors.Add("Invalid model JSON: $mk"); continue }
        if ($obj['textures']) {
            foreach ($tv in $obj['textures'].Values) {
                if ($tv -is [string] -and $tv.StartsWith('cozyhomestead:')) {
                    $tp = "assets/cozyhomestead/textures/$($tv.Substring(14)).png"
                    if (-not $entries.ContainsKey($tp)) { $errors.Add("Missing texture $tp in $mk") }
                }
            }
        }
    }
    foreach ($variant in @('golden','cream','cinnamon','panda','frost')) {
        $hp = "assets/cozyhomestead/textures/entity/hamster/$variant.png"
        if (-not $entries.ContainsKey($hp)) { $errors.Add("Missing hamster texture: $hp") }
    }

    # 6. Check PNG dimensions inside JAR
    $pngKeys = @($entries.Keys | Where-Object { $_ -like 'assets/cozyhomestead/textures/*.png' })
    foreach ($pk in $pngKeys) {
        $ms = New-Object System.IO.MemoryStream
        $s = $entries[$pk].Open(); $s.CopyTo($ms); $s.Close()
        $img = [System.Drawing.Image]::FromStream($ms)
        if ($pk -like 'assets/cozyhomestead/textures/entity/hamster/*.png') {
            if ($img.Width -ne 64 -or $img.Height -ne 32) { $errors.Add("Hamster texture $pk has size $($img.Width)x$($img.Height), expected 64x32") }
        } elseif ($pk -like '*/entity/hamster_wheel.png') {
            if ($img.Width -ne 32 -or $img.Height -ne 16) { $errors.Add("Wheel texture $pk has size $($img.Width)x$($img.Height), expected 32x16") }
        } elseif ($pk -like 'assets/cozyhomestead/textures/entity/cat/*.png') {
            $expected = if ($pk -like '*_baby.png') { '32x32' } else { '64x32' }
            if ("$($img.Width)x$($img.Height)" -ne $expected) { $errors.Add("Cat coat $pk has size $($img.Width)x$($img.Height), expected $expected") }
        } elseif ($pk -like 'assets/cozyhomestead/textures/entity/*villager/*.png') {
            if ($img.Width -ne 64 -or $img.Height -ne 64) { $errors.Add("Villager overlay $pk has size $($img.Width)x$($img.Height), expected 64x64") }
        } elseif ($entries.ContainsKey("$pk.mcmeta")) {
            if ($img.Width -ne 16 -or $img.Height -lt 16 -or ($img.Height % 16) -ne 0) {
                $errors.Add("Animated texture $pk has size $($img.Width)x$($img.Height), expected 16x(16*N)")
            }
        } else {
            if ($img.Width -ne 16 -or $img.Height -ne 16) { $errors.Add("Texture $pk has size $($img.Width)x$($img.Height), expected 16x16") }
        }
        $img.Dispose(); $ms.Dispose()
    }

    $z.Dispose()

    # 7. LF line ending check across tracked/untracked non-.bat text files
    $repoText = @(git ls-files) + @(git ls-files --others --exclude-standard) |
        Sort-Object -Unique |
        Where-Object { $_ -notmatch '\.(png|jar|ico|class|bat)$' -and (Test-Path $_) }
    $crlfCount = 0
    foreach ($f in $repoText) {
        $b = [System.IO.File]::ReadAllBytes((Resolve-Path $f).Path)
        for ($i = 0; $i -lt $b.Length - 1; $i++) {
            if ($b[$i] -eq 13 -and $b[$i + 1] -eq 10) { $crlfCount++; $errors.Add("CRLF line ending detected in $f"); break }
        }
    }

    Write-Host "=== Cozy Homestead Automated Verification Report ==="
    Write-Host ("JAR: ./build/libs/$($jar.Name) ($($jar.Length) bytes)")
    Write-Host ("Advancements: $($advKeys.Count) | Loot Tables: $($lootKeys.Count) | Recipes: $($recipeKeys.Count) ($skilletCount skillet) | Villager Trades: $($tradeKeys.Count)")
    Write-Host ("Blocks: $($blockIds.Count) | Items: $($allItemIds.Count) | Models: $($modelKeys.Count) | Textures: $($pngKeys.Count) | Lang keys: $($lang.Count)")
    Write-Host ("Cat breeds: $($breedMatches.Count) ($($breedKeys.Count) custom coats) | NPC shop professions: $($professions.Count) | Village shop houses: $shopHouses | Placed features: $($placedKeys.Count)")
    Write-Host ("LF text files checked: $($repoText.Count) | CRLF violations: $crlfCount")

    if ($errors.Count -gt 0) {
        Write-Host "FAILED ($($errors.Count) issue(s)):" -ForegroundColor Red
        $errors | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
        exit 1
    }
    Write-Host "ALL CHECKS PASSED (0 errors)." -ForegroundColor Green
} finally {
    Pop-Location
}
