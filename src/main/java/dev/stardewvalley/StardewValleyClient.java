package dev.stardewvalley;

import dev.stardewvalley.farming.FarmData;
import dev.stardewvalley.farming.FarmItems;
import dev.stardewvalley.farming.FarmInteraction;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class StardewValleyClient implements ClientModInitializer {
    public static final String MOD_ID = "stardewvalley";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private FarmData farmData;

    @Override
    public void onInitializeClient() {
        FarmItems.initialize();
        farmData = FarmData.load();
        FarmInteraction.register(farmData);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;
            farmData.tick(client.world.getTime());
        });
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (farmData != null) farmData.save();
        }, "Stardew-Farm-Save"));
        LOGGER.info("Stardew Valley Spring farming initialized: {} crop types, hoes, and watering cans.",
                FarmItems.SPRING_SEEDS.size());
    }
}
