package me.pajic.affogatocore.gametest;

import me.pajic.affogatocore.performance.UnverifiedMove;
import me.pajic.affogatocore.performance.UnverifiedMoveHolder;
import me.pajic.affogatocore.performance.UnverifiedMoveTracker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class UnverifiedMoveGameTests {

    @GameTest
    public void moveThroughTerrainStopsAtImpact(GameTestHelper helper) {
        for (int y = 1; y <= 3; y++) {
            for (int z = 0; z <= 2; z++) {
                helper.setBlock(new BlockPos(5, y, z), Blocks.STONE);
            }
        }
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            Vec3 start = helper.absoluteVec(new Vec3(1.5, 1.0, 1.5));
            Vec3 movement = new Vec3(10.0, 0.0, 0.0);
            UnverifiedMoveTracker moves = queueMove(player, start, movement);
            moves.verify(0);
            double expectedX = helper.absolutePos(new BlockPos(5, 1, 0)).getX() - player.getBbWidth() / 2.0;
            helper.assertTrue(moves.terrainCorrections() == 1, "Expected one terrain correction, got " + moves.terrainCorrections());
            helper.assertTrue(moves.size() == 0, "Expected no unverified moves left, got " + moves.size());
            helper.assertTrue(Math.abs(player.getX() - expectedX) < 1.0E-6, "Expected player at x " + expectedX + ", got " + player.getX());
            helper.assertTrue(Math.abs(player.getY() - start.y) < 1.0E-6 && Math.abs(player.getZ() - start.z) < 1.0E-6, "Player left the flight line: " + player.position());
            helper.assertTrue(player.getDeltaMovement().equals(Vec3.ZERO), "Expected velocity to be cleared, got " + player.getDeltaMovement());
        } finally {
            player.connection.disconnect(Component.empty());
        }
        helper.succeed();
    }

    @GameTest
    public void moveThroughOpenAirIsKept(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        try {
            Vec3 start = helper.absoluteVec(new Vec3(1.5, 1.0, 1.5));
            Vec3 movement = new Vec3(5.0, 0.0, 0.0);
            UnverifiedMoveTracker moves = queueMove(player, start, movement);
            moves.verify(0);
            Vec3 end = start.add(movement);
            helper.assertTrue(moves.terrainCorrections() == 0, "Expected no terrain correction, got " + moves.terrainCorrections());
            helper.assertTrue(moves.size() == 0, "Expected no unverified moves left, got " + moves.size());
            helper.assertTrue(player.position().distanceTo(end) < 1.0E-6, "Expected player at " + end + ", got " + player.position());
        } finally {
            player.connection.disconnect(Component.empty());
        }
        helper.succeed();
    }

    private static UnverifiedMoveTracker queueMove(ServerPlayer player, Vec3 start, Vec3 movement) {
        player.setPos(start);
        AABB startBox = player.getBoundingBox();
        player.setPos(start.add(movement));
        UnverifiedMoveTracker moves = ((UnverifiedMoveHolder) player.connection).ac$unverifiedMoveTracker();
        moves.queue(new UnverifiedMove(player.level(), startBox, movement, startBox.expandTowards(movement).inflate(1.0), 0));
        return moves;
    }
}
