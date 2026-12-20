package me.pajic.affogatocore.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import me.pajic.affogatocore.performance.StructureChunkChecks;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

@Mixin(StructureManager.class)
public class StructureManagerMixin {

    @Shadow @Final private LevelAccessor level;

    @WrapMethod(method = "startsForStructure(IILjava/util/function/Predicate;)Ljava/util/List;")
    private List<StructureStart> skipUngeneratedChunk(int sectionX, int sectionZ, Predicate<Structure> matcher, Operation<List<StructureStart>> original) {
        if (StructureChunkChecks.wouldWait(this.level, sectionX, sectionZ, ChunkStatus.STRUCTURE_REFERENCES)) return List.of();
        return original.call(sectionX, sectionZ, matcher);
    }

    @WrapMethod(method = "startsForStructure(IILnet/minecraft/world/level/levelgen/structure/Structure;)Ljava/util/List;")
    private List<StructureStart> skipUngeneratedChunk(int sectionX, int sectionZ, Structure structure, Operation<List<StructureStart>> original) {
        if (StructureChunkChecks.wouldWait(this.level, sectionX, sectionZ, ChunkStatus.STRUCTURE_REFERENCES)) return List.of();
        return original.call(sectionX, sectionZ, structure);
    }

    @WrapMethod(method = "getAllStructuresAt(III)Ljava/util/Map;")
    private Map<Structure, LongSet> skipUngeneratedChunk(int x, int y, int z, Operation<Map<Structure, LongSet>> original) {
        if (StructureChunkChecks.wouldWait(this.level, SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z), ChunkStatus.STRUCTURE_REFERENCES)) return Map.of();
        return original.call(x, y, z);
    }

    @WrapMethod(method = "fillStartsForStructure")
    private void skipUngeneratedStarts(Structure structure, LongSet referencesForStructure, Consumer<StructureStart> consumer, Operation<Void> original) {
        if (!StructureChunkChecks.canSkip(this.level)) {
            original.call(structure, referencesForStructure, consumer);
            return;
        }
        LongSet available = null;
        for (long key : referencesForStructure) {
            ChunkPos pos = ChunkPos.unpack(key);
            if (StructureChunkChecks.wouldWait(this.level, pos.x(), pos.z(), ChunkStatus.STRUCTURE_STARTS)) {
                if (available == null) available = new LongOpenHashSet(referencesForStructure);
                available.remove(key);
            }
        }
        original.call(structure, available != null ? available : referencesForStructure, consumer);
    }
}
