package me.pajic.affogatocore.performance;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import me.pajic.affogatocore.AffogatoCore;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;

public class UnverifiedMoveTracker {

    private static final int MAX_UNVERIFIED_MOVES = 200;
    private static final int MAX_UNVERIFIED_TICKS = 200;
    private static final double EPSILON = 1.0E-7;

    private final ServerGamePacketListenerImpl listener;
    private final ArrayDeque<UnverifiedMove> moves = new ArrayDeque<>();
    private final Long2IntOpenHashMap ticketedChunks = new Long2IntOpenHashMap();
    private boolean handlingMove;
    private int terrainCorrections;

    public UnverifiedMoveTracker(ServerGamePacketListenerImpl listener) {
        this.listener = listener;
    }

    public void handleMove(double requestedX, double requestedY, double requestedZ, int tickCount, Runnable move) {
        boolean wasHandlingMove = this.handlingMove;
        this.handlingMove = true;
        try {
            this.applyMove(requestedX, requestedY, requestedZ, tickCount, move);
        } finally {
            this.handlingMove = wasHandlingMove;
        }
    }

    private void applyMove(double requestedX, double requestedY, double requestedZ, int tickCount, Runnable move) {
        ServerPlayer player = this.listener.player;
        if (!AffogatoCore.CONFIG.performance.avoidChunkGenerationWaits.get() || !player.isFallFlying() || player.isPassenger()) {
            move.run();
            return;
        }
        ServerLevel level = player.level();
        AABB startBox = player.getBoundingBox();
        Vec3 start = player.position();
        AABB checkedArea = startBox.expandTowards(requestedX - start.x, requestedY - start.y, requestedZ - start.z).inflate(1.0);
        if (ChunkAreas.allChunksLoaded(level.getChunkSource(), checkedArea)) {
            move.run();
            return;
        }
        NonBlockingMovement.enter();
        try {
            move.run();
        } finally {
            NonBlockingMovement.exit();
        }
        if (player.level() != level) return;
        Vec3 moved = player.position().subtract(start);
        if (moved.lengthSqr() > EPSILON * EPSILON) {
            this.queue(new UnverifiedMove(level, startBox, moved, startBox.expandTowards(moved).inflate(1.0), tickCount));
        }
    }

    public void queue(UnverifiedMove move) {
        ChunkAreas.forEachChunk(move.checkedArea(), pos -> {
            if (this.ticketedChunks.addTo(pos.pack(), 1) == 0) {
                move.level().getChunkSource().addTicketWithRadius(ModTicketTypes.UNVERIFIED_MOVE, pos, 0);
            }
        });
        this.moves.addLast(move);
    }

    public void verify(int tickCount) {
        ServerPlayer player = this.listener.player;
        while (!this.moves.isEmpty()) {
            UnverifiedMove move = this.moves.peekFirst();
            if (player.level() != move.level()) {
                this.forget();
                return;
            }
            if (!ChunkAreas.allChunksLoaded(move.level().getChunkSource(), move.checkedArea())) {
                if (this.moves.size() < MAX_UNVERIFIED_MOVES && tickCount - move.queuedAt() < MAX_UNVERIFIED_TICKS) return;
                ChunkAreas.forEachChunk(move.checkedArea(), pos -> move.level().getChunk(pos.x(), pos.z()));
            }
            this.release(this.moves.removeFirst());
            Vec3 allowed = Entity.collideBoundingBox(player, move.movement(), move.startBox(), move.level(), List.of());
            if (allowed.distanceToSqr(move.movement()) > EPSILON * EPSILON) {
                AABB box = move.startBox().move(allowed);
                Vec3 impact = new Vec3((box.minX + box.maxX) / 2.0, box.minY, (box.minZ + box.maxZ) / 2.0);
                this.forget();
                this.terrainCorrections++;
                player.setDeltaMovement(Vec3.ZERO);
                this.listener.teleport(new PositionMoveRotation(impact, Vec3.ZERO, player.getYRot(), player.getXRot()), Set.of());
                return;
            }
        }
    }

    public void onTeleport(PositionMoveRotation destination, Set<Relative> relatives) {
        if (this.handlingMove || this.moves.isEmpty()) return;
        ServerPlayer player = this.listener.player;
        Vec3 target = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(player), destination, relatives).position();
        if (target.distanceToSqr(player.position()) > EPSILON) {
            this.forget();
        }
    }

    public void forget() {
        while (!this.moves.isEmpty()) {
            this.release(this.moves.removeFirst());
        }
    }

    public int size() {
        return this.moves.size();
    }

    public int terrainCorrections() {
        return this.terrainCorrections;
    }

    private void release(UnverifiedMove move) {
        ChunkAreas.forEachChunk(move.checkedArea(), pos -> {
            long key = pos.pack();
            if (this.ticketedChunks.addTo(key, -1) == 1) {
                this.ticketedChunks.remove(key);
                move.level().getChunkSource().removeTicketWithRadius(ModTicketTypes.UNVERIFIED_MOVE, pos, 0);
            }
        });
    }
}
