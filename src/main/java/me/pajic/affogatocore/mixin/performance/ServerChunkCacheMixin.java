package me.pajic.affogatocore.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.performance.NonBlockingMovement;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerChunkCache.class)
public class ServerChunkCacheMixin {

    @WrapMethod(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;")
    private @Nullable ChunkAccess getChunkWithoutWaiting(
            int x, int z, ChunkStatus targetStatus, boolean loadOrGenerate, Operation<ChunkAccess> original
    ) {
        ServerChunkCache self = (ServerChunkCache) (Object) this;
        if (
                Thread.currentThread() != ((ServerChunkCacheAccessor) self).callGetMainThread() ||
                !AffogatoCore.CONFIG.performance.avoidChunkGenerationWaits.get()
        ) {
            return original.call(x, z, targetStatus, loadOrGenerate);
        }
        if (!loadOrGenerate) {
            ChunkHolder holder = ((ServerChunkCacheAccessor) self).callGetVisibleChunkIfPresent(ChunkPos.pack(x, z));
            return holder != null ? holder.getChunkIfPresent(targetStatus) : null;
        }
        if (!NonBlockingMovement.active()) {
            return original.call(x, z, targetStatus, loadOrGenerate);
        }
        LevelChunk chunk = self.getChunkNow(x, z);
        if (chunk != null) {
            return chunk;
        }
        return new EmptyLevelChunk(
                self.getLevel(),
                new ChunkPos(x, z),
                self.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS)
        );
    }
}
