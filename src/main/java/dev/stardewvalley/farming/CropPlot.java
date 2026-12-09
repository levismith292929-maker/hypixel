package dev.stardewvalley.farming;
import net.minecraft.util.math.BlockPos;
public final class CropPlot {
 private final BlockPos position;private final CropType crop;private int growthDays;private long lastProcessedDay;private boolean wateredToday,harvested;
 public CropPlot(BlockPos p,CropType c,long d){position=new BlockPos(p.getX(),p.getY(),p.getZ());crop=c;lastProcessedDay=d;}
 public BlockPos position(){return position;}public CropType crop(){return crop;}public int growthDays(){return growthDays;}public long lastProcessedDay(){return lastProcessedDay;}public boolean isWateredToday(){return wateredToday;}public boolean isHarvested(){return harvested;}public boolean isMature(){return !harvested&&growthDays>=crop.growthDays();}public float growthProgress(){return Math.min(1.0f,(float)growthDays/crop.growthDays());}
 public void water(){if(!harvested)wateredToday=true;}public void processDay(long d){if(d<=lastProcessedDay)return;if(!harvested&&wateredToday)growthDays++;wateredToday=false;lastProcessedDay=d;}public void harvest(){if(isMature()){if(crop.regrows())growthDays=Math.max(0,crop.growthDays()-1);else harvested=true;}}public void restore(int days,boolean watered,boolean done,long processed){growthDays=Math.max(0,days);wateredToday=watered;harvested=done;lastProcessedDay=processed;}
}