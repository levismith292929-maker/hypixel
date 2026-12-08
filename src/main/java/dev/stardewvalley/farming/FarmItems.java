package dev.stardewvalley.farming;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import java.util.EnumMap;
import java.util.Map;

public final class FarmItems {
    private FarmItems() {}

    public static final Item WOODEN_WATERING_CAN = register("wooden_watering_can");
    public static final Item COPPER_WATERING_CAN = register("copper_watering_can");
    public static final Item IRON_WATERING_CAN = register("iron_watering_can");
    public static final Item GOLD_WATERING_CAN = register("gold_watering_can");
    public static final Item IRIDIUM_WATERING_CAN = register("iridium_watering_can");
    public static final Item WOODEN_HOE = register("wooden_hoe");
    public static final Item COPPER_HOE = register("copper_hoe");
    public static final Item STEEL_HOE = register("steel_hoe");
    public static final Item GOLD_HOE = register("gold_hoe");
    public static final Item IRIDIUM_HOE = register("iridium_hoe");
    public static final Map<CropType, Item> SPRING_SEEDS = new EnumMap<>(CropType.class);
    public static final Map<CropType, Item> SPRING_PRODUCE = new EnumMap<>(CropType.class);

    static {
        for (CropType crop : CropType.values()) {
            SPRING_SEEDS.put(crop, register(crop.name().toLowerCase() + "_seeds"));
            SPRING_PRODUCE.put(crop, register(crop.name().toLowerCase() + "_produce"));
        }
    }

    private static Item register(String path) {
        Identifier id = Identifier.of("stardewvalley", path);
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, id, new Item(new Item.Settings().registryKey(key)));
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(WOODEN_HOE);
            entries.add(COPPER_HOE);
            entries.add(STEEL_HOE);
            entries.add(GOLD_HOE);
            entries.add(IRIDIUM_HOE);
            entries.add(WOODEN_WATERING_CAN);
            entries.add(COPPER_WATERING_CAN);
            entries.add(IRON_WATERING_CAN);
            entries.add(GOLD_WATERING_CAN);
            entries.add(IRIDIUM_WATERING_CAN);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
            SPRING_SEEDS.values().forEach(entries::add);
            SPRING_PRODUCE.values().forEach(entries::add);
        });
    }
}
