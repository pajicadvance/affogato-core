package me.pajic.affogatocore.performance;

import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;

import java.util.function.Consumer;

public class ChunkAreas {

    private ChunkAreas() {}

    public static boolean allChunksLoaded(ServerChunkCache chunkSource, AABB area) {
        int minX = SectionPos.blockToSectionCoord(Mth.floor(area.minX));
        int maxX = SectionPos.blockToSectionCoord(Mth.floor(area.maxX));
        int minZ = SectionPos.blockToSectionCoord(Mth.floor(area.minZ));
        int maxZ = SectionPos.blockToSectionCoord(Mth.floor(area.maxZ));
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (chunkSource.getChunkNow(x, z) == null) return false;
            }
        }
        return true;
    }

    public static void forEachChunk(AABB area, Consumer<ChunkPos> action) {
        int minX = SectionPos.blockToSectionCoord(Mth.floor(area.minX));
        int maxX = SectionPos.blockToSectionCoord(Mth.floor(area.maxX));
        int minZ = SectionPos.blockToSectionCoord(Mth.floor(area.minZ));
        int maxZ = SectionPos.blockToSectionCoord(Mth.floor(area.maxZ));
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                action.accept(new ChunkPos(x, z));
            }
        }
    }
}
