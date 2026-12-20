package me.pajic.affogatocore.mixin.performance;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerChunkCache.class)
public interface ServerChunkCacheAccessor {

    @Accessor("mainThread")
    Thread callGetMainThread();

    @Invoker("getVisibleChunkIfPresent")
    @Nullable ChunkHolder callGetVisibleChunkIfPresent(long key);
}
