package me.pajic.affogatocore.gametest;

import me.pajic.affogatocore.AffogatoCore;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;

public class PistonDupeGameTests {

    @GameTest(maxTicks = 60)
    public void pistonsDoNotDuplicateTnt(GameTestHelper helper) {
        boolean original = AffogatoCore.CONFIG.misc.noPistonDuping.get();
        helper.startSequence()
                .thenExecute(() -> {
                    AffogatoCore.CONFIG.misc.noPistonDuping.validateAndSet(false);
                    buildDuper(helper, 2);
                })
                .thenExecuteAfter(10, () -> {
                    int primed = helper.getEntities(EntityTypes.TNT).size();
                    boolean moved = helper.getBlockState(new BlockPos(4, 3, 1)).is(Blocks.TNT);
                    helper.getEntities(EntityTypes.TNT).forEach(Entity::discard);
                    AffogatoCore.CONFIG.misc.noPistonDuping.validateAndSet(true);
                    buildDuper(helper, 6);
                    helper.assertTrue(primed == 1 && moved, "Contraption does not duplicate TNT in vanilla: primed " + primed + ", moved " + moved);
                })
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(helper.getEntities(EntityTypes.TNT).isEmpty(), "TNT was duplicated");
                    helper.assertBlockPresent(Blocks.TNT, new BlockPos(4, 3, 5));
                    helper.assertBlockPresent(Blocks.SLIME_BLOCK, new BlockPos(4, 3, 6));
                    helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, 3, 5));
                    AffogatoCore.CONFIG.misc.noPistonDuping.validateAndSet(original);
                })
                .thenSucceed();
    }

    private static void buildDuper(GameTestHelper helper, int z) {
        for (int x = 2; x <= 3; x++) {
            helper.setBlock(new BlockPos(x, 3, z), Blocks.SLIME_BLOCK);
            helper.setBlock(new BlockPos(x, 4, z), Blocks.SLIME_BLOCK);
        }
        helper.setBlock(new BlockPos(3, 4, z - 1), Blocks.DEAD_TUBE_CORAL_WALL_FAN.defaultBlockState().setValue(BaseCoralWallFanBlock.FACING, Direction.NORTH));
        helper.setBlock(new BlockPos(3, 3, z - 2), Blocks.REDSTONE_BLOCK);
        helper.getLevel().setBlock(
                helper.absolutePos(new BlockPos(3, 3, z - 1)),
                Blocks.TNT.defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE
        );
        helper.setBlock(new BlockPos(1, 3, z), Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(new BlockPos(0, 3, z), Blocks.REDSTONE_BLOCK);
    }
}
