package me.pajic.affogatocore.mixin.misc;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.affogatocore.AffogatoCore;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {

    @ModifyReceiver(
            method = "moveBlocks",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/piston/PistonStructureResolver;getToDestroy()Ljava/util/List;"
            )
    )
    private PistonStructureResolver preventPistonDuping(
            PistonStructureResolver resolver,
            @Local(argsOnly = true, name = "level") Level level
    ) {
        if (AffogatoCore.CONFIG.misc.noPistonDuping.get()) {
            for (BlockPos pos : resolver.getToPush().reversed()) {
                if (level.getBlockState(pos).hasBlockEntity()) continue;
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 86);
            }
        }
        return resolver;
    }
}
