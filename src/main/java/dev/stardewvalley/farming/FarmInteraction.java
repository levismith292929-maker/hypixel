package dev.stardewvalley.farming;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public final class FarmInteraction {
    private FarmInteraction() {}

    public static void register(FarmData farm) {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            ItemStack held = player.getStackInHand(hand);
            BlockPos clicked = hit.getBlockPos();
            CropPlot existing = farm.get(clicked);

            if (held.isOf(FarmItems.WOODEN_HOE) || held.isOf(FarmItems.COPPER_HOE)
                    || held.isOf(FarmItems.STEEL_HOE) || held.isOf(FarmItems.GOLD_HOE)
                    || held.isOf(FarmItems.IRIDIUM_HOE)) {
                if (world.getBlockState(clicked).isOf(Blocks.DIRT)
                        || world.getBlockState(clicked).isOf(Blocks.GRASS_BLOCK)
                        || world.getBlockState(clicked).isOf(Blocks.ROOTED_DIRT)) {
                    world.setBlockState(clicked, Blocks.FARMLAND.getDefaultState());
                    return ActionResult.SUCCESS;
                }
            }

            if (held.isOf(FarmItems.WOODEN_WATERING_CAN) || held.isOf(FarmItems.COPPER_WATERING_CAN)
                    || held.isOf(FarmItems.IRON_WATERING_CAN) || held.isOf(FarmItems.GOLD_WATERING_CAN)
                    || held.isOf(FarmItems.IRIDIUM_WATERING_CAN)) {
                if (existing != null && !existing.isHarvested()) {
                    farm.water(clicked);
                    world.setBlockState(clicked, Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7));
                    farm.save();
                    return ActionResult.SUCCESS;
                }
            }

            for (var entry : FarmItems.SPRING_SEEDS.entrySet()) {
                if (held.isOf(entry.getValue()) && world.getBlockState(clicked).isOf(Blocks.FARMLAND)) {
                    BlockPos cropPos = clicked.up();
                    if (!world.getBlockState(cropPos).isAir()) return ActionResult.FAIL;
                    if (farm.plant(clicked, entry.getKey(), world.getTime() / 24000L)) {
                        world.setBlockState(cropPos, Blocks.WHEAT.getDefaultState());
                        held.decrement(1);
                        farm.save();
                        return ActionResult.SUCCESS;
                    }
                }
            }

            if (existing != null && existing.isMature() && held.isEmpty()) {
                existing.harvest();
                ItemStack harvest = new ItemStack(FarmItems.SPRING_PRODUCE.get(existing.crop()));
                if (!player.getInventory().insertStack(harvest)) player.dropItem(harvest, false);
                if (!existing.isHarvested()) {
                    // Regrowing crops remain planted and return to an early growth stage.
                    world.setBlockState(clicked.up(), Blocks.WHEAT.getDefaultState().with(CropBlock.AGE, 1));
                } else {
                    world.setBlockState(clicked.up(), Blocks.AIR.getDefaultState());
                }
                farm.save();
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
}
