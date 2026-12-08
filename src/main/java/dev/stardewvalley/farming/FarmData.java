package dev.stardewvalley.farming;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.BlockPos;
import net.minecraft.client.Minecraft;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FarmData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type SAVE_TYPE = new TypeToken<Map<String, SavedPlot>>() {}.getType();
    private final Map<String, CropPlot> plots = new LinkedHashMap<>();
    private long lastDay = Long.MIN_VALUE;

    public Collection<CropPlot> plots() { return plots.values(); }

    public boolean plant(BlockPos pos, CropType crop, long day) {
        String key = key(pos);
        if (plots.containsKey(key)) return false;
        plots.put(key, new CropPlot(pos, crop, day));
        return true;
    }

    public CropPlot get(BlockPos pos) { return plots.get(key(pos)); }
    public void water(BlockPos pos) { CropPlot plot = get(pos); if (plot != null) plot.water(); }
    public void harvest(BlockPos pos) { CropPlot plot = get(pos); if (plot != null) plot.harvest(); }

    public void tick(long worldTime) {
        long day = worldTime / 24000L;
        if (lastDay == Long.MIN_VALUE) lastDay = day;
        if (day > lastDay) {
            for (CropPlot plot : plots.values()) plot.processDay(day);
            lastDay = day;
            save();
        }
    }

    public static FarmData load() {
        FarmData data = new FarmData();
        Path file = savePath();
        if (!Files.exists(file)) return data;
        try (Reader reader = Files.newBufferedReader(file)) {
            Map<String, SavedPlot> saved = GSON.fromJson(reader, SAVE_TYPE);
            if (saved != null) saved.forEach((key, value) -> {
                CropPlot plot = new CropPlot(new BlockPos(value.x, value.y, value.z),
                        CropType.fromName(value.crop), value.plantedDay);
                for (int i = 0; i < value.growthDays; i++) plot.water();
                data.plots.put(key, plot);
            });
        } catch (Exception e) {
            System.err.println("[Stardew Valley] Could not load farm save: " + e.getMessage());
        }
        return data;
    }

    public void save() {
        Path file = savePath();
        try {
            Files.createDirectories(file.getParent());
            Map<String, SavedPlot> saved = new LinkedHashMap<>();
            plots.forEach((key, plot) -> saved.put(key, new SavedPlot(plot)));
            try (Writer writer = Files.newBufferedWriter(file)) { GSON.toJson(saved, writer); }
        } catch (Exception e) {
            System.err.println("[Stardew Valley] Could not save farm data: " + e.getMessage());
        }
    }

    private static Path savePath() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/stardewvalley/farm.json");
    }
    private static String key(BlockPos pos) { return pos.getX() + "," + pos.getY() + "," + pos.getZ(); }

    private static final class SavedPlot {
        int x, y, z, growthDays;
        String crop;
        long plantedDay;
        SavedPlot(CropPlot plot) {
            x = plot.position().getX(); y = plot.position().getY(); z = plot.position().getZ();
            growthDays = plot.growthDays(); crop = plot.crop().name(); plantedDay = 0;
        }
        SavedPlot() {}
    }
}
