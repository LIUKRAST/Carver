package net.liukrast.carver.client.trail;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiSurface;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.liukrast.carver.world.entity.SledEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SkiTrails {
    private static final ResourceLocation ATLAS = CarverConstants.id("dynamic/ski_trails");
    private static final RenderType RENDER_TYPE = RenderType.entityShadow(ATLAS);
    private static final int ATLAS_SIZE = 2048;
    private static final int SLOTS_PER_ROW = ATLAS_SIZE / 16;
    public static final int MAX_CELLS = SLOTS_PER_ROW * SLOTS_PER_ROW;

    private static final double RANGE = 96;
    private static final double MAX_STEP = 3;
    private static final double MIN_MOTION = 1.0E-4;
    private static final float SAMPLES_PER_BLOCK = 32;
    private static final float SKI_HALF_WIDTH = 1.5f;
    private static final float SIDE_HALF_WIDTH = 7f;
    private static final float BOARD_HALF_WIDTH = 4f;
    private static final float SLED_HALF_WIDTH = 1f;
    private static final double SLED_RUNNER_OFFSET = 5.5 / 16;
    private static final int MODE_SIDE = 1;
    private static final int MODE_SKIS = 2;
    private static final int MODE_BOARD = 3;
    private static final int MODE_SLED = 4;
    private static final float ICE_HALF_WIDTH = 0.5f;
    private static final float SIDE_THRESHOLD = 0.5f;
    private static final float MAX_FADE_TICKS = 200;
    private static final int VALIDATE_INTERVAL = 10;
    private static final int FADE_INTERVAL = 4;

    private static final byte EMPTY = 0;
    private static final byte ICE = 1;
    private static final byte RIM = 2;
    private static final byte GROOVE = 3;
    private static final int[] COLORS = {
            0,
            abgr(120, 255, 255, 255),
            abgr(40, 60, 80, 110),
            abgr(90, 60, 80, 110)
    };

    private static final Long2ObjectLinkedOpenHashMap<Cell> CELLS = new Long2ObjectLinkedOpenHashMap<>();
    private static final List<Cell> DIRTY = new ArrayList<>();
    private static final IntArrayList FREE_SLOTS = new IntArrayList();
    private static final Map<Integer, Track> TRACKS = new HashMap<>();
    private static final IntOpenHashSet ACTIVE = new IntOpenHashSet();
    private static final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();
    @Nullable
    private static DynamicTexture texture;
    @Nullable
    private static Level lastLevel;
    private static int nextSlot;
    private static long time;

    private SkiTrails() {}

    private record Surface(double y, BlockPos pos, BlockState state, boolean ice) {}

    private static final class Cell {
        final BlockPos pos;
        final BlockState state;
        final float y;
        final int slot;
        final byte[] kinds = new byte[256];
        final long[] times = new long[256];
        long oldest = Long.MAX_VALUE;
        boolean dirty;
        boolean removed;
        float brightness = 1;

        Cell(BlockPos pos, BlockState state, float y, int slot) {
            this.pos = pos;
            this.state = state;
            this.y = y;
            this.slot = slot;
        }
    }

    private static final class Lane {
        double x, z;
        float lx, lz;
    }

    private static final class Track {
        int mode;
        final Lane[] lanes = new Lane[2];
    }

    private static int abgr(int a, int r, int g, int b) {
        return a << 24 | b << 16 | g << 8 | r;
    }

    public static void clear() {
        CELLS.clear();
        DIRTY.clear();
        FREE_SLOTS.clear();
        TRACKS.clear();
        nextSlot = 0;
    }

    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if(mc.level != lastLevel) {
            clear();
            lastLevel = mc.level;
        }
        if(mc.level == null || mc.isPaused()) return;
        time++;

        int duration = durationTicks();
        if(duration <= 0) {
            clear();
            return;
        }
        if(texture == null) {
            texture = new DynamicTexture(ATLAS_SIZE, ATLAS_SIZE, true);
            texture.upload();
            mc.getTextureManager().register(ATLAS, texture);
        }

        if(time % VALIDATE_INTERVAL == 0) validate(mc.level);
        if(time % FADE_INTERVAL == 0) {
            float fadeStart = duration - fadeTicks(duration);
            for(Cell cell : CELLS.values()) if(time - cell.oldest > fadeStart) markDirty(cell);
        }

        var camera = mc.gameRenderer.getMainCamera().getPosition();
        ACTIVE.clear();
        for(Player player : mc.level.players()) {
            if(!SkiPhysics.state(player).isActive() || !player.onGround() || player.distanceToSqr(camera) > RANGE * RANGE) continue;
            record(mc.level, player);
        }
        for(Entity entity : mc.level.entitiesForRendering()) {
            if(entity instanceof SledEntity sled && sled.onGround() && sled.distanceToSqr(camera) <= RANGE * RANGE) record(mc.level, sled);
        }
        TRACKS.keySet().retainAll(ACTIVE);

        rebuild(duration);
    }

    private static void record(Level level, Player player) {
        var state = SkiPhysics.state(player);
        boolean board = SkiPhysics.isSnowboarding(player);
        boolean side = Mth.abs(state.getSideAnim(1)) > SIDE_THRESHOLD;
        int mode = side ? MODE_SIDE : board ? MODE_BOARD : MODE_SKIS;
        float half = side ? SIDE_HALF_WIDTH : board ? BOARD_HALF_WIDTH : SKI_HALF_WIDTH;
        Vec3[] feet = SkiFeet.positions(player);
        Vec3[] lanes = mode == MODE_SKIS ? feet : new Vec3[]{feet[0].add(feet[1]).scale(0.5)};
        record(level, player, mode, half, state.getHeading(), lanes);
    }

    private static void record(Level level, SledEntity sled) {
        float yaw = sled.getYRot() * Mth.DEG_TO_RAD;
        double rx = -Mth.cos(yaw) * SLED_RUNNER_OFFSET;
        double rz = -Mth.sin(yaw) * SLED_RUNNER_OFFSET;
        Vec3 pos = sled.position();
        record(level, sled, MODE_SLED, SLED_HALF_WIDTH, sled.getYRot(), new Vec3[]{pos.add(rx, 0, rz), pos.add(-rx, 0, -rz)});
    }

    private static void record(Level level, Entity entity, int mode, float half, float heading, Vec3[] points) {
        ACTIVE.add(entity.getId());
        Track track = TRACKS.computeIfAbsent(entity.getId(), id -> new Track());
        if(track.mode != mode) {
            track.lanes[0] = track.lanes[1] = null;
            track.mode = mode;
        }

        float yaw = heading * Mth.DEG_TO_RAD;
        float rightX = -Mth.cos(yaw);
        float rightZ = -Mth.sin(yaw);
        double mx = entity.getX() - entity.xo;
        double mz = entity.getZ() - entity.zo;
        double motion = Math.sqrt(mx * mx + mz * mz);
        float lx = motion > MIN_MOTION ? (float) (-mz / motion) : rightX;
        float lz = motion > MIN_MOTION ? (float) (mx / motion) : rightZ;

        Long2ObjectOpenHashMap<Surface> columns = new Long2ObjectOpenHashMap<>();
        for(int i = 0; i < points.length; i++) {
            double x = points[i].x;
            double z = points[i].z;
            Lane lane = track.lanes[i];
            if(lane != null) {
                double dx = x - lane.x;
                double dz = z - lane.z;
                double dist = Math.sqrt(dx * dx + dz * dz);
                if(dist <= MAX_STEP) stroke(level, entity.getY(), columns, lane, x, z, lx, lz, dist, half);
            }
            if(lane == null) track.lanes[i] = lane = new Lane();
            lane.x = x;
            lane.z = z;
            lane.lx = lx;
            lane.lz = lz;
        }
    }

    private static void stroke(Level level, double y, Long2ObjectOpenHashMap<Surface> columns, Lane from, double x, double z, float lx, float lz, double dist, float half) {
        int steps = Math.max(1, Mth.ceil(dist * SAMPLES_PER_BLOCK));
        for(int s = 1; s <= steps; s++) {
            float t = s / (float) steps;
            double cx = Mth.lerp(t, from.x, x);
            double cz = Mth.lerp(t, from.z, z);
            float nx = Mth.lerp(t, from.lx, lx);
            float nz = Mth.lerp(t, from.lz, lz);
            float len = Mth.sqrt(nx * nx + nz * nz);
            if(len < 1.0E-4f) {
                nx = lx;
                nz = lz;
            } else {
                nx /= len;
                nz /= len;
            }
            for(float k = -half; k <= half + 1.0E-3f; k += 0.5f) stamp(level, y, columns, cx + nx * k / 16, cz + nz * k / 16, Math.abs(k), half);
        }
    }

    private static void stamp(Level level, double y, Long2ObjectOpenHashMap<Surface> columns, double x, double z, float k, float half) {
        int gx = Mth.floor(x * 16);
        int gz = Mth.floor(z * 16);
        int bx = gx >> 4;
        int bz = gz >> 4;
        long column = BlockPos.asLong(bx, 0, bz);
        Surface surface;
        if(columns.containsKey(column)) surface = columns.get(column);
        else {
            surface = surface(level, bx, y, bz);
            columns.put(column, surface);
        }
        if(surface == null || surface.ice() && k > ICE_HALF_WIDTH) return;

        Cell cell = cell(surface);
        if(cell == null) return;
        int idx = (gz & 15) * 16 + (gx & 15);
        byte kind = surface.ice() ? ICE : k > half - 1 ? RIM : GROOVE;
        if(cell.kinds[idx] < kind) cell.kinds[idx] = kind;
        cell.times[idx] = time;
        markDirty(cell);
    }

    @Nullable
    private static Cell cell(Surface surface) {
        long key = surface.pos().asLong();
        Cell cell = CELLS.getAndMoveToLast(key);
        if(cell != null) {
            if(cell.state == surface.state()) return cell;
            remove(cell);
        }
        int max = Math.min(CarverClientConfig.TRAIL_MAX_CELLS.get(), MAX_CELLS);
        while(CELLS.size() >= max && !CELLS.isEmpty()) remove(CELLS.get(CELLS.firstLongKey()));
        int slot = !FREE_SLOTS.isEmpty() ? FREE_SLOTS.removeInt(FREE_SLOTS.size() - 1) : nextSlot < MAX_CELLS ? nextSlot++ : -1;
        if(slot < 0) return null;
        cell = new Cell(surface.pos(), surface.state(), (float) surface.y(), slot);
        cell.brightness = brightness(lastLevel, cell.pos);
        CELLS.putAndMoveToLast(key, cell);
        return cell;
    }

    private static void remove(Cell cell) {
        if(cell.removed) return;
        cell.removed = true;
        CELLS.remove(cell.pos.asLong());
        FREE_SLOTS.add(cell.slot);
    }

    private static void markDirty(Cell cell) {
        if(cell.dirty) return;
        cell.dirty = true;
        DIRTY.add(cell);
    }

    private static void validate(Level level) {
        List<Cell> stale = new ArrayList<>();
        for(Cell cell : CELLS.values()) {
            if(level.getBlockState(cell.pos) != cell.state) stale.add(cell);
            else cell.brightness = brightness(level, cell.pos);
        }
        stale.forEach(SkiTrails::remove);
    }

    private static float brightness(@Nullable Level level, BlockPos pos) {
        if(level == null) return 1;
        return LightTexture.getBrightness(level.dimensionType(), level.getMaxLocalRawBrightness(pos.above()));
    }

    private static void rebuild(int duration) {
        if(DIRTY.isEmpty() || texture == null) return;
        NativeImage image = texture.getPixels();
        if(image == null) return;
        float fade = fadeTicks(duration);
        texture.bind();
        for(Cell cell : DIRTY) {
            cell.dirty = false;
            if(cell.removed) continue;
            int sx = (cell.slot % SLOTS_PER_ROW) * 16;
            int sy = (cell.slot / SLOTS_PER_ROW) * 16;
            long oldest = Long.MAX_VALUE;
            for(int i = 0; i < 256; i++) {
                int color = 0;
                byte kind = cell.kinds[i];
                if(kind != EMPTY) {
                    long age = time - cell.times[i];
                    if(age >= duration) cell.kinds[i] = EMPTY;
                    else {
                        oldest = Math.min(oldest, cell.times[i]);
                        int base = COLORS[kind];
                        int alpha = Math.round((base >>> 24) * Math.min(1, (duration - age) / fade));
                        color = alpha << 24 | (base & 0xFFFFFF);
                    }
                }
                image.setPixelRGBA(sx + (i & 15), sy + (i >> 4), color);
            }
            cell.oldest = oldest;
            if(oldest == Long.MAX_VALUE) remove(cell);
            else image.upload(0, sx, sy, sx, sy, 16, 16, false, false);
        }
        DIRTY.clear();
    }

    private static int durationTicks() {
        return CarverClientConfig.TRAIL_DURATION.get() * 20;
    }

    private static float fadeTicks(int duration) {
        return Math.max(1, Math.min(duration * 0.25f, MAX_FADE_TICKS));
    }

    @Nullable
    private static Surface surface(Level level, int bx, double y, int bz) {
        int bottom = Mth.floor(y) - 1;
        for(int by = Mth.floor(y + 0.5); by >= bottom; by--) {
            POS.set(bx, by, bz);
            BlockState state = level.getBlockState(POS);
            var shape = state.getShape(level, POS);
            if(shape.isEmpty()) continue;
            double top = by + shape.max(Direction.Axis.Y);
            if(top > y + 0.6) return null;
            SkiSurface surface = SkiSurface.of(state);
            if(surface == SkiSurface.GROUND) return null;
            return new Surface(top, POS.immutable(), state, surface == SkiSurface.ICE);
        }
        return null;
    }

    public static void render(RenderLevelStageEvent event) {
        if(event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || CELLS.isEmpty() || texture == null) return;
        var mc = Minecraft.getInstance();
        if(mc.level == null) return;
        var cam = event.getCamera().getPosition();

        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        var pose = ps.last();
        var buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RENDER_TYPE);
        double rangeSqr = RANGE * RANGE;
        float texel = 1f / ATLAS_SIZE;
        for(Cell cell : CELLS.values()) {
            float x0 = cell.pos.getX();
            float z0 = cell.pos.getZ();
            double dx = x0 + 0.5 - cam.x;
            double dy = cell.y - cam.y;
            double dz = z0 + 0.5 - cam.z;
            if(dx * dx + dy * dy + dz * dz > rangeSqr || cell.brightness <= 0) continue;
            float u0 = (cell.slot % SLOTS_PER_ROW) * 16 * texel;
            float v0 = (cell.slot / SLOTS_PER_ROW) * 16 * texel;
            float u1 = u0 + 16 * texel;
            float v1 = v0 + 16 * texel;
            int color = Mth.clamp(Math.round(cell.brightness * 255), 0, 255) << 24 | 0xFFFFFF;
            vertex(vc, pose, x0, cell.y, z0, u0, v0, color);
            vertex(vc, pose, x0, cell.y, z0 + 1, u0, v1, color);
            vertex(vc, pose, x0 + 1, cell.y, z0 + 1, u1, v1, color);
            vertex(vc, pose, x0 + 1, cell.y, z0, u1, v0, color);
        }
        ps.popPose();
        buffers.endBatch(RENDER_TYPE);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color) {
        vc.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0, 1, 0);
    }
}
