package me.pajic.affogatocore.mixin.villager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.affogatocore.villager.VillagerWeddings;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Villager.class)
public class VillagerMixin {

    @WrapMethod(method = "canBreed")
    private boolean requireEngagement(Operation<Boolean> original) {
        Villager self = (Villager) (Object) this;
        return original.call() && VillagerWeddings.canBreed(self);
    }
}
