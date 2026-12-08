package dev.stardewvalley.farming;

import net.minecraft.util.math.BlockPos;

public final class CropPlot {
    private final BlockPos position;
    private final CropType crop;
    private int growthDays;
    private long lastProcessedDay;
    private boolean wateredToday;
    private boolean harvested;

    public CropPlot(BlockPos position, CropType crop, long plantedDay) {
        this.position = new BlockPos(position.getX(), position.getY(), position.getZ());
        this.crop = crop;
        this.lastProcessedDay = plantedDay;
    }

    public BlockPos position() { return position; }
    public CropType crop() { return crop; }
    public int growthDays() { return growthDays; }
    public long lastProcessedDay() { return lastProcessedDay; }
    public boolean isWateredToday() { return wateredToday; }
    public boolean isHarvested() { return harvested; }
    public boolean isMature() { return !harvested && growthDays >= crop.growthDays(); }
    public float growthProgress() { return Math.min(1.0f, (float) growthDays / crop.growthDays()); }

    public void water() { if (!harvested) wateredToday = true; }

    public void processDay(long day) {
        if (day <= lastProcessedDay) return;
        if (!harvested && wateredToday) growthDays++;
        wateredToday = false;
        lastProcessedDay = day;
    }

    public void harvest() {
        if (isMature()) {
            if (crop.regrows()) growthDays = Math.max(0, crop.growthDays() - 1);
            else harvested = true;
        }
    }

    public void restore(int daysGrown, boolean watered, boolean isHarvested, long processedDay) {
        growthDays = Math.max(0, daysGrown);
        wateredToday = watered;
        harvested = isHarvested;
        lastProcessedDay = processedDay;
    }
}
