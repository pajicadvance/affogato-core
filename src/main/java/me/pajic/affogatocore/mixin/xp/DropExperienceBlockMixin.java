package me.pajic.affogatocore.mixin.xp;

import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.util.BlockXpReplacement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(DropExperienceBlock.class)
public class DropExperienceBlockMixin {

    @ModifyArg(
            method = "spawnAfterBreak",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/DropExperienceBlock;tryDropExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/util/valueproviders/IntProvider;)V"
            ),
            index = 3
    )
    private IntProvider modifyXpRange(IntProvider original, @Local(argsOnly = true, name = "state") BlockState state) {
        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        for (BlockXpReplacement replacement : AffogatoCore.CONFIG.experience.blockXpReplacements.get()) {
            if (replacement.blocks.contains(blockId)) {
                return UniformInt.of(replacement.minXp.get(), replacement.maxXp.get());
            }
        }
        return original;
    }
}
