package me.pajic.affogatocore.mixin.misc;

import me.pajic.affogatocore.AffogatoCore;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecart.class)
public class AbstractMinecartMixin {

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("TAIL"))
    private void restoreOldMinecartInterpolation(EntityType<?> type, Level level, CallbackInfo ci) {
        AbstractMinecart minecart = (AbstractMinecart) (Object) this;
        if (level.isClientSide() && AffogatoCore.CONFIG.misc.smoothOldMinecarts.get() && minecart.getBehavior() instanceof OldMinecartBehavior && minecart.getInterpolation() == InterpolationHandler.NO_OP) {
            ((EntityInterpolationAccessor) minecart).setInterpolationHandler(LinearInterpolationHandler.create(minecart));
        }
    }
}
