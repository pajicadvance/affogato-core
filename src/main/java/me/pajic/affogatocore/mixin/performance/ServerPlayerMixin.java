package me.pajic.affogatocore.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.affogatocore.AffogatoCore;
import me.pajic.affogatocore.performance.NonBlockingMovement;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {

    @WrapMethod(method = "doTick")
    private void tickWithoutWaitingForChunks(Operation<Void> original) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (!AffogatoCore.CONFIG.performance.avoidChunkGenerationWaits.get() || !self.isFallFlying()) {
            original.call();
            return;
        }
        NonBlockingMovement.enter();
        try {
            original.call();
        } finally {
            NonBlockingMovement.exit();
        }
    }
}
