package dev.stardewvalley.farming;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FarmData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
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

    public void tick(ClientWorld world) {
        long day = world.getTime() / 24000L;
        if (lastDay == Long.MIN_VALUE) lastDay = day;
        if (day > lastDay) {
            for (CropPlot plot : plots.values()) plot.processDay(day);
            lastDay = day;
            save();
        }
        for (CropPlot plot : plots.values()) {
            BlockPos cropPos = plot.position().up();
            if (plot.isHarvested()) {
                if (!world.getBlockState(cropPos).isAir()) world.setBlockState(cropPos, Blocks.AIR.getDefaultState());
                continue;
            }
            if (world.getBlockState(cropPos).isOf(Blocks.WHEAT)) {
                int age = plot.isMature() ? CropBlock.MAX_AGE : Math.min(CropBlock.MAX_AGE,
                        Math.round(plot.growthProgress() * CropBlock.MAX_AGE));
                var desired = Blocks.WHEAT.getDefaultState().with(CropBlock.AGE, age);
                if (!world.getBlockState(cropPos).equals(desired)) world.setBlockState(cropPos, desired);
            }
        }
    }

    public static FarmData load() {
        FarmData data = new FarmData();
        Path file = savePath();
        if (!Files.exists(file)) return data;
        try (Reader reader = Files.newBufferedReader(file)) {
            SaveFile saved = GSON.fromJson(reader, SaveFile.class);
            if (saved == null || saved.plots == null) return data;
            data.lastDay = saved.lastDay;
            for (SavedPlot p : saved.plots) {
                CropPlot plot = new CropPlot(new BlockPos(p.x, p.y, p.z), CropType.fromName(p.crop), p.plantedDay);
                plot.restore(p.growthDays, p.watered, p.harvested, p.lastProcessedDay);
                data.plots.put(key(plot.position()), plot);
            }
        } catch (Exception e) {
            System.err.println("[Stardew Valley] Could not load farm save: " + e.getMessage());
        }
        return data;
    }

    public void save() {
        Path file = savePath();
        try {
            Files.createDirectories(file.getParent());
            SaveFile saved = new SaveFile();
            saved.lastDay = lastDay;
            for (CropPlot plot : plots.values()) saved.plots.add(new SavedPlot(plot));
            try (Writer writer = Files.newBufferedWriter(file)) { GSON.toJson(saved, writer); }
        } catch (Exception e) {
            System.err.println("[Stardew Valley] Could not save farm data: " + e.getMessage());
        }
    }

    private static Path savePath() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config/stardewvalley/farm.json");
    }
    private static String key(BlockPos pos) { return pos.getX() + "," + pos.getY() + "," + pos.getZ(); }

    private static final class SaveFile {
        long lastDay;
        java.util.List<SavedPlot> plots = new java.util.ArrayList<>();
    }
    private static final class SavedPlot {
        int x, y, z, growthDays;
        String crop;
        long plantedDay, lastProcessedDay;
        boolean watered, harvested;
        SavedPlot() {}
        SavedPlot(CropPlot plot) {
            x = plot.position().getX(); y = plot.position().getY(); z = plot.position().getZ();
            growthDays = plot.growthDays(); crop = plot.crop().name();
            plantedDay = plot.lastProcessedDay(); lastProcessedDay = plot.lastProcessedDay();
            watered = plot.isWateredToday(); harvested = plot.isHarvested();
        }
    }
}
