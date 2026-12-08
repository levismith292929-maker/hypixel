# Stardew Valley — Fabric Client Mod

A client-side Stardew-inspired farming simulation for Minecraft 1.21.11.

## Spring farming milestone

- 13 Spring crop types: Parsnip, Green Bean, Cauliflower, Potato, Kale, Garlic, Rhubarb, Strawberry, Tulip, Blue Jazz, Coffee Bean, Rice Shoot, and Carrot.
- Seed packets and harvest produce for every Spring crop.
- Five hoe tiers: Wooden, Copper, Steel, Gold, and Iridium.
- Five watering-can tiers: Wooden, Copper, Iron, Gold, and Iridium.
- Tool upgrades expand the worked/watered area.
- Plant seeds on tilled farmland, water planted crops, grow crops over in-game days, and harvest mature crops.
- Regrowing crops stay planted after harvest.
- Farm plots persist locally in `.minecraft/config/stardewvalley/farm.json`.
- Items are available in the Creative inventory under Tools and Natural.

## Controls

1. Use a hoe on dirt or grass to till it.
2. Use a Spring seed packet on the tilled farmland to plant it.
3. Use a watering can on the planted plot to water it. Higher tiers affect larger areas in front of you.
4. Wait for watered days to advance crop growth.
5. Right-click a mature crop with an empty hand to harvest it.

## Compatibility

- Minecraft 1.21.11
- Fabric Loader 0.18.4+
- Fabric API 0.141.6+1.21.11
- Java 21+
- Client-side only; no Polymer

This is a client-side farming prototype milestone. Because it does not install server-side code, multiplayer servers remain authoritative over world blocks and may reject local farming-world changes. The local farm save is stored on the client.
