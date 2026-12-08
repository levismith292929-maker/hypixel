package dev.stardewvalley.farming;

import net.minecraft.core.BlockPos;

public final class CropPlot {
    private final BlockPos position;
    private final CropType crop;
    private int growthDays;
    private long lastProcessedDay;
    private boolean wateredToday;
    private boolean harvested;

    public CropPlot(BlockPos position, CropType crop, long plantedDay) {
        this.position = position.immutable();
        this.crop = crop;
        this.lastProcessedDay = plantedDay;
    }

    public BlockPos position() { return position; }
    public CropType crop() { return crop; }
    public int growthDays() { return growthDays; }
    public boolean isWateredToday() { return wateredToday; }
    public boolean isHarvested() { return harvested; }

    public void water() { if (!harvested) wateredToday = true; }

    public void processDay(long day) {
        if (day <= lastProcessedDay) return;
        if (!harvested && wateredToday) growthDays++;
        wateredToday = false;
        lastProcessedDay = day;
    }

    public boolean isMature() { return !harvested && growthDays >= crop.growthDays(); }
    public void harvest() { if (isMature()) harvested = true; }
}
