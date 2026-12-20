package me.pajic.affogatocore.performance;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record UnverifiedMove(ServerLevel level, AABB startBox, Vec3 movement, AABB checkedArea, int queuedAt) {}
