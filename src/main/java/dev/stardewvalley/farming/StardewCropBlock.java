package dev.stardewvalley.farming;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
public final class StardewCropBlock extends CropBlock {
 private final Item seeds;
 public StardewCropBlock(AbstractBlock.Settings settings,Item seeds){super(settings);this.seeds=seeds;}
 @Override protected ItemConvertible getSeedsItem(){return seeds;}
}