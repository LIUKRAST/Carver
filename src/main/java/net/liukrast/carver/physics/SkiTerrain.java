package net.liukrast.carver.physics;

import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class SkiTerrain {
    private static final double SAMPLE_OFFSET = 0.75;
    private static final double MAX_RISE = 1.1;
    private static final double MAX_DROP = 2.0;

    private final BlockGetter level;
    private final double refY;
    private final CollisionContext context;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private final Long2DoubleOpenHashMap columns = new Long2DoubleOpenHashMap();

    public SkiTerrain(BlockGetter level, double refY) {
        this(level, refY, CollisionContext.empty());
    }

    public SkiTerrain(Entity entity) {
        this(entity.level(), entity.getY(), CollisionContext.of(entity));
    }

    private SkiTerrain(BlockGetter level, double refY, CollisionContext context) {
        this.level = level;
        this.refY = refY;
        this.context = context;
    }

    public double height(double x, double z) {
        double fx = x - 0.5;
        double fz = z - 0.5;
        int x0 = Mth.floor(fx);
        int z0 = Mth.floor(fz);
        double tx = fx - x0;
        double tz = fz - z0;
        return Mth.lerp2(tx, tz, column(x0, z0), column(x0 + 1, z0), column(x0, z0 + 1), column(x0 + 1, z0 + 1));
    }

    public Vec3 normal(double x, double z, double maxSlope) {
        double gx = (height(x + SAMPLE_OFFSET, z) - height(x - SAMPLE_OFFSET, z)) / (2 * SAMPLE_OFFSET);
        double gz = (height(x, z + SAMPLE_OFFSET) - height(x, z - SAMPLE_OFFSET)) / (2 * SAMPLE_OFFSET);
        double g = Math.sqrt(gx * gx + gz * gz);
        if(g > maxSlope) {
            gx *= maxSlope / g;
            gz *= maxSlope / g;
        }
        return new Vec3(-gx, 1, -gz).normalize();
    }

    private double column(int x, int z) {
        long key = ((long) x << 32) | (z & 0xFFFFFFFFL);
        if(columns.containsKey(key)) return columns.get(key);
        double h = scan(x, z);
        columns.put(key, h);
        return h;
    }

    private double scan(int x, int z) {
        int top = Mth.floor(refY + MAX_RISE);
        int bottom = Mth.floor(refY - MAX_DROP);
        for(int y = top; y >= bottom; y--) {
            pos.set(x, y, z);
            var shape = level.getBlockState(pos).getCollisionShape(level, pos, context);
            if(shape.isEmpty()) continue;
            double h = y + shape.max(Direction.Axis.Y);
            return h > refY + MAX_RISE ? refY : h;
        }
        return refY - MAX_DROP;
    }
}
