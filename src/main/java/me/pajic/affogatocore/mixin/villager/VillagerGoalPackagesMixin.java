package me.pajic.affogatocore.mixin.villager;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.pajic.affogatocore.villager.VillagerWeddings;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(VillagerGoalPackages.class)
public class VillagerGoalPackagesMixin {

    @WrapOperation(
            method = "getIdlePackage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/behavior/InteractWith;of(Lnet/minecraft/world/entity/EntityType;ILjava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;FI)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"
            )
    )
    private static BehaviorControl<?> pairCouples(
            EntityType<?> type, int interactionRange, Predicate<?> selfFilter, Predicate<?> targetFilter,
            MemoryModuleType<?> interactionTarget, float speedModifier, int stopDistance,
            Operation<BehaviorControl<?>> original
    ) {
        if (interactionTarget != MemoryModuleType.BREED_TARGET) {
            return original.call(type, interactionRange, selfFilter, targetFilter, interactionTarget, speedModifier, stopDistance);
        }
        return VillagerWeddings.findBreedTarget(speedModifier);
    }
}
