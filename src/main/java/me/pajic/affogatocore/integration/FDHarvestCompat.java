package me.pajic.affogatocore.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.RiceBlock;
import vectorwing.farmersdelight.common.block.RicePaniclesBlock;
import vectorwing.farmersdelight.common.block.TomatoBlock;

public class FDHarvestCompat {

    public static boolean isHarvestedNatively(Block block) {
        return block instanceof TomatoBlock;
    }

    public static boolean keepsSeed(Block block) {
        return block instanceof RicePaniclesBlock;
    }

    public static BlockPos harvestPos(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof RiceBlock && level.getBlockState(pos.above()).getBlock() instanceof RicePaniclesBlock) {
            return pos.above();
        }
        return pos;
    }
}
