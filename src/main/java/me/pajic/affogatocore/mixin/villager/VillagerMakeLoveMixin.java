package me.pajic.affogatocore.mixin.villager;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.affogatocore.villager.VillagerWeddings;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(VillagerMakeLove.class)
public class VillagerMakeLoveMixin {

    @WrapMethod(method = "isBreedingPossible")
    private boolean requireCouple(Villager myBody, Operation<Boolean> original) {
        return original.call(myBody) && VillagerWeddings.canPairWithBreedTarget(myBody);
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    @ModifyReturnValue(
            method = "breed",
            at = @At("RETURN")
    )
    private Optional<Villager> endEngagement(Optional<Villager> child, ServerLevel level, Villager source, Villager target) {
        if (child.isPresent()) VillagerWeddings.onChildBorn(level, source, target);
        return child;
    }
}
