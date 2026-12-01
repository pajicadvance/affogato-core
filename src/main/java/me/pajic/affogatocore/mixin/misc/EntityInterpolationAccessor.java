package me.pajic.affogatocore.mixin.misc;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityInterpolationAccessor {

    @Mutable
    @Accessor("interpolationHandler")
    void setInterpolationHandler(InterpolationHandler interpolationHandler);
}
