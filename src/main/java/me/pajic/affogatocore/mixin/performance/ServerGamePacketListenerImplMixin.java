package me.pajic.affogatocore.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.pajic.affogatocore.performance.UnverifiedMoveHolder;
import me.pajic.affogatocore.performance.UnverifiedMoveTracker;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin implements UnverifiedMoveHolder {

    @Unique
    private final UnverifiedMoveTracker ac$unverifiedMoveTracker = new UnverifiedMoveTracker((ServerGamePacketListenerImpl) (Object) this);

    @Shadow
    private int tickCount;

    @WrapMethod(method = "handlePlayerPositionChange")
    private void moveWithoutWaitingForChunks(
            double requestedX, double requestedY, double requestedZ,
            float requestedYRot, float requestedXRot,
            boolean isOnGround,
            boolean horizontalCollision,
            Operation<Void> original
    ) {
        ac$unverifiedMoveTracker.handleMove(requestedX, requestedY, requestedZ, tickCount, () -> original.call(
                requestedX, requestedY, requestedZ, requestedYRot, requestedXRot, isOnGround, horizontalCollision
        ));
    }

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void verifyMovesThroughLoadedChunks(CallbackInfo ci) {
        ac$unverifiedMoveTracker.verify(tickCount);
    }

    @Inject(
            method = "teleport(Lnet/minecraft/world/entity/PositionMoveRotation;Ljava/util/Set;)V",
            at = @At("HEAD")
    )
    private void forgetMovesOnTeleport(PositionMoveRotation destination, Set<Relative> relatives, CallbackInfo ci) {
        ac$unverifiedMoveTracker.onTeleport(destination, relatives);
    }

    @Inject(
            method = "onDisconnect",
            at = @At("TAIL")
    )
    private void forgetMovesOnDisconnect(DisconnectionDetails details, CallbackInfo ci) {
        ac$unverifiedMoveTracker.forget();
    }

    @Override
    public UnverifiedMoveTracker ac$unverifiedMoveTracker() {
        return ac$unverifiedMoveTracker;
    }
}
