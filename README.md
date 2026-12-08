# Stardew Valley — Fabric Client Mod

A client-side Stardew-inspired farming simulation for Minecraft 1.21.11.

## Spring farming milestone (0.4.0)

- 13 Spring crops, each registered as its own crop block.
- Eight crop-specific growth-stage textures per crop (104 plant stage appearances).
- Crops render as crossed plant geometry in the Minecraft world, not as the same vanilla wheat plant.
- Normal Minecraft farmland and water are retained.
- Five hoe tiers and five watering-can tiers with expanding work areas.
- 13 seed packet and harvest item types.
- Watered in-game days advance crop growth; regrowing crops remain planted after harvest.
- Farm plots persist locally in `.minecraft/config/stardewvalley/farm.json`.

## Controls

1. Use a hoe on dirt or grass to till it.
2. Use a Spring seed packet on tilled farmland to plant it.
3. Use a watering can on planted farmland to water it.
4. Wait for watered days to advance crop growth.
5. Right-click a mature crop with an empty hand to harvest it.

## Compatibility

- Minecraft 1.21.11
- Fabric Loader 0.18.4+
- Fabric API 0.141.6+1.21.11
- Java 21+
- Client-side only; no Polymer

This is a client-side farming prototype. Multiplayer servers remain authoritative over world blocks and may reject client-side world changes. The local farm save is stored on the client. Plant models use Minecraft's crossed-plane crop geometry rather than full volumetric meshes.
