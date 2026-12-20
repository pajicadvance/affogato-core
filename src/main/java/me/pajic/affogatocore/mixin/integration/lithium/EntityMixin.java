package me.pajic.affogatocore.mixin.integration.lithium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.performance.AxisCollisions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@IfModLoaded("lithium")
@Mixin(value = Entity.class, priority = 1500)
public class EntityMixin {

    @WrapMethod(
            method = "lithium$CollideMovement(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;Lcom/llamalad7/mixinextras/sugar/ref/LocalBooleanRef;)Lnet/minecraft/world/phys/Vec3;",
            require = 0
    )
    private static Vec3 collidePerAxis(
            @Nullable Entity entity,
            Vec3 movement,
            AABB boundingBox,
            Level level,
            List<VoxelShape> entityColliders,
            @Nullable LocalBooleanRef requireAddEntities,
            Operation<Vec3> original
    ) {
        if (!AffogatoCore.CONFIG.performance.fastEntityCollisions.get()) {
            return original.call(entity, movement, boundingBox, level, entityColliders, requireAddEntities);
        }
        if (requireAddEntities != null && requireAddEntities.get()) {
            requireAddEntities.set(false);
            AxisCollisions.addEntityColliders(entity, movement, boundingBox, level, entityColliders);
        }
        return AxisCollisions.collide(entity, movement, boundingBox, level, entityColliders);
    }
}
