package net.liukrast.carver.world.entity;

import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiSurface;
import net.liukrast.carver.physics.SkiTerrain;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverWood;
import net.liukrast.carver.world.item.SledItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
public class SledEntity extends VehicleEntity {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(SledEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final String ITEM_KEY = "item";
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final double GROUND_STICK = 0.05;
    private static final double SNAP_DISTANCE = 0.6;
    private static final double TURN_FALLOFF = 0.5;
    private static final float TURN_SMOOTHING = 0.3f;
    private static final double REST_SPEED_SQR = 1.0E-5;
    private static final int LERP_STEPS = 3;
    private static final float RENDER_OFFSET = 1 / 16f;
    public static final int MAX_PASSENGERS = 2;
    private static final double SOLO_SEAT = -0.2;
    private static final double FRONT_SEAT = 0.15;
    private static final double BACK_SEAT = -0.6;
    private static final double HALF_LENGTH = 29 / 32.0;
    private static final float PART_WIDTH = 0.75f;
    private static final float PART_HEIGHT = 0.5f;
    private static final double PART_OFFSET = HALF_LENGTH - PART_WIDTH / 2;

    private float turnVelocity;
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private Vec3 normal = UP;
    private Vec3 normalO = UP;
    private float sinkLift;
    private float sinkLiftO;
    private final SledPart front;
    private final SledPart back;
    private final SledPart[] parts;

    public SledEntity(EntityType<? extends SledEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
        this.front = new SledPart(this, PART_WIDTH, PART_HEIGHT);
        this.back = new SledPart(this, PART_WIDTH, PART_HEIGHT);
        this.parts = new SledPart[]{front, back};
        setId(ENTITY_COUNTER.getAndAdd(parts.length + 1) + 1);
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for(int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return parts;
    }

    private void updateParts() {
        Vec3 forward = forward();
        placePart(front, forward.scale(PART_OFFSET));
        placePart(back, forward.scale(-PART_OFFSET));
    }

    private void placePart(SledPart part, Vec3 offset) {
        Vec3 old = part.position();
        part.setPos(getX() + offset.x, getY(), getZ() + offset.z);
        part.xo = part.xOld = old.x;
        part.yo = part.yOld = old.y;
        part.zo = part.zOld = old.z;
    }

    private Vec3 forward() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(HALF_LENGTH, 0.2, HALF_LENGTH);
    }

    public SledEntity(EntityType<? extends SledEntity> type, Level level, double x, double y, double z) {
        this(type, level);
        setPos(x, y, z);
        xo = x;
        yo = y;
        zo = z;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM, new ItemStack(defaultItem()));
    }

    private static Item defaultItem() {
        return CarverItems.SLEDS.get(CarverWood.DEFAULT).get();
    }

    public void setItem(Item item) {
        entityData.set(DATA_ITEM, new ItemStack(item));
    }

    public Item getItem() {
        return getDropItem();
    }

    @Override
    protected Item getDropItem() {
        return entityData.get(DATA_ITEM).getItem();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    @Override
    public float maxUpStep() {
        return 1.0f;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return (entity.canBeCollidedWith() || entity.isPushable()) && !isPassengerOfSameVehicle(entity);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < MAX_PASSENGERS;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if(result != InteractionResult.PASS) return result;
        if(player.isSecondaryUseActive()) return InteractionResult.PASS;
        if(level().isClientSide) return InteractionResult.SUCCESS;
        return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        super.positionRider(passenger, callback);
        clampRotation(passenger);
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        clampRotation(passenger);
    }

    private void clampRotation(Entity passenger) {
        passenger.setYBodyRot(getYRot());
        float delta = Mth.wrapDegrees(passenger.getYRot() - getYRot());
        float clamped = Mth.clamp(delta, -105, 105);
        passenger.yRotO += clamped - delta;
        passenger.setYRot(passenger.getYRot() + clamped - delta);
        passenger.setYHeadRot(passenger.getYRot());
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYRot = yRot;
        lerpSteps = LERP_STEPS;
    }

    @Override
    public double lerpTargetX() {
        return lerpSteps > 0 ? lerpX : getX();
    }

    @Override
    public double lerpTargetY() {
        return lerpSteps > 0 ? lerpY : getY();
    }

    @Override
    public double lerpTargetZ() {
        return lerpSteps > 0 ? lerpZ : getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return lerpSteps > 0 ? (float) lerpYRot : getYRot();
    }

    @Override
    public void tick() {
        if(getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
        if(getDamage() > 0) setDamage(getDamage() - 1);
        super.tick();
        tickLerp();
        if(isControlledByLocalInstance()) travel();
        else setDeltaMovement(Vec3.ZERO);
        if(level().isClientSide) {
            normalO = normal;
            Vec3 target = onGround() ? new SkiTerrain(this).normal(getX(), getZ(), CarverConfig.MAX_SLOPE.get()) : UP;
            normal = normal.lerp(target, 0.3).normalize();
            sinkLiftO = sinkLift;
            sinkLift += (SkiPhysics.sinkDepth(this) - sinkLift) * SkiPhysics.SINK_LIFT_SMOOTHING;
        }
        checkInsideBlocks();
        updateParts();
    }

    private void tickLerp() {
        if(isControlledByLocalInstance()) {
            lerpSteps = 0;
            syncPacketPositionCodec(getX(), getY(), getZ());
        }
        if(lerpSteps > 0) {
            lerpPositionAndRotationStep(lerpSteps, lerpX, lerpY, lerpZ, lerpYRot, getXRot());
            lerpSteps--;
        }
    }

    private void travel() {
        float forwardInput = 0;
        float turnInput = 0;
        if(getControllingPassenger() instanceof Player player) {
            forwardInput = Math.signum(player.zza);
            turnInput = -Math.signum(player.xxa);
        }

        Vec3 velocity = getDeltaMovement();
        double speed = velocity.horizontalDistance();
        float rate = (float) (CarverConfig.SLED_TURN_SPEED.get() / (1 + speed * TURN_FALLOFF));
        turnVelocity += (turnInput * rate - turnVelocity) * TURN_SMOOTHING;
        setYRot(Mth.wrapDegrees(getYRot() + turnVelocity));

        boolean grounded = onGround();
        velocity = grounded ? groundVelocity(velocity, forwardInput) : airVelocity(velocity);
        Vec3 motion = grounded ? new Vec3(velocity.x, Math.min(velocity.y, 0) - GROUND_STICK, velocity.z) : velocity;
        setDeltaMovement(velocity);
        move(MoverType.SELF, motion);

        if(grounded && !onGround() && velocity.y <= 0.02 && !level().noCollision(this, getBoundingBox().expandTowards(0, -SNAP_DISTANCE, 0)))
            move(MoverType.SELF, new Vec3(0, -SNAP_DISTANCE, 0));

        Vec3 after = getDeltaMovement();
        double vy = verticalCollision && !verticalCollisionBelow ? Math.min(velocity.y, 0) : velocity.y;
        setDeltaMovement(after.x, onGround() ? Math.min(vy, 0) : vy, after.z);
    }

    private Vec3 groundVelocity(Vec3 velocity, float forwardInput) {
        Vec3 normal = new SkiTerrain(this).normal(getX(), getZ(), CarverConfig.MAX_SLOPE.get());
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        Vec3 heading = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 forward = heading.subtract(normal.scale(heading.dot(normal))).normalize();
        Vec3 side = normal.cross(forward).normalize();
        SkiSurface surface = SkiSurface.at(this);

        double gravity = getGravity() * CarverConfig.SLOPE_GRAVITY.get();
        velocity = velocity.subtract(normal.scale(velocity.dot(normal)))
                .add(normal.scale(normal.y * gravity))
                .add(0, -gravity, 0);

        double vf = velocity.dot(forward);
        double vl = velocity.dot(side);
        double grip = surface.grip() * CarverConfig.SLED_GRIP.get();
        double gripped = vl * (1 - grip);
        if(Math.abs(vf) > 0.02) vf += Math.signum(vf) * (Math.abs(vl) - Math.abs(gripped)) * CarverConfig.CARVE_EFFICIENCY.get() * 0.5;
        vl = approachZero(gripped, surface.edgeHold() * normal.y);

        double friction = surface.friction() * normal.y * CarverConfig.SLED_FRICTION_MULTIPLIER.get();
        if(forwardInput < 0) friction += CarverConfig.SLED_BRAKE_STRENGTH.get();
        vf = approachZero(vf, friction);

        boolean pushed = false;
        double pushMax = CarverConfig.SLED_PUSH_MAX_SPEED.get();
        if(forwardInput > 0 && CarverConfig.SLED_PUSH.get() && vf * vf + vl * vl < pushMax * pushMax) {
            vf = Math.min(vf + CarverConfig.SLED_PUSH_STRENGTH.get(), pushMax);
            pushed = true;
        }

        velocity = forward.scale(vf).add(side.scale(vl));
        velocity = velocity.scale(Math.max(0, 1 - velocity.length() * CarverConfig.DRAG.get()));
        if(!pushed && velocity.lengthSqr() < REST_SPEED_SQR) return Vec3.ZERO;
        double max = CarverConfig.MAX_SPEED.get();
        return velocity.lengthSqr() > max * max ? velocity.normalize().scale(max) : velocity;
    }

    private Vec3 airVelocity(Vec3 velocity) {
        return new Vec3(velocity.x * 0.99, (velocity.y - getGravity()) * 0.98, velocity.z * 0.99);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.08;
    }

    public float getRenderLift(float partialTick) {
        return RENDER_OFFSET + Mth.lerp(partialTick, sinkLiftO, sinkLift);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        Vec3 point = super.getPassengerAttachmentPoint(entity, dimensions, partialTick);
        List<Entity> passengers = getPassengers();
        int seat = passengers.indexOf(entity);
        double along = passengers.size() < 2 ? SOLO_SEAT : seat <= 0 ? FRONT_SEAT : BACK_SEAT;
        point = point.add(new Vec3(0, 0, along).yRot(-getYRot() * Mth.DEG_TO_RAD));
        return level().isClientSide ? point.add(0, getRenderLift(partialTick), 0) : point;
    }

    public Vec3 getNormal(float partialTick) {
        return normalO.lerp(normal, partialTick).normalize();
    }

    private static double approachZero(double value, double amount) {
        return value > 0 ? Math.max(0, value - amount) : Math.min(0, value + amount);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString(ITEM_KEY, BuiltInRegistries.ITEM.getKey(getItem()).toString());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag.getString(ITEM_KEY));
        setItem(BuiltInRegistries.ITEM.getOptional(id).filter(SledItem.class::isInstance).orElseGet(SledEntity::defaultItem));
    }
}
