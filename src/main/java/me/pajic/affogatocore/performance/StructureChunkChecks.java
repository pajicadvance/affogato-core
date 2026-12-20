package me.pajic.affogatocore.performance;

import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.mixin.performance.ServerChunkCacheAccessor;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class StructureChunkChecks {

    private StructureChunkChecks() {}

    public static boolean canSkip(LevelAccessor level) {
        return level instanceof ServerLevel serverLevel
                && AffogatoCore.CONFIG.performance.avoidChunkGenerationWaits.get()
                && Thread.currentThread() == ((ServerChunkCacheAccessor) serverLevel.getChunkSource()).callGetMainThread();
    }

    public static boolean wouldWait(LevelAccessor level, int chunkX, int chunkZ, ChunkStatus status) {
        if (!canSkip(level)) return false;
        ChunkHolder holder = ((ServerChunkCacheAccessor) ((ServerLevel) level).getChunkSource()).callGetVisibleChunkIfPresent(ChunkPos.pack(chunkX, chunkZ));
        return holder == null || holder.getChunkIfPresentUnchecked(status) == null;
    }
}
