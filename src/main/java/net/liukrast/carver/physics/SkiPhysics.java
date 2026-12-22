package net.liukrast.carver.physics;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.network.protocol.ClientboundSkiStatePacket;
import net.liukrast.carver.network.protocol.ServerboundSkiBailPacket;
import net.liukrast.carver.network.protocol.ServerboundSkiCrashPacket;
import net.liukrast.carver.network.protocol.ServerboundSkiStatePacket;
import net.liukrast.carver.registry.CarverAttachmentTypes;
import net.liukrast.carver.registry.CarverDamageTypes;
import net.liukrast.carver.registry.CarverSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.liukrast.carver.world.item.SnowGearItem;
import net.liukrast.carver.world.item.SnowboardItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class SkiPhysics {
    private static final ResourceLocation STEP_HEIGHT_MODIFIER = CarverConstants.id("ski_step_height");
    private static final double GROUND_STICK = 0.05;
    private static final double REST_SPEED_SQR = 1.0E-5;
    private static final float MAX_VISUAL_OFFSET = 1.5f;
    private static final float MAX_SINK_LIFT = 0.25f;
    private static final double SINK_TOLERANCE = 0.05;
    public static final float SINK_LIFT_SMOOTHING = 0.5f;
    private static final float MAX_GROUND_VISUAL_OFFSET = 0.6f;
    private static final float VISUAL_BLEND_SPEED = 0.3f;
    private static final float REMOTE_HEADING_SMOOTHING = 0.5f;
    private static final int SYNC_INTERVAL = 20;
    private static final double SIDE_BRAKE_MIN_SPEED = 0.05;
    private static final double LEAN_GRAVITY = 0.08;
    private static final double ANIM_FULL_SPEED = 0.25;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double TELEPORT_DISTANCE = 8;
    private static final double SERVER_SPEED_DECAY = 0.85;
    private static final int CRASH_COOLDOWN = 10;
    private static final double CRASH_PROBE = 0.2;
    private static final double SCRAPE_MIN_SPEED = 0.1;
    private static final double SPRAY_MIN_SPEED = 0.12;
    private static final int LAND_MIN_AIR_TICKS = 6;
    private static final int AIR_POSE_TICKS = 3;
    private static final float SPIN_SETTLE = 0.25f;
    private static final double SPRAY_MIN_TURN = 0.2;
    private static final double SPRAY_PER_TICK = 4;
    public static final float SNOWBOARD_STANCE = 90;

    private SkiPhysics() {}

    public static SkiState state(Player player) {
        return player.getData(CarverAttachmentTypes.SKI_STATE);
    }

    public static boolean isWearingSkis(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof SnowGearItem;
    }

    public static boolean isSnowboarding(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof SnowboardItem;
    }

    public static float bodyRot(Player player, float heading) {
        return isSnowboarding(player) ? heading + SNOWBOARD_STANCE : heading;
    }

    public static boolean isSkiing(Player player) {
        return isWearingSkis(player)
                && player.isAlive()
                && !player.isSpectator()
                && !player.getAbilities().flying
                && !player.isPassenger()
                && !player.isFallFlying()
                && !player.isSwimming()
                && !player.isInWater()
                && !player.isInLava()
                && !player.isSleeping()
                && !player.onClimbable();
    }

    public static void tick(Player player) {
        SkiState state = state(player);
        boolean skiing = isSkiing(player);
        if(skiing != state.active) setActive(player, state, skiing);
        updateStepHeight(player, skiing);
        if(!player.level().isClientSide) {
            serverTick(player, state, skiing);
            return;
        }
        if(!skiing) return;

        if(!player.isLocalPlayer()) {
            state.headingO = state.heading;
            state.heading += Mth.wrapDegrees(state.targetHeading - state.heading) * REMOTE_HEADING_SMOOTHING;
        } else {
            sync(state);
            if(!CarverClientConfig.VIEW_BOBBING.get()) {
                player.bob = 0;
                player.oBob = 0;
            }
        }
        player.yBodyRot = bodyRot(player, state.heading);
        updateAnimation(player, state);
    }

    public static void onJump(Player player) {
        if(player.isLocalPlayer() && state(player).active) state(player).jumped = true;
    }

    public static float fallDistance(Player player, float distance) {
        if(!isWearingSkis(player) || SkiSurface.at(player) == SkiSurface.GROUND) return distance;
        return distance * CarverConfig.FALL_DAMAGE_MULTIPLIER.get().floatValue();
    }

    public static void startTracking(ServerPlayer tracker, Player target) {
        SkiState state = state(target);
        if(!state.active) return;
        PacketDistributor.sendToPlayer(tracker, new ClientboundSkiStatePacket(target.getId(), state.heading, state.turn, state.flags));
    }

    public static boolean travel(Player player) {
        if(!player.isLocalPlayer() || !isSkiing(player)) return false;
        SkiState state = state(player);
        if(!state.active) setActive(player, state, true);

        state.headingO = state.heading;
        state.visualOffsetO = state.visualOffset;
        state.surface = SkiSurface.at(player);
        player.setSprinting(false);

        boolean grounded = player.onGround() && !state.jumped;
        boolean wasGrounded = state.isGrounded();
        state.jumped = false;
        boolean tricking = !grounded && state.inputJump;
        boolean braking = grounded && state.inputBack;
        int sideBrake = braking ? (state.inputRight ? 1 : 0) - (state.inputLeft ? 1 : 0) : 0;
        boolean tucking = state.inputTuck && !braking;
        boolean gliding = !grounded && !tricking && state.inputForward && !isSnowboarding(player);
        if(state.pushCooldown > 0) state.pushCooldown--;

        if(state.crashCooldown > 0) state.crashCooldown--;

        Vec3 velocity = player.getDeltaMovement();
        steer(state, velocity, grounded, tucking, sideBrake, tricking);

        float yaw = state.heading * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        double drag = tucking ? CarverConfig.TUCK_DRAG.get() : CarverConfig.DRAG.get();

        velocity = grounded
                ? groundVelocity(player, state, velocity, forward, drag, braking, sideBrake != 0)
                : airVelocity(player, velocity, drag, gliding);

        double y0 = player.getY();
        Vec3 motion = grounded ? new Vec3(velocity.x, Math.min(velocity.y, 0) - GROUND_STICK, velocity.z) : velocity;
        player.setDeltaMovement(velocity);
        if(grounded) SkiFrost.freezePath(player, motion);
        player.move(MoverType.SELF, motion);
        if(player.horizontalCollision) detectCrash(state, velocity, player.getDeltaMovement());

        double displacement = 0;
        double rise = player.getY() - y0 - Math.max(motion.y, 0);
        if(grounded && rise > 0.1) displacement += rise;

        if(grounded && !player.onGround() && velocity.y <= 0.02) {
            double snap = snapDistance(velocity.horizontalDistance());
            if(!player.level().noCollision(player, player.getBoundingBox().expandTowards(0, -snap, 0))) {
                double ySnap = player.getY();
                player.move(MoverType.SELF, new Vec3(0, -snap, 0));
                displacement += player.getY() - ySnap;
            }
        }

        Vec3 after = player.getDeltaMovement();
        double vy = player.verticalCollision && !player.verticalCollisionBelow ? Math.min(velocity.y, 0) : velocity.y;
        player.setDeltaMovement(after.x, vy, after.z);
        if(!wasGrounded && player.onGround() && !cleanLanding(state, SkiSurface.at(player))) bail(player);

        updateVisualOffset(player, state, (float) displacement);
        state.flags = (tucking ? SkiState.FLAG_TUCK : 0)
                | (braking ? SkiState.FLAG_BRAKE : 0)
                | (sideBrake != 0 ? SkiState.FLAG_SIDE_BRAKE : 0)
                | (sideBrake > 0 ? SkiState.FLAG_SIDE_RIGHT : 0)
                | (state.pushCooldown * 2 > CarverConfig.PUSH_COOLDOWN.get() ? SkiState.FLAG_PUSH : 0)
                | (player.onGround() ? SkiState.FLAG_GROUNDED : 0)
                | (tricking && state.inputForward ? SkiState.FLAG_FLIP_FORWARD : 0)
                | (tricking && state.inputBack ? SkiState.FLAG_FLIP_BACK : 0)
                | (tricking && state.inputLeft ? SkiState.FLAG_SPIN_LEFT : 0)
                | (tricking && state.inputRight ? SkiState.FLAG_SPIN_RIGHT : 0)
                | (gliding ? SkiState.FLAG_GLIDE : 0);

        player.calculateEntityAnimation(false);
        return true;
    }

    private static void serverTick(Player player, SkiState state, boolean skiing) {
        Vec3 pos = player.position();
        Vec3 last = state.serverLastPos;
        state.serverLastPos = pos;
        if(!skiing || last == null) {
            state.serverSpeed = 0;
            state.pendingCrashImpact = 0;
            return;
        }

        double dx = pos.x - last.x;
        double dz = pos.z - last.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if(distance > TELEPORT_DISTANCE) distance = 0;
        state.serverSpeed = Math.max(distance, state.serverSpeed * SERVER_SPEED_DECAY);
        if(state.pendingCrashImpact > 0) resolveCrash(player, state);
        if(distance <= 0 || !player.onGround()) return;

        SkiSurface surface = SkiSurface.at(player);
        double rate = surface.wear();
        if(surface == SkiSurface.GROUND && player.level().getBlockState(player.getOnPos()).is(SkiSurface.SKI_ABRASIVE))
            rate *= CarverConfig.ABRASIVE_WEAR_MULTIPLIER.get();
        state.wearProgress += distance * rate;
        if(state.wearProgress < 1) return;

        int amount = (int) state.wearProgress;
        state.wearProgress -= amount;
        player.getItemBySlot(EquipmentSlot.FEET).hurtAndBreak(amount, player, EquipmentSlot.FEET);
    }

    private static void detectCrash(SkiState state, Vec3 before, Vec3 after) {
        float impact = crashImpact(state, before, after);
        if(impact > 0) PacketDistributor.sendToServer(new ServerboundSkiCrashPacket(impact));
    }

    public static float crashImpact(SkiState state, Vec3 before, Vec3 after) {
        double impact = Math.sqrt(Mth.square(before.x - after.x) + Mth.square(before.z - after.z));
        if(state.crashCooldown > 0 || impact <= CarverConfig.CRASH_MIN_SPEED.get()) return 0;
        state.crashCooldown = CRASH_COOLDOWN;
        return (float) impact;
    }

    public static void handleCrash(Player player, float reportedImpact) {
        if(!Float.isFinite(reportedImpact) || reportedImpact <= 0 || !isSkiing(player)) return;
        SkiState state = state(player);
        state.pendingCrashImpact = Math.max(state.pendingCrashImpact, reportedImpact);
    }

    private static void resolveCrash(Player player, SkiState state) {
        float reportedImpact = state.pendingCrashImpact;
        state.pendingCrashImpact = 0;
        long now = player.level().getGameTime();
        if(now - state.lastCrashTime < CRASH_COOLDOWN) return;

        double maxImpact = Math.min(CarverConfig.MAX_SPEED.get(), state.serverSpeed * 1.25 + 0.1);
        double impact = Math.min(reportedImpact, maxImpact);
        double minSpeed = CarverConfig.CRASH_MIN_SPEED.get();
        if(impact <= minSpeed) return;

        double hardness = wallHardness(player);
        if(hardness < 0) return;
        state.lastCrashTime = now;

        float damage = (float) ((impact - minSpeed) * CarverConfig.CRASH_DAMAGE_MULTIPLIER.get() * hardness);
        applyCrash(player, damage, hardness < 1 ? 0.7f : 1f);
    }

    public static void handleBail(Player player) {
        if(player.level().isClientSide || !isSkiing(player)) return;
        SkiState state = state(player);
        long now = player.level().getGameTime();
        if(now - state.lastCrashTime < CRASH_COOLDOWN) return;
        state.lastCrashTime = now;
        applyCrash(player, CarverConfig.BAIL_DAMAGE.get().floatValue(), 0.85f);
    }

    private static void applyCrash(Player player, float damage, float pitch) {
        if(damage <= 0) return;
        player.hurt(player.damageSources().source(CarverDamageTypes.SKI_CRASH), damage);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), CarverSounds.SKI_CRASH.get(), SoundSource.PLAYERS,
                Math.min(1, 0.4f + damage / 10), pitch * (0.9f + player.getRandom().nextFloat() * 0.2f));

        int skiDamage = Mth.ceil(damage * CarverConfig.CRASH_SKI_WEAR.get());
        if(skiDamage > 0) player.getItemBySlot(EquipmentSlot.FEET).hurtAndBreak(skiDamage, player, EquipmentSlot.FEET);
    }

    private static boolean cleanLanding(SkiState state, SkiSurface surface) {
        if(!isAligned(state.flip)) return false;
        return isAligned(state.spin) || surface == SkiSurface.ICE;
    }

    private static boolean isAligned(float angle) {
        return Math.abs(Mth.wrapDegrees(angle)) <= CarverConfig.LANDING_TOLERANCE.get();
    }

    private static void bail(Player player) {
        player.setDeltaMovement(player.getDeltaMovement().scale(CarverConfig.BAIL_SPEED_KEPT.get()));
        PacketDistributor.sendToServer(ServerboundSkiBailPacket.INSTANCE);
    }


    private static double wallHardness(Player player) {
        var level = player.level();
        AABB bb = player.getBoundingBox();
        AABB probe = new AABB(bb.minX - CRASH_PROBE, bb.minY + 0.3, bb.minZ - CRASH_PROBE, bb.maxX + CRASH_PROBE, bb.maxY, bb.maxZ + CRASH_PROBE);
        double hardness = -1;
        for(BlockPos pos : BlockPos.betweenClosed(Mth.floor(probe.minX), Mth.floor(probe.minY), Mth.floor(probe.minZ),
                Mth.floor(probe.maxX), Mth.floor(probe.maxY), Mth.floor(probe.maxZ))) {
            BlockState block = level.getBlockState(pos);
            var shape = block.getCollisionShape(level, pos, CollisionContext.of(player));
            if(shape.isEmpty() || shape.toAabbs().stream().noneMatch(box -> box.move(pos).intersects(probe))) continue;
            double h = block.is(SkiSurface.SOFT_CRASH) ? CarverConfig.SOFT_CRASH_MULTIPLIER.get() : 1;
            hardness = Math.max(hardness, h);
            if(hardness >= 1) break;
        }
        return hardness;
    }

    private static void steer(SkiState state, Vec3 velocity, boolean grounded, boolean tucking, int sideBrake, boolean tricking) {
        double speed = velocity.horizontalDistance();
        if(sideBrake != 0) {
            state.turn = 0;
            if(speed < SIDE_BRAKE_MIN_SPEED) {
                state.turnVelocity *= 1 - CarverConfig.TURN_SMOOTHING.get().floatValue();
            } else {
                float target = (float) (Mth.atan2(-velocity.x, velocity.z) * Mth.RAD_TO_DEG) + 90 * sideBrake;
                float max = CarverConfig.SIDE_BRAKE_TURN_SPEED.get().floatValue();
                state.turnVelocity = Mth.clamp(Mth.wrapDegrees(target - state.heading) * 0.4f, -max, max);
            }
            state.heading = Mth.wrapDegrees(state.heading + state.turnVelocity);
            return;
        }

        double rate = turnRate(speed);
        double scaledRate = rate;
        if(tucking) scaledRate *= CarverConfig.TUCK_TURN_MULTIPLIER.get();
        if(!grounded) scaledRate *= CarverConfig.AIR_TURN_MULTIPLIER.get();

        int input = tricking ? 0 : (state.inputRight ? 1 : 0) - (state.inputLeft ? 1 : 0);
        float target = (float) (input * scaledRate);
        state.turnVelocity += (target - state.turnVelocity) * CarverConfig.TURN_SMOOTHING.get().floatValue();
        state.heading = Mth.wrapDegrees(state.heading + state.turnVelocity);
        state.turn = rate <= 0 ? 0 : Mth.clamp((float) (state.turnVelocity / rate), -1, 1);
    }

    private static double turnRate(double speed) {
        return CarverConfig.TURN_SPEED.get() / (1 + speed * CarverConfig.TURN_SPEED_FALLOFF.get());
    }

    private static double snapDistance(double speed) {
        double full = CarverConfig.SNAP_DISTANCE.get();
        double min = Math.min(CarverConfig.MIN_SNAP_DISTANCE.get(), full);
        double fullSpeed = CarverConfig.SNAP_FULL_SPEED.get();
        double minSpeed = Math.max(CarverConfig.SNAP_MIN_SPEED.get(), fullSpeed + 1.0E-3);
        return Mth.clampedMap(speed, fullSpeed, minSpeed, full, min);
    }

    private static Vec3 groundVelocity(Player player, SkiState state, Vec3 velocity, Vec3 heading, double drag, boolean braking, boolean sideBraking) {
        Vec3 normal = new SkiTerrain(player).normal(player.getX(), player.getZ(), CarverConfig.MAX_SLOPE.get());
        Vec3 forward = heading.subtract(normal.scale(heading.dot(normal))).normalize();
        Vec3 side = normal.cross(forward).normalize();
        SkiSurface surface = state.surface;

        double gravity = player.getGravity() * CarverConfig.SLOPE_GRAVITY.get();
        velocity = velocity.subtract(normal.scale(velocity.dot(normal)))
                .add(normal.scale(normal.y * gravity))
                .add(0, -gravity, 0);

        double vf = velocity.dot(forward);
        double vl = velocity.dot(side);

        double grip = sideBraking ? 0 : braking ? Math.min(1, surface.grip() * 1.5) : surface.grip();
        double gripped = vl * (1 - grip);
        if(Math.abs(vf) > 0.02) vf += Math.signum(vf) * (Math.abs(vl) - Math.abs(gripped)) * CarverConfig.CARVE_EFFICIENCY.get();
        double hold = surface.edgeHold() * normal.y;
        if(sideBraking) hold += CarverConfig.SIDE_BRAKE_STRENGTH.get();
        vl = approachZero(gripped, hold);

        double friction = surface.friction() * normal.y + CarverConfig.CARVE_DRAG.get() * Math.abs(state.turn);
        if(braking) friction += CarverConfig.BRAKE_STRENGTH.get();
        vf = approachZero(vf, friction);

        boolean pushed = false;
        double pushMax = CarverConfig.PUSH_MAX_SPEED.get();
        if(state.inputForward && !braking && state.pushCooldown == 0 && (isSnowboarding(player) ? CarverConfig.SNOWBOARD_PUSH.get() : CarverConfig.SKI_PUSH.get()) && vf * vf + vl * vl < pushMax * pushMax) {
            vf = Math.max(vf, Math.min(vf + CarverConfig.PUSH_STRENGTH.get(), pushMax));
            state.pushCooldown = CarverConfig.PUSH_COOLDOWN.get();
            pushed = true;
        }

        velocity = applyDrag(forward.scale(vf).add(side.scale(vl)), drag);
        if(!pushed && velocity.lengthSqr() < REST_SPEED_SQR) return Vec3.ZERO;

        double max = CarverConfig.MAX_SPEED.get();
        return velocity.lengthSqr() > max * max ? velocity.normalize().scale(max) : velocity;
    }

    private static Vec3 airVelocity(Player player, Vec3 velocity, double drag, boolean gliding) {
        double gravity = player.getGravity();
        if(gliding && velocity.y <= 0) gravity *= 1 - CarverConfig.SKI_JUMP_LIFT.get();
        if(velocity.y <= 0 && player.hasEffect(MobEffects.SLOW_FALLING)) gravity = Math.min(gravity, 0.01);

        double speed = velocity.horizontalDistance();
        double factor = Math.max(0, 1 - speed * drag);
        double max = CarverConfig.MAX_SPEED.get();
        if(speed * factor > max) factor = max / speed;
        return new Vec3(velocity.x * factor, (velocity.y - gravity) * 0.98, velocity.z * factor);
    }

    private static void updateVisualOffset(Player player, SkiState state, float displacement) {
        float target = 0;
        if(player.onGround()) {
            double surface = new SkiTerrain(player).height(player.getX(), player.getZ());
            float blend = Mth.clamp((float) player.getDeltaMovement().horizontalDistance() / VISUAL_BLEND_SPEED, 0, 1);
            target = blend * Mth.clamp((float) (surface - player.getY()), -MAX_GROUND_VISUAL_OFFSET, MAX_GROUND_VISUAL_OFFSET);
        }
        float offset = state.visualOffset - displacement;
        offset += (target - offset) * CarverConfig.VISUAL_SMOOTHING.get().floatValue();
        state.visualOffset = Mth.clamp(offset, -MAX_VISUAL_OFFSET, MAX_VISUAL_OFFSET);
    }

    public static float sinkDepth(Entity entity) {
        var level = entity.level();
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getY() + 1.0E-4, entity.getZ());
        BlockState block = level.getBlockState(pos);
        VoxelShape collision = block.getCollisionShape(level, pos, CollisionContext.of(entity));
        boolean snow = block.getBlock() instanceof SnowLayerBlock;
        if(collision.isEmpty() && !snow) return 0;
        double walkTop = pos.getY() + (collision.isEmpty() ? 0 : collision.max(Direction.Axis.Y));
        if(Math.abs(entity.getY() - walkTop) > SINK_TOLERANCE) return 0;
        double visualTop = pos.getY() + block.getShape(level, pos).max(Direction.Axis.Y);
        return Mth.clamp((float) (visualTop - walkTop), 0, MAX_SINK_LIFT);
    }

    private static void updateAnimation(Player player, SkiState state) {
        state.normalO = state.normal;
        state.sinkLiftO = state.sinkLift;
        state.sinkLift += (sinkDepth(player) - state.sinkLift) * SINK_LIFT_SMOOTHING;
        state.leanO = state.lean;
        state.turnAnimO = state.turnAnim;
        state.tuckAnimO = state.tuckAnim;
        state.plowAnimO = state.plowAnim;
        state.sideAnimO = state.sideAnim;
        state.pushAnimO = state.pushAnim;
        state.airAnimO = state.airAnim;
        state.flipAnimO = state.flipAnim;
        state.spinAnimO = state.spinAnim;
        state.glideAnimO = state.glideAnim;

        double dx = player.getX() - player.xo;
        double dz = player.getZ() - player.zo;
        double speed = Math.sqrt(dx * dx + dz * dz);
        state.speed = (float) speed;
        if(speed > SkiState.MOVING_SPEED) state.stillTicks = 0;
        else if(state.stillTicks < Integer.MAX_VALUE) state.stillTicks++;
        float speedFactor = (float) Math.min(1, speed / ANIM_FULL_SPEED);
        boolean grounded = player.onGround();
        int side = state.getSideBrakeDirection();

        Vec3 normal = grounded ? new SkiTerrain(player).normal(player.getX(), player.getZ(), CarverConfig.MAX_SLOPE.get()) : UP;
        state.normal = state.normal.lerp(normal, 0.3).normalize();

        double accel;
        if(side != 0) accel = side * CarverConfig.SIDE_BRAKE_STRENGTH.get() * speedFactor;
        else {
            double rate = turnRate(speed) * (state.isTucking() ? CarverConfig.TUCK_TURN_MULTIPLIER.get() : 1);
            accel = state.turn * rate * Mth.DEG_TO_RAD * speed;
        }
        float lean = grounded ? (float) (Mth.atan2(accel, LEAN_GRAVITY) * Mth.RAD_TO_DEG) : 0;
        state.lean += (lean - state.lean) * 0.25f;

        state.turnAnim += ((side != 0 ? 0 : state.turn * speedFactor) - state.turnAnim) * 0.3f;
        state.tuckAnim += ((state.isTucking() ? 1 : 0) - state.tuckAnim) * 0.25f;
        state.plowAnim += ((state.isBraking() && side == 0 ? 1 : 0) - state.plowAnim) * 0.25f;
        state.sideAnim += (side - state.sideAnim) * 0.25f;

        boolean pushing = state.isPushing();
        if(pushing && !state.wasPushing) {
            state.pushTicks = 0;
            state.pushCount++;
            playLocal(player, CarverSounds.SKI_PUSH.get(), 0.5f, 0.9f + player.getRandom().nextFloat() * 0.2f);
        } else if(state.pushTicks < Integer.MAX_VALUE - 1) state.pushTicks++;
        state.wasPushing = pushing;
        state.pushAnim += ((state.pushTicks < Math.max(1, CarverConfig.PUSH_COOLDOWN.get()) ? 1 : 0) - state.pushAnim) * 0.35f;

        updateTricks(player, state, grounded);
        state.glideAnim += ((state.isGliding() && !grounded ? 1 : 0) - state.glideAnim) * 0.2f;
        boolean airborne = !grounded && state.airTicks >= AIR_POSE_TICKS;
        state.airAnim += ((airborne ? 1 : 0) - state.airAnim) * (airborne ? 0.2f : 0.5f);
        state.flipAnim += (trickAmount(state.flipVelocity, CarverConfig.FLIP_SPEED.get()) - state.flipAnim) * 0.3f;
        state.spinAnim += (trickAmount(state.spinVelocity, CarverConfig.SPIN_SPEED.get()) - state.spinAnim) * 0.3f;

        if(!grounded) state.airTicks++;
        else {
            if(state.airTicks >= LAND_MIN_AIR_TICKS)
                playLocal(player, CarverSounds.SKI_LAND.get(), Math.min(1, 0.3f + state.airTicks / 30f), 0.85f + player.getRandom().nextFloat() * 0.2f);
            state.airTicks = 0;
        }

        if(grounded && speed > SCRAPE_MIN_SPEED) scrapeParticles(player, dx, dz, speed);
        if(grounded && speed > SPRAY_MIN_SPEED) sprayParticles(player, state, dx, dz, speed, side);
    }

    private static void settleSpin(SkiState state, boolean onIce) {
        float wrapped = Mth.wrapDegrees(state.spin);
        if(onIce && !isAligned(wrapped)) return;
        float shift = wrapped - state.spin;
        state.spin += shift;
        state.spinO += shift;
        state.spin -= wrapped * SPIN_SETTLE;
        if(Math.abs(state.spin) < 0.5f) state.spin = 0;
    }

    private static void settleCamera(SkiState state) {
        state.cameraFlipO = Mth.wrapDegrees(state.cameraFlip);
        state.cameraSpinO = Mth.wrapDegrees(state.cameraSpin);
        state.cameraFlip = settled(state.cameraFlipO);
        state.cameraSpin = settled(state.cameraSpinO);
    }

    private static float settled(float angle) {
        float next = angle * (1 - SPIN_SETTLE);
        return Math.abs(next) < 0.5f ? 0 : next;
    }

    private static float trickAmount(float velocity, double maxSpeed) {
        if(maxSpeed <= 0) return 0;
        return Mth.clamp(velocity / (float) maxSpeed, -1, 1);
    }

    private static void updateTricks(Player player, SkiState state, boolean grounded) {
        state.flipO = state.flip;
        state.spinO = state.spin;
        if(grounded) {
            state.flip = state.flipO = 0;
            state.flipVelocity = 0;
            state.spinVelocity = 0;
            settleCamera(state);
            settleSpin(state, SkiSurface.at(player) == SkiSurface.ICE);
            return;
        }
        float accel = CarverConfig.TRICK_ACCELERATION.get().floatValue();
        float flipTarget = state.getFlipDirection() * CarverConfig.FLIP_SPEED.get().floatValue();
        float spinTarget = state.getSpinDirection() * CarverConfig.SPIN_SPEED.get().floatValue();
        state.flipVelocity += (flipTarget - state.flipVelocity) * accel;
        state.spinVelocity += (spinTarget - state.spinVelocity) * accel;
        state.flip += state.flipVelocity;
        state.spin += state.spinVelocity;
        state.cameraFlipO = state.cameraFlip;
        state.cameraSpinO = state.cameraSpin;
        state.cameraFlip += state.flipVelocity;
        state.cameraSpin += state.spinVelocity;
    }

    private static void sprayParticles(Player player, SkiState state, double dx, double dz, double speed, int side) {
        SkiSurface surface = SkiSurface.at(player);
        if(surface == SkiSurface.GROUND) return;
        float multiplier = CarverClientConfig.SPRAY_PARTICLES.get().floatValue();
        if(multiplier <= 0) return;

        double intensity = side != 0 ? 1 : Mth.clamp((Math.abs(state.turnAnim) - SPRAY_MIN_TURN) / (1 - SPRAY_MIN_TURN), 0, 1);
        if(intensity <= 0) return;
        if(surface == SkiSurface.ICE) intensity *= 0.4;
        double amount = intensity * Math.min(speed / ANIM_FULL_SPEED, 2) * SPRAY_PER_TICK * multiplier;

        var random = player.getRandom();
        int count = (int) amount + (random.nextDouble() < amount - (int) amount ? 1 : 0);
        if(count == 0) return;

        BlockState block = surfaceBlock(player);
        if(block.isAir() || block.getRenderShape() == RenderShape.INVISIBLE) return;
        var particle = new BlockParticleOption(ParticleTypes.BLOCK, block);

        double mx = dx / speed;
        double mz = dz / speed;
        float yaw = state.heading * Mth.DEG_TO_RAD;
        double rightX = -Mth.cos(yaw);
        double rightZ = -Mth.sin(yaw);
        double outX, outZ;
        if(side != 0) {
            outX = mx;
            outZ = mz;
        } else {
            double sign = -Math.signum(state.turnAnim);
            outX = rightX * sign;
            outZ = rightZ * sign;
        }
        double throwSpeed = 0.08 + 0.12 * intensity * Math.min(speed / ANIM_FULL_SPEED, 1.5);

        for(int i = 0; i < count; i++) {
            double along = (random.nextDouble() - 0.7) * 1.2;
            double x = player.getX() + mx * along + outX * 0.3 + (random.nextDouble() - 0.5) * 0.2;
            double z = player.getZ() + mz * along + outZ * 0.3 + (random.nextDouble() - 0.5) * 0.2;
            double t = throwSpeed * (0.6 + random.nextDouble() * 0.8);
            player.level().addParticle(particle, x, player.getY() + 0.1, z,
                    dx * 0.5 + outX * t + (random.nextDouble() - 0.5) * 0.04,
                    0.12 + random.nextDouble() * 0.15 * intensity,
                    dz * 0.5 + outZ * t + (random.nextDouble() - 0.5) * 0.04);
        }
    }

    private static BlockState surfaceBlock(Player player) {
        var level = player.level();
        BlockState feet = level.getBlockState(BlockPos.containing(player.getX(), player.getY() + 0.01, player.getZ()));
        if(SkiSurface.of(feet) != SkiSurface.GROUND) return feet;
        return level.getBlockState(player.getOnPos());
    }

    private static void playLocal(Player player, SoundEvent sound, float volume, float pitch) {
        float v = volume * CarverClientConfig.SKI_VOLUME.get().floatValue();
        if(v <= 0) return;
        player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, v, pitch, false);
    }

    private static void scrapeParticles(Player player, double dx, double dz, double speed) {
        if(SkiSurface.at(player) != SkiSurface.GROUND) return;
        var random = player.getRandom();
        if(random.nextFloat() > speed * 1.5) return;
        BlockState below = player.level().getBlockState(player.getOnPos());
        if(below.isAir() || below.getRenderShape() == RenderShape.INVISIBLE) return;
        player.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, below),
                player.getX() + (random.nextDouble() - 0.5) * 0.6, player.getY() + 0.05, player.getZ() + (random.nextDouble() - 0.5) * 0.6,
                -dx * 0.5, 0.15, -dz * 0.5);
    }

    private static void setActive(Player player, SkiState state, boolean active) {
        state.active = active;
        state.heading = state.headingO = state.targetHeading = player.isLocalPlayer() ? player.getYRot() : player.yBodyRot;
        state.turnVelocity = 0;
        state.turn = 0;
        state.flags = 0;
        state.pushCooldown = 0;
        state.jumped = false;
        state.visualOffset = state.visualOffsetO = 0;
        state.sinkLift = state.sinkLiftO = 0;
        state.normal = state.normalO = UP;
        state.lean = state.leanO = 0;
        state.turnAnim = state.turnAnimO = 0;
        state.tuckAnim = state.tuckAnimO = 0;
        state.plowAnim = state.plowAnimO = 0;
        state.sideAnim = state.sideAnimO = 0;
        state.pushAnim = state.pushAnimO = 0;
        state.flip = state.flipO = state.flipVelocity = 0;
        state.spin = state.spinO = state.spinVelocity = 0;
        state.cameraFlip = state.cameraFlipO = 0;
        state.cameraSpin = state.cameraSpinO = 0;
        state.airAnim = state.airAnimO = 0;
        state.flipAnim = state.flipAnimO = 0;
        state.spinAnim = state.spinAnimO = 0;
        state.glideAnim = state.glideAnimO = 0;
        state.pushTicks = Integer.MAX_VALUE;
        state.wasPushing = false;
        state.ticksSinceSync = SYNC_INTERVAL;
        state.crashCooldown = 0;
        state.speed = 0;
        state.stillTicks = Integer.MAX_VALUE;
        state.airTicks = 0;
    }

    private static void updateStepHeight(Player player, boolean skiing) {
        var attribute = player.getAttribute(Attributes.STEP_HEIGHT);
        if(attribute == null) return;
        double bonus = skiing ? CarverConfig.STEP_HEIGHT_BONUS.get() : 0;
        var current = attribute.getModifier(STEP_HEIGHT_MODIFIER);
        if(bonus <= 0) {
            if(current != null) attribute.removeModifier(STEP_HEIGHT_MODIFIER);
        } else if(current == null || current.amount() != bonus) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(STEP_HEIGHT_MODIFIER, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void sync(SkiState state) {
        state.ticksSinceSync++;
        if(state.ticksSinceSync < SYNC_INTERVAL
                && state.flags == state.lastSentFlags
                && Math.abs(Mth.wrapDegrees(state.heading - state.lastSentHeading)) < 0.5f
                && Math.abs(state.turn - state.lastSentTurn) < 0.05f) return;
        state.ticksSinceSync = 0;
        state.lastSentHeading = state.heading;
        state.lastSentTurn = state.turn;
        state.lastSentFlags = state.flags;
        PacketDistributor.sendToServer(new ServerboundSkiStatePacket(state.heading, state.turn, state.flags));
    }

    private static double approachZero(double value, double amount) {
        return value > 0 ? Math.max(0, value - amount) : Math.min(0, value + amount);
    }

    private static Vec3 applyDrag(Vec3 velocity, double drag) {
        return velocity.scale(Math.max(0, 1 - velocity.length() * drag));
    }
}
