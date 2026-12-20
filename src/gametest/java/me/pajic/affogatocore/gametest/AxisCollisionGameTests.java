package me.pajic.affogatocore.gametest;

import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.pajic.affogatocore.AffogatoCore;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AxisCollisionGameTests {

    private static final Logger LOGGER = LoggerFactory.getLogger("AffogatoCoreGameTest");

    private static final Block[] PALETTE = {
            Blocks.STONE, Blocks.OAK_FENCE, Blocks.COBBLESTONE_WALL, Blocks.STONE_SLAB, Blocks.OAK_STAIRS,
            Blocks.SNOW, Blocks.SCAFFOLDING, Blocks.LANTERN, Blocks.IRON_CHAIN, Blocks.HOPPER, Blocks.ANVIL,
            Blocks.END_ROD, Blocks.BAMBOO, Blocks.POINTED_DRIPSTONE, Blocks.OAK_TRAPDOOR, Blocks.IRON_BARS,
            Blocks.POWDER_SNOW, Blocks.CACTUS, Blocks.SOUL_SAND, Blocks.OAK_DOOR, Blocks.CHEST, Blocks.BREWING_STAND
    };

    public AxisCollisionGameTests() {
        AffogatoCore.CONFIG.performance.fastEntityCollisions.validateAndSet(true);
    }

    @GameTest
    public void randomizedParityWithVanilla(GameTestHelper helper) {
        Random random = new Random(260743L);
        fillRandomTerrain(helper, random, 0.45);
        Entity entity = helper.spawn(EntityTypes.ARMOR_STAND, new BlockPos(1, 2, 1));
        AABB bounds = helper.getBounds();
        ServerLevel level = helper.getLevel();

        int cases = 0;
        for (int i = 0; i < 20000; i++) {
            AABB box = randomBox(random, bounds);
            Vec3 movement = randomMovement(random);
            List<VoxelShape> entityColliders = random.nextInt(8) == 0 ? List.of(Shapes.create(randomBox(random, bounds))) : List.of();

            Vec3 expected = vanillaCollide(entity, movement, box, level, entityColliders);
            Vec3 actual = Entity.collideBoundingBox(entity, movement, box, level, entityColliders);
            assertSame(helper, expected, actual, "entity", box, movement);

            Vec3 expectedNull = vanillaCollide((Entity) null, movement, box, level, entityColliders);
            Vec3 actualNull = Entity.collideBoundingBox((Entity) null, movement, box, level, entityColliders);
            assertSame(helper, expectedNull, actualNull, "null entity", box, movement);

            CollisionContext context = CollisionContext.of(entity);
            Vec3 expectedContext = vanillaCollide(context, movement, box, level, entityColliders);
            Vec3 actualContext = Entity.collideBoundingBox(context, movement, box, level, entityColliders);
            assertSame(helper, expectedContext, actualContext, "context", box, movement);
            cases += 3;
        }
        LOGGER.info("Axis collision parity: {} cases matched vanilla", cases);
        helper.succeed();
    }

    @GameTest
    public void worldBorderParityWithVanilla(GameTestHelper helper) {
        Random random = new Random(1L);
        fillRandomTerrain(helper, random, 0.2);
        ServerLevel level = helper.getLevel();
        WorldBorder border = level.getWorldBorder();
        double oldX = border.getCenterX();
        double oldZ = border.getCenterZ();
        double oldSize = border.getSize();
        AABB bounds = helper.getBounds();
        try {
            border.setCenter(bounds.getCenter().x, bounds.getCenter().z);
            border.setSize(5.0);
            Entity entity = helper.spawn(EntityTypes.ARMOR_STAND, new BlockPos(3, 2, 3));
            for (int i = 0; i < 5000; i++) {
                AABB box = randomBox(random, bounds);
                entity.setPos(box.getBottomCenter());
                Vec3 movement = randomMovement(random);
                Vec3 expected = vanillaCollide(entity, movement, box, level, List.of());
                Vec3 actual = Entity.collideBoundingBox(entity, movement, box, level, List.of());
                assertSame(helper, expected, actual, "border", box, movement);
            }
        } finally {
            border.setCenter(oldX, oldZ);
            border.setSize(oldSize);
        }
        helper.succeed();
    }

    @GameTest
    public void fastTntMatchesVanillaAndIsFaster(GameTestHelper helper) {
        fillRandomTerrain(helper, new Random(7L), 0.3);
        ServerLevel level = helper.getLevel();
        Entity tnt = helper.spawn(EntityTypes.TNT, new BlockPos(3, 3, 3));
        tnt.setNoGravity(true);
        AABB box = tnt.getBoundingBox();
        Vec3[] movements = {
                new Vec3(1000.0, 100.0, 1000.0),
                new Vec3(-1000.0, -100.0, 300.0),
                new Vec3(200.0, -2.0, -600.0)
        };
        for (Vec3 movement : movements) {
            long start = System.nanoTime();
            Vec3 expected = vanillaCollide(tnt, movement, box, level, List.of());
            long vanillaNanos = System.nanoTime() - start;
            start = System.nanoTime();
            Vec3 actual = Entity.collideBoundingBox(tnt, movement, box, level, List.of());
            long patchedNanos = System.nanoTime() - start;
            assertSame(helper, expected, actual, "tnt", box, movement);
            LOGGER.info("Axis collision TNT {}: vanilla {} ms, per-axis {} ms, result {}", movement, vanillaNanos / 1_000_000.0, patchedNanos / 1_000_000.0, actual);
            helper.assertTrue(patchedNanos * 10 < vanillaNanos, "Per-axis collision was not at least 10x faster for " + movement + ": " + patchedNanos + " ns vs " + vanillaNanos + " ns");
        }
        tnt.discard();
        helper.succeed();
    }

    @GameTest
    public void longMovesThroughEmptyAndUnloadedSpaceMatchVanilla(GameTestHelper helper) {
        fillRandomTerrain(helper, new Random(11L), 0.3);
        ServerLevel level = helper.getLevel();
        Entity tnt = helper.spawn(EntityTypes.TNT, new BlockPos(3, 3, 3));
        tnt.setNoGravity(true);
        AABB inside = tnt.getBoundingBox();
        AABB above = inside.move(0.0, helper.getBounds().getYsize() + 2.0, 0.0);
        Vec3[] movements = {
                new Vec3(0.0, 400.0, 0.0),
                new Vec3(0.0, -400.0, 0.0),
                new Vec3(1500.0, 0.0, 0.0),
                new Vec3(0.0, 0.5, -1500.0),
                new Vec3(-700.0, 30.0, 700.0),
                new Vec3(5.0E-8, -300.0, 900.0),
                new Vec3(900.0, -3.0E-8, -900.0),
                new Vec3(-0.3, -250.0, -0.3)
        };
        int cases = 0;
        for (AABB box : new AABB[]{inside, above}) {
            for (Vec3 movement : movements) {
                Vec3 expected = vanillaCollide(tnt, movement, box, level, List.of());
                Vec3 actual = Entity.collideBoundingBox(tnt, movement, box, level, List.of());
                assertSame(helper, expected, actual, "long move", box, movement);
                Vec3 expectedContext = vanillaCollide(CollisionContext.empty(), movement, box, level, List.of());
                Vec3 actualContext = Entity.collideBoundingBox(CollisionContext.empty(), movement, box, level, List.of());
                assertSame(helper, expectedContext, actualContext, "long move context", box, movement);
                cases += 2;
            }
        }
        LOGGER.info("Axis collision long moves: {} cases matched vanilla", cases);
        tnt.discard();
        helper.succeed();
    }

    @GameTest
    public void configToggleRestoresVanillaPath(GameTestHelper helper) {
        fillRandomTerrain(helper, new Random(3L), 0.3);
        ServerLevel level = helper.getLevel();
        Entity tnt = helper.spawn(EntityTypes.TNT, new BlockPos(3, 3, 3));
        tnt.setNoGravity(true);
        AABB box = tnt.getBoundingBox();
        Vec3 movement = new Vec3(800.0, 80.0, 800.0);
        ValidatedBoolean option = AffogatoCore.CONFIG.performance.fastEntityCollisions;
        boolean previous = option.get();
        try {
            option.validateAndSet(true);
            long start = System.nanoTime();
            Vec3 fast = Entity.collideBoundingBox(tnt, movement, box, level, List.of());
            long fastNanos = System.nanoTime() - start;
            option.validateAndSet(false);
            start = System.nanoTime();
            Vec3 slow = Entity.collideBoundingBox(tnt, movement, box, level, List.of());
            long slowNanos = System.nanoTime() - start;
            assertSame(helper, slow, fast, "toggle", box, movement);
            LOGGER.info("Axis collision toggle: enabled {} ms, disabled {} ms", fastNanos / 1_000_000.0, slowNanos / 1_000_000.0);
            helper.assertTrue(fastNanos * 10 < slowNanos, "Disabling fastEntityCollisions did not fall back to the vanilla path: " + fastNanos + " ns vs " + slowNanos + " ns");
        } finally {
            option.validateAndSet(previous);
        }
        tnt.discard();
        helper.succeed();
    }

    @GameTest
    public void tntEntityMovesLikeVanilla(GameTestHelper helper) {
        helper.setBlock(new BlockPos(6, 2, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 6, 3), Blocks.OAK_FENCE);
        Entity tnt = helper.spawn(EntityTypes.TNT, new BlockPos(3, 2, 3));
        tnt.setNoGravity(true);
        Vec3 startPos = tnt.position();
        tnt.setDeltaMovement(500.0, 0.0, 0.0);
        AABB box = tnt.getBoundingBox();
        Vec3 expected = vanillaCollide(tnt, tnt.getDeltaMovement(), box, helper.getLevel(), List.of());
        tnt.move(MoverType.SELF, tnt.getDeltaMovement());
        assertSame(helper, expected, tnt.position().subtract(startPos), "tnt move", box, new Vec3(500.0, 0.0, 0.0));
        helper.assertTrue(tnt.horizontalCollision, "TNT did not report a horizontal collision");
        tnt.discard();
        helper.succeed();
    }

    @GameTest
    public void fastEntityMoveUsesPerAxisCollisions(GameTestHelper helper) {
        fillRandomTerrain(helper, new Random(13L), 0.3);
        Entity tnt = helper.spawn(EntityTypes.TNT, new BlockPos(3, 3, 3));
        tnt.setNoGravity(true);
        Vec3 startPos = tnt.position();
        Vec3 movement = new Vec3(800.0, 80.0, 800.0);
        ValidatedBoolean option = AffogatoCore.CONFIG.performance.fastEntityCollisions;
        boolean previous = option.get();
        try {
            option.validateAndSet(false);
            long slowNanos = Long.MAX_VALUE;
            Vec3 slow = startPos;
            for (int i = 0; i < 5; i++) {
                tnt.setPos(startPos);
                long start = System.nanoTime();
                tnt.move(MoverType.SELF, movement);
                slowNanos = Math.min(slowNanos, System.nanoTime() - start);
                slow = tnt.position();
            }
            option.validateAndSet(true);
            long fastNanos = Long.MAX_VALUE;
            Vec3 fast = startPos;
            for (int i = 0; i < 5; i++) {
                tnt.setPos(startPos);
                long start = System.nanoTime();
                tnt.move(MoverType.SELF, movement);
                fastNanos = Math.min(fastNanos, System.nanoTime() - start);
                fast = tnt.position();
            }
            assertSame(helper, slow, fast, "entity move", tnt.getBoundingBox(), movement);
            LOGGER.info("Axis collision entity move: enabled {} ms, disabled {} ms", fastNanos / 1_000_000.0, slowNanos / 1_000_000.0);
            helper.assertTrue(fastNanos * 4 < slowNanos, "Entity.move did not use per-axis collisions: " + fastNanos + " ns vs " + slowNanos + " ns");
        } finally {
            option.validateAndSet(previous);
        }
        tnt.discard();
        helper.succeed();
    }

    @GameTest
    public void entityMoveCollidesWithEntities(GameTestHelper helper) {
        helper.spawn(EntityTypes.SHULKER, new BlockPos(6, 2, 3)).setNoAi(true);
        Entity tnt = helper.spawn(EntityTypes.TNT, new BlockPos(2, 2, 3));
        tnt.setNoGravity(true);
        Vec3 startPos = tnt.position();
        Vec3 movement = new Vec3(10.0, 0.0, 0.0);
        ValidatedBoolean option = AffogatoCore.CONFIG.performance.fastEntityCollisions;
        boolean previous = option.get();
        try {
            option.validateAndSet(false);
            tnt.move(MoverType.SELF, movement);
            Vec3 expected = tnt.position();
            tnt.setPos(startPos);
            option.validateAndSet(true);
            tnt.move(MoverType.SELF, movement);
            assertSame(helper, expected, tnt.position(), "entity collider", tnt.getBoundingBox(), movement);
            helper.assertTrue(tnt.position().x < startPos.x + 4.0, "TNT moved through the shulker: " + tnt.position());
        } finally {
            option.validateAndSet(previous);
        }
        tnt.discard();
        helper.succeed();
    }

    private static void fillRandomTerrain(GameTestHelper helper, Random random, double density) {
        AABB bounds = helper.getBounds();
        int sizeX = (int) bounds.getXsize();
        int sizeY = (int) bounds.getYsize();
        int sizeZ = (int) bounds.getZsize();
        for (int x = 0; x < sizeX; x++) {
            for (int y = 1; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    if (random.nextDouble() < density) {
                        BlockState state = PALETTE[random.nextInt(PALETTE.length)].defaultBlockState();
                        helper.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private static AABB randomBox(Random random, AABB bounds) {
        double w = pick(random, 0.25, 0.6, 0.98, 1.0, 1.4, 2.0) * (random.nextBoolean() ? 1.0 : 0.5 + random.nextDouble());
        double h = pick(random, 0.25, 0.5, 0.98, 1.8, 1.95, 3.0) * (random.nextBoolean() ? 1.0 : 0.5 + random.nextDouble());
        double x = coord(random, bounds.minX, bounds.maxX - w);
        double y = coord(random, bounds.minY + 1.0, bounds.maxY - h);
        double z = coord(random, bounds.minZ, bounds.maxZ - w);
        return new AABB(x, y, z, x + w, y + h, z + w);
    }

    private static double coord(Random random, double min, double max) {
        double value = min + random.nextDouble() * (max - min);
        return switch (random.nextInt(4)) {
            case 0 -> Math.floor(value);
            case 1 -> Math.floor(value * 2.0) / 2.0;
            case 2 -> Math.floor(value * 16.0) / 16.0;
            default -> value;
        };
    }

    private static Vec3 randomMovement(Random random) {
        return new Vec3(component(random), component(random), component(random));
    }

    private static double component(Random random) {
        double sign = random.nextBoolean() ? 1.0 : -1.0;
        return switch (random.nextInt(8)) {
            case 0 -> 0.0;
            case 1 -> sign * random.nextDouble() * 1.0E-7;
            case 2 -> sign * random.nextDouble() * 0.1;
            case 3 -> sign * random.nextDouble();
            case 4 -> sign * random.nextDouble() * 4.0;
            case 5 -> sign * random.nextDouble() * 16.0;
            case 6 -> sign * pick(random, 0.5, 1.0, 2.0, 3.0);
            default -> sign * random.nextDouble() * 64.0;
        };
    }

    private static double pick(Random random, double... values) {
        return values[random.nextInt(values.length)];
    }

    private static void assertSame(GameTestHelper helper, Vec3 expected, Vec3 actual, String kind, AABB box, Vec3 movement) {
        if (Double.compare(expected.x, actual.x) != 0 || Double.compare(expected.y, actual.y) != 0 || Double.compare(expected.z, actual.z) != 0) {
            helper.fail("Collision mismatch (" + kind + ") box=" + box + " movement=" + movement + " vanilla=" + expected + " per-axis=" + actual);
        }
    }

    private static Vec3 vanillaCollide(@Nullable Entity source, Vec3 movement, AABB box, Level level, List<VoxelShape> entityColliders) {
        AABB sweep = box.expandTowards(movement);
        List<VoxelShape> shapes = new ArrayList<>(entityColliders);
        WorldBorder border = level.getWorldBorder();
        if (source != null && border.isInsideCloseToBorder(source, sweep)) {
            shapes.add(border.getCollisionShape());
        }
        level.getBlockCollisions(source, sweep).forEach(shapes::add);
        return vanillaCollideWithShapes(movement, box, shapes);
    }

    private static Vec3 vanillaCollide(CollisionContext context, Vec3 movement, AABB box, Level level, List<VoxelShape> entityColliders) {
        List<VoxelShape> shapes = new ArrayList<>(entityColliders);
        level.getBlockCollisionsFromContext(context, box.expandTowards(movement)).forEach(shapes::add);
        return vanillaCollideWithShapes(movement, box, shapes);
    }

    private static Vec3 vanillaCollideWithShapes(Vec3 movement, AABB box, List<VoxelShape> shapes) {
        if (shapes.isEmpty()) {
            return movement;
        }
        Vec3 resolved = Vec3.ZERO;
        for (Direction.Axis axis : Direction.axisStepOrder(movement)) {
            double distance = movement.get(axis);
            if (distance != 0.0) {
                resolved = resolved.with(axis, Shapes.collide(axis, box.move(resolved), shapes, distance));
            }
        }
        return resolved;
    }
}
