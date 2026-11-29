package me.pajic.affogatocore.mixin.misc;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.pajic.affogatocore.AffogatoCore;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {

    @ModifyExpressionValue(
            method = "addEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/EntityType;updateInterval()I"
            )
    )
    private int updateOldMinecartsEveryTick(int original, @Local(argsOnly = true, name = "entity") Entity entity) {
        if (
                AffogatoCore.CONFIG.misc.oldMinecartsUpdateEveryTick.get() &&
                entity instanceof AbstractMinecart minecart &&
                !(minecart.getBehavior() instanceof NewMinecartBehavior)
        ) return 1;
        return original;
    }
}
