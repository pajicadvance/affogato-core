package me.pajic.affogatocore.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.performance.AxisCollisions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(Entity.class)
public class EntityCollisionMixin {

    @WrapMethod(method = "collideBoundingBox(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;")
    private static Vec3 collidePerAxis(
            Entity source,
            Vec3 movement,
            AABB boundingBox,
            Level level,
            List<VoxelShape> entityColliders,
            Operation<Vec3> original
    ) {
        if (!AffogatoCore.CONFIG.performance.fastEntityCollisions.get()) {
            return original.call(source, movement, boundingBox, level, entityColliders);
        }
        return AxisCollisions.collide(source, movement, boundingBox, level, entityColliders);
    }

    @WrapMethod(method = "collideBoundingBox(Lnet/minecraft/world/phys/shapes/CollisionContext;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;")
    private static Vec3 collidePerAxis(
            CollisionContext source,
            Vec3 movement,
            AABB boundingBox,
            Level level,
            List<VoxelShape> entityColliders,
            Operation<Vec3> original
    ) {
        if (!AffogatoCore.CONFIG.performance.fastEntityCollisions.get()) {
            return original.call(source, movement, boundingBox, level, entityColliders);
        }
        return AxisCollisions.collide(source, movement, boundingBox, level, entityColliders);
    }
}
