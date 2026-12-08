package dev.stardewvalley.farming;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public final class FarmInteraction {
 private FarmInteraction(){}
 public static void register(FarmData farm){
  UseBlockCallback.EVENT.register((player,world,hand,hit)->{
   if(!world.isClient())return ActionResult.PASS;
   ItemStack held=player.getStackInHand(hand);BlockPos clicked=hit.getBlockPos();
   int hl=hoeLength(held),hw=hoeWidth(held);if(hl>0&&tillArea(world,clicked,player.getHorizontalFacing(),hl,hw))return ActionResult.SUCCESS;
   int wl=wateringLength(held),ww=wateringWidth(held);if(wl>0&&waterArea(farm,world,clicked,player.getHorizontalFacing(),wl,ww)){farm.save();return ActionResult.SUCCESS;}
   CropPlot existing=farm.get(clicked);
   for(var entry:FarmItems.SPRING_SEEDS.entrySet())if(held.isOf(entry.getValue())&&world.getBlockState(clicked).isOf(Blocks.FARMLAND)){
    BlockPos cropPos=clicked.up();if(!world.getBlockState(cropPos).isAir())return ActionResult.FAIL;
    if(farm.plant(clicked,entry.getKey(),world.getTime()/24000L)){world.setBlockState(cropPos,FarmCrops.get(entry.getKey()).getDefaultState());held.decrement(1);farm.save();return ActionResult.SUCCESS;}
   }
   if(existing!=null&&existing.isMature()&&held.isEmpty()){
    existing.harvest();ItemStack harvest=new ItemStack(FarmItems.SPRING_PRODUCE.get(existing.crop()));
    if(!player.getInventory().insertStack(harvest))player.dropItem(harvest,false);
    if(!existing.isHarvested())world.setBlockState(clicked.up(),FarmCrops.get(existing.crop()).getDefaultState().with(net.minecraft.block.CropBlock.AGE,1));else world.setBlockState(clicked.up(),Blocks.AIR.getDefaultState());
    farm.save();return ActionResult.SUCCESS;
   }
   return ActionResult.PASS;
  });
 }
 private static int hoeLength(ItemStack s){if(s.isOf(FarmItems.WOODEN_HOE))return 1;if(s.isOf(FarmItems.COPPER_HOE))return 3;if(s.isOf(FarmItems.STEEL_HOE))return 5;if(s.isOf(FarmItems.GOLD_HOE))return 3;if(s.isOf(FarmItems.IRIDIUM_HOE))return 6;return 0;}
 private static int hoeWidth(ItemStack s){return s.isOf(FarmItems.GOLD_HOE)||s.isOf(FarmItems.IRIDIUM_HOE)?3:1;}
 private static int wateringLength(ItemStack s){if(s.isOf(FarmItems.WOODEN_WATERING_CAN))return 1;if(s.isOf(FarmItems.COPPER_WATERING_CAN))return 3;if(s.isOf(FarmItems.IRON_WATERING_CAN))return 5;if(s.isOf(FarmItems.GOLD_WATERING_CAN))return 3;if(s.isOf(FarmItems.IRIDIUM_WATERING_CAN))return 6;return 0;}
 private static int wateringWidth(ItemStack s){return s.isOf(FarmItems.GOLD_WATERING_CAN)||s.isOf(FarmItems.IRIDIUM_WATERING_CAN)?3:1;}
 private static boolean tillArea(net.minecraft.world.World w,BlockPos c,Direction f,int l,int width){boolean changed=false;Direction side=f.rotateYClockwise();for(int a=0;a<l;a++)for(int b=0;b<width;b++){BlockPos p=c.offset(f,a).offset(side,b-width/2);var s=w.getBlockState(p);if(s.isOf(Blocks.DIRT)||s.isOf(Blocks.GRASS_BLOCK)||s.isOf(Blocks.ROOTED_DIRT)){w.setBlockState(p,Blocks.FARMLAND.getDefaultState());changed=true;}}return changed;}
 private static boolean waterArea(FarmData farm,net.minecraft.world.World w,BlockPos c,Direction f,int l,int width){boolean changed=false;Direction side=f.rotateYClockwise();for(int a=0;a<l;a++)for(int b=0;b<width;b++){BlockPos p=c.offset(f,a).offset(side,b-width/2);CropPlot plot=farm.get(p);if(plot!=null&&!plot.isHarvested()){farm.water(p);w.setBlockState(p,Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE,7));changed=true;}}return changed;}
}