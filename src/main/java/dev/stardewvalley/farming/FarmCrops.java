package dev.stardewvalley.farming;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import java.util.EnumMap;
import java.util.Map;
public final class FarmCrops {
 private static final Map<CropType,StardewCropBlock> CROPS=new EnumMap<>(CropType.class);
 private static boolean initialized;
 private FarmCrops(){}
 public static void initialize(){
  if(initialized)return;
  for(CropType crop:CropType.values()){
   Identifier id=Identifier.of("stardewvalley",crop.name().toLowerCase()+"_crop");
   RegistryKey<Block> key=RegistryKey.of(RegistryKeys.BLOCK,id);
   StardewCropBlock block=new StardewCropBlock(AbstractBlock.Settings.create().registryKey(key).noCollision().ticksRandomly(),FarmItems.SPRING_SEEDS.get(crop));
   CROPS.put(crop,Registry.register(Registries.BLOCK,id,block));
  }
  initialized=true;
 }
 public static StardewCropBlock get(CropType crop){return CROPS.get(crop);}
}