#!/usr/bin/env pwsh
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

# Builds Cozy Homestead Life and copies the slim JAR into $env:PRISM_MODS_DIR (if set).
$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
try {
    & ./gradlew.bat build --console=plain
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build failed with exit code $LASTEXITCODE"
    }

    $jar = Get-ChildItem -Path "./build/libs" -Filter "cozyhomestead-*.jar" |
        Where-Object { $_.Name -notmatch '-sources\.jar$' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if (-not $jar) {
        throw "No built cozyhomestead JAR found in ./build/libs"
    }

    $relativeJar = "./build/libs/$($jar.Name)"
    $targetDir = $env:PRISM_MODS_DIR

    if ([string]::IsNullOrWhiteSpace($targetDir)) {
        Write-Host "Built JAR: $relativeJar"
        Write-Host ""
        Write-Host "PRISM_MODS_DIR is not set. Set it to your Prism Launcher instance mods folder and re-run, or copy manually:"
        Write-Host "  `$env:PRISM_MODS_DIR = '<path-to-prism-instance>/minecraft/mods'"
        Write-Host "  ./scripts/deploy-prism.ps1"
        Write-Host "Or copy manually:"
        Write-Host "  Copy-Item '$relativeJar' '<path-to-prism-instance>/minecraft/mods/'"
        exit 0
    }

    New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
    Get-ChildItem -Path $targetDir -Filter "cozyhomestead-*.jar" -File -ErrorAction SilentlyContinue | Remove-Item -Force
    Copy-Item -Path $jar.FullName -Destination (Join-Path $targetDir $jar.Name) -Force
    Write-Host "Copied $relativeJar -> $targetDir"
} finally {
    Pop-Location
}
