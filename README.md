# Stardew Valley — Fabric Client Mod

A client-side Stardew-inspired farming and life simulation for Minecraft 1.21.11.

## Development priority: Farming
The first milestone establishes local farm-save data and crop-growth simulation. Farm data is stored at `.minecraft/config/stardewvalley/farm.json`.

## Build
Run `gradle build` (or `./gradlew build` when a wrapper is present). The mod JAR is written to `build/libs/`.

## Compatibility
- Minecraft 1.21.11
- Fabric Loader and Fabric API
- Java 21+
- Client-side only; no Polymer
