package me.pajic.affogatocore.performance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AxisCollisions {

    private static final double EPSILON = 1.0E-7;
    private static final int SHAPE_REACH = 2;

    private AxisCollisions() {}

    public static Vec3 collide(@Nullable Entity source, Vec3 movement, AABB box, Level level, List<VoxelShape> entityColliders) {
        CollisionContext context = source == null ? CollisionContext.empty() : CollisionContext.of(source);
        VoxelShape border = null;
        if (source != null) {
            WorldBorder worldBorder = level.getWorldBorder();
            if (worldBorder.isInsideCloseToBorder(source, box.expandTowards(movement))) {
                border = worldBorder.getCollisionShape();
            }
        }
        return collide(context, border, movement, box, level, entityColliders);
    }

    public static void addEntityColliders(@Nullable Entity source, Vec3 movement, AABB box, Level level, List<VoxelShape> entityColliders) {
        entityColliders.addAll(level.getEntityCollisions(source, box.expandTowards(movement)));
    }

    public static Vec3 collide(CollisionContext context, Vec3 movement, AABB box, Level level, List<VoxelShape> entityColliders) {
        return collide(context, null, movement, box, level, entityColliders);
    }

    private static Vec3 collide(CollisionContext context, @Nullable VoxelShape border, Vec3 movement, AABB box, Level level, List<VoxelShape> entityColliders) {
        Walker walker = new Walker(context, level);
        Boolean anyCollidersInSweep = null;
        Vec3 resolved = Vec3.ZERO;

        for (Direction.Axis axis : Direction.axisStepOrder(movement)) {
            double distance = movement.get(axis);
            if (distance == 0.0) {
                continue;
            }

            AABB moved = box.move(resolved);
            if (Math.abs(distance) < EPSILON) {
                if (anyCollidersInSweep == null) {
                    anyCollidersInSweep = border != null || !entityColliders.isEmpty() || walker.anyCollision(box.expandTowards(movement));
                }
                resolved = resolved.with(axis, anyCollidersInSweep ? 0.0 : distance);
                continue;
            }

            double collided = distance;
            for (VoxelShape shape : entityColliders) {
                collided = shape.collide(axis, moved, collided);
            }
            if (border != null) {
                collided = border.collide(axis, moved, collided);
            }
            if (Math.abs(collided) >= EPSILON) {
                collided = walker.collideAxis(axis, moved, distance, collided);
            }
            if (Math.abs(collided) < EPSILON) {
                collided = 0.0;
            }
            resolved = resolved.with(axis, collided);
        }

        return resolved;
    }

    private static class Walker {

        private final CollisionContext context;
        private final Level level;
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        private @Nullable BlockGetter cachedChunk;
        private long cachedChunkPos = Long.MIN_VALUE;

        private Walker(CollisionContext context, Level level) {
            this.context = context;
            this.level = level;
        }

        private double collideAxis(Direction.Axis axis, AABB moved, double sweepDistance, double distance) {
            AABB sweep = moved.expandTowards(Vec3.ZERO.with(axis, sweepDistance));
            int x0 = Mth.floor(sweep.minX - EPSILON) - 1;
            int x1 = Mth.floor(sweep.maxX + EPSILON) + 1;
            int y0 = Mth.floor(sweep.minY - EPSILON) - 1;
            int y1 = Mth.floor(sweep.maxY + EPSILON) + 1;
            int z0 = Mth.floor(sweep.minZ - EPSILON) - 1;
            int z1 = Mth.floor(sweep.maxZ + EPSILON) + 1;

            boolean positive = sweepDistance > 0.0;
            int first = positive ? axis.choose(x0, y0, z0) : axis.choose(x1, y1, z1);
            int last = positive ? axis.choose(x1, y1, z1) : axis.choose(x0, y0, z0);
            int step = positive ? 1 : -1;
            double face = positive ? moved.max(axis) : moved.min(axis);

            for (int layer = first; positive ? layer <= last : layer >= last; layer += step) {
                if (positive ? layer - SHAPE_REACH > face + distance + EPSILON : layer + 1 + SHAPE_REACH < face + distance - EPSILON) {
                    break;
                }
                int lx0 = axis == Direction.Axis.X ? layer : x0;
                int lx1 = axis == Direction.Axis.X ? layer : x1;
                int ly0 = axis == Direction.Axis.Y ? layer : y0;
                int ly1 = axis == Direction.Axis.Y ? layer : y1;
                int lz0 = axis == Direction.Axis.Z ? layer : z0;
                int lz1 = axis == Direction.Axis.Z ? layer : z1;

                for (int x = lx0; x <= lx1; x++) {
                    for (int z = lz0; z <= lz1; z++) {
                        BlockGetter chunk = this.getChunk(x, z);
                        if (chunk == null) {
                            continue;
                        }
                        for (int y = ly0; y <= ly1; y++) {
                            int type = (x == x0 || x == x1 ? 1 : 0) + (y == y0 || y == y1 ? 1 : 0) + (z == z0 || z == z1 ? 1 : 0);
                            if (type == 3) {
                                continue;
                            }
                            if (chunk instanceof LevelChunk access) {
                                int sectionIndex = access.getSectionIndex(y);
                                if (sectionIndex < 0 || sectionIndex >= access.getSectionsCount()) {
                                    continue;
                                }
                                if (access.getSection(sectionIndex).hasOnlyAir()) {
                                    y = Math.min(ly1, SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(y)) + 15);
                                    continue;
                                }
                            }
                            this.pos.set(x, y, z);
                            BlockState state = chunk.getBlockState(this.pos);
                            if (type == 1 && !state.hasLargeCollisionShape() || type == 2 && !state.is(Blocks.MOVING_PISTON)) {
                                continue;
                            }
                            VoxelShape shape = this.context.getCollisionShape(state, this.level, this.pos);
                            if (shape.isEmpty()) {
                                continue;
                            }
                            distance = shape.move(this.pos).collide(axis, moved, distance);
                            if (Math.abs(distance) < EPSILON) {
                                return 0.0;
                            }
                        }
                    }
                }
            }
            return distance;
        }

        private boolean anyCollision(AABB box) {
            int x0 = Mth.floor(box.minX - EPSILON) - 1;
            int x1 = Mth.floor(box.maxX + EPSILON) + 1;
            int y0 = Mth.floor(box.minY - EPSILON) - 1;
            int y1 = Mth.floor(box.maxY + EPSILON) + 1;
            int z0 = Mth.floor(box.minZ - EPSILON) - 1;
            int z1 = Mth.floor(box.maxZ + EPSILON) + 1;
            VoxelShape boxShape = null;

            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    BlockGetter chunk = this.getChunk(x, z);
                    if (chunk == null) {
                        continue;
                    }
                    for (int y = y0; y <= y1; y++) {
                        int type = (x == x0 || x == x1 ? 1 : 0) + (y == y0 || y == y1 ? 1 : 0) + (z == z0 || z == z1 ? 1 : 0);
                        if (type == 3) {
                            continue;
                        }
                        if (chunk instanceof LevelChunk access) {
                            int sectionIndex = access.getSectionIndex(y);
                            if (sectionIndex < 0 || sectionIndex >= access.getSectionsCount()) {
                                continue;
                            }
                            if (access.getSection(sectionIndex).hasOnlyAir()) {
                                y = Math.min(y1, SectionPos.sectionToBlockCoord(SectionPos.blockToSectionCoord(y)) + 15);
                                continue;
                            }
                        }
                        this.pos.set(x, y, z);
                        BlockState state = chunk.getBlockState(this.pos);
                        if (type == 1 && !state.hasLargeCollisionShape() || type == 2 && !state.is(Blocks.MOVING_PISTON)) {
                            continue;
                        }
                        VoxelShape shape = this.context.getCollisionShape(state, this.level, this.pos);
                        if (shape == Shapes.block()) {
                            if (box.intersects(x, y, z, x + 1.0, y + 1.0, z + 1.0)) {
                                return true;
                            }
                        } else if (!shape.isEmpty()) {
                            if (boxShape == null) {
                                boxShape = Shapes.create(box);
                            }
                            if (Shapes.joinIsNotEmpty(shape.move(this.pos), boxShape, BooleanOp.AND)) {
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        }

        private @Nullable BlockGetter getChunk(int x, int z) {
            int chunkX = SectionPos.blockToSectionCoord(x);
            int chunkZ = SectionPos.blockToSectionCoord(z);
            long chunkPos = ChunkPos.pack(chunkX, chunkZ);
            if (chunkPos != this.cachedChunkPos) {
                this.cachedChunk = this.level.getChunkForCollisions(chunkX, chunkZ);
                this.cachedChunkPos = chunkPos;
            }
            return this.cachedChunk;
        }
    }
}
