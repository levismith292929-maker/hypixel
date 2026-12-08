package dev.stardewvalley.farming;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class FarmInteraction {
    private FarmInteraction() {}

    public static void register(FarmData farm) {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient()) return ActionResult.PASS;
            ItemStack held = player.getStackInHand(hand);
            BlockPos clicked = hit.getBlockPos();

            int hoeLength = hoeLength(held);
            int hoeWidth = hoeWidth(held);
            if (hoeLength > 0 && tillArea(world, clicked, player.getHorizontalFacing(), hoeLength, hoeWidth)) {
                return ActionResult.SUCCESS;
            }

            int waterLength = wateringLength(held);
            int waterWidth = wateringWidth(held);
            if (waterLength > 0 && waterArea(farm, world, clicked, player.getHorizontalFacing(), waterLength, waterWidth)) {
                farm.save();
                return ActionResult.SUCCESS;
            }

            CropPlot existing = farm.get(clicked);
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

    private static int hoeLength(ItemStack stack) {
        if (stack.isOf(FarmItems.WOODEN_HOE)) return 1;
        if (stack.isOf(FarmItems.COPPER_HOE)) return 3;
        if (stack.isOf(FarmItems.STEEL_HOE)) return 5;
        if (stack.isOf(FarmItems.GOLD_HOE)) return 3;
        if (stack.isOf(FarmItems.IRIDIUM_HOE)) return 6;
        return 0;
    }

    private static int hoeWidth(ItemStack stack) {
        return stack.isOf(FarmItems.GOLD_HOE) || stack.isOf(FarmItems.IRIDIUM_HOE) ? 3 : 1;
    }

    private static int wateringLength(ItemStack stack) {
        if (stack.isOf(FarmItems.WOODEN_WATERING_CAN)) return 1;
        if (stack.isOf(FarmItems.COPPER_WATERING_CAN)) return 3;
        if (stack.isOf(FarmItems.IRON_WATERING_CAN)) return 5;
        if (stack.isOf(FarmItems.GOLD_WATERING_CAN)) return 3;
        if (stack.isOf(FarmItems.IRIDIUM_WATERING_CAN)) return 6;
        return 0;
    }

    private static int wateringWidth(ItemStack stack) {
        return stack.isOf(FarmItems.GOLD_WATERING_CAN) || stack.isOf(FarmItems.IRIDIUM_WATERING_CAN) ? 3 : 1;
    }

    private static boolean tillArea(net.minecraft.world.World world, BlockPos center, Direction facing,
                                    int length, int width) {
        boolean changed = false;
        Direction side = facing.rotateYClockwise();
        for (int forward = 0; forward < length; forward++) {
            for (int across = 0; across < width; across++) {
                int sideOffset = across - (width / 2);
                BlockPos pos = center.offset(facing, forward).offset(side, sideOffset);
                var state = world.getBlockState(pos);
                if (state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.ROOTED_DIRT)) {
                    world.setBlockState(pos, Blocks.FARMLAND.getDefaultState());
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static boolean waterArea(FarmData farm, net.minecraft.world.World world, BlockPos center,
                                     Direction facing, int length, int width) {
        boolean changed = false;
        Direction side = facing.rotateYClockwise();
        for (int forward = 0; forward < length; forward++) {
            for (int across = 0; across < width; across++) {
                int sideOffset = across - (width / 2);
                BlockPos pos = center.offset(facing, forward).offset(side, sideOffset);
                CropPlot plot = farm.get(pos);
                if (plot != null && !plot.isHarvested()) {
                    farm.water(pos);
                    world.setBlockState(pos, Blocks.FARMLAND.getDefaultState().with(FarmlandBlock.MOISTURE, 7));
                    changed = true;
                }
            }
        }
        return changed;
    }
}
