package com.yarox.optimized;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Conservative client-side entity occlusion test.
 *
 * The entity is considered hidden only when all sample rays hit blocks whose
 * states report that they are solid-rendering. Any miss, transparent/non-occluding
 * hit, missing level, or exception falls back to rendering the entity.
 */
public final class EntityOcclusionCuller {
    private static final int MIN_DISTANCE_BLOCKS = 12;
    private static final int MAX_CACHE_ENTRIES = 4096;
    private static final Map<Integer, CacheEntry> CACHE = new HashMap<>();
    private static Level cachedLevel;
    private static long budgetGameTime = Long.MIN_VALUE;
    private static int checksThisTick;

    private EntityOcclusionCuller() {
    }

    /** Clears world-specific visibility data on disconnect or world change. */
    public static void clear() {
        CACHE.clear();
        cachedLevel = null;
        budgetGameTime = Long.MIN_VALUE;
        checksThisTick = 0;
    }

    public static boolean isOccluded(Entity entity, double cameraX, double cameraY,
                                     double cameraZ, long gameTime, int maxChecksPerTick) {
        Level level = entity.level();
        if (level == null || entity.isRemoved()) {
            return false;
        }

        if (cachedLevel != level) {
            CACHE.clear();
            cachedLevel = level;
        }

        double dx = entity.getX() - cameraX;
        double dy = entity.getY() + entity.getBbHeight() * 0.5 - cameraY;
        double dz = entity.getZ() - cameraZ;
        if (dx * dx + dy * dy + dz * dz < (double) MIN_DISTANCE_BLOCKS * MIN_DISTANCE_BLOCKS) {
            return false;
        }

        int id = entity.getId();
        CacheEntry cached = CACHE.get(id);
        if (cached != null && cached.matches(entity, cameraX, cameraY, cameraZ, gameTime)) {
            return cached.occluded;
        }

        // Bound CPU ray-casting work per game tick. When the budget is exhausted,
        // keep uncached entities visible rather than risking a frame-time spike.
        if (budgetGameTime != gameTime) {
            budgetGameTime = gameTime;
            checksThisTick = 0;
        }
        if (maxChecksPerTick <= 0 || checksThisTick >= maxChecksPerTick) {
            return false;
        }
        checksThisTick++;

        final boolean occluded;
        try {
            occluded = testVisibility(entity, level, cameraX, cameraY, cameraZ);
        } catch (RuntimeException exception) {
            // A failed ray query must never make an entity disappear or crash rendering.
            return false;
        }
        if (cached == null) {
            cached = new CacheEntry();
            CACHE.put(id, cached);
        }
        cached.update(entity, cameraX, cameraY, cameraZ, gameTime, occluded);

        if (CACHE.size() > MAX_CACHE_ENTRIES) {
            Iterator<Map.Entry<Integer, CacheEntry>> iterator = CACHE.entrySet().iterator();
            int removeCount = CACHE.size() - MAX_CACHE_ENTRIES / 2;
            while (iterator.hasNext() && removeCount-- > 0) {
                iterator.next();
                iterator.remove();
            }
        }
        return occluded;
    }

    private static boolean testVisibility(Entity entity, Level level,
                                          double cameraX, double cameraY, double cameraZ) {
        AABB box = entity.getBoundingBox();
        double width = Math.max(0.02, box.maxX - box.minX);
        double depth = Math.max(0.02, box.maxZ - box.minZ);
        double height = Math.max(0.02, box.maxY - box.minY);
        double centerX = (box.minX + box.maxX) * 0.5;
        double centerY = (box.minY + box.maxY) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;

        // All points must be blocked. If even one is visible, keep rendering.
        return blocked(entity, level, cameraX, cameraY, cameraZ, centerX, centerY, centerZ)
                && blocked(entity, level, cameraX, cameraY, cameraZ, centerX, box.minY + height * 0.15, centerZ)
                && blocked(entity, level, cameraX, cameraY, cameraZ, centerX, box.maxY - height * 0.15, centerZ)
                && blocked(entity, level, cameraX, cameraY, cameraZ, box.minX + width * 0.15, centerY, centerZ)
                && blocked(entity, level, cameraX, cameraY, cameraZ, box.maxX - width * 0.15, centerY, centerZ)
                && blocked(entity, level, cameraX, cameraY, cameraZ, centerX, centerY, box.minZ + depth * 0.15)
                && blocked(entity, level, cameraX, cameraY, cameraZ, centerX, centerY, box.maxZ - depth * 0.15);
    }

    private static boolean blocked(Entity entity, Level level,
                                   double cameraX, double cameraY, double cameraZ,
                                   double targetX, double targetY, double targetZ) {
        Vec3 from = new Vec3(cameraX, cameraY, cameraZ);
        Vec3 to = new Vec3(targetX, targetY, targetZ);
        if (from.distanceToSqr(to) < 0.0001) {
            return false;
        }

        var hit = level.clip(new ClipContext(
                from, to,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                entity
        ));

        if (hit.getType() == HitResult.Type.MISS) {
            return false;
        }

        // Glass, leaves and other non-occluding collision shapes must not hide
        // an entity. Treat such hits as visible (safe false negative).
        return level.getBlockState(hit.getBlockPos()).isSolidRender();
    }

    private static int quantize(double value) {
        return (int) Math.floor(value * 4.0);
    }

    private static final class CacheEntry {
        private int entityX;
        private int entityY;
        private int entityZ;
        private int cameraX;
        private int cameraY;
        private int cameraZ;
        private long gameTime;
        private boolean occluded;

        private boolean matches(Entity entity, double camX, double camY, double camZ, long time) {
            return this.gameTime == time
                    && this.entityX == quantize(entity.getX())
                    && this.entityY == quantize(entity.getY())
                    && this.entityZ == quantize(entity.getZ())
                    && this.cameraX == quantize(camX)
                    && this.cameraY == quantize(camY)
                    && this.cameraZ == quantize(camZ);
        }

        private void update(Entity entity, double camX, double camY, double camZ,
                            long time, boolean hidden) {
            this.entityX = quantize(entity.getX());
            this.entityY = quantize(entity.getY());
            this.entityZ = quantize(entity.getZ());
            this.cameraX = quantize(camX);
            this.cameraY = quantize(camY);
            this.cameraZ = quantize(camZ);
            this.gameTime = time;
            this.occluded = hidden;
        }
    }
}
