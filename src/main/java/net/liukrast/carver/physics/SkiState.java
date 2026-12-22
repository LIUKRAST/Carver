package net.liukrast.carver.physics;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SkiState {
    private static final Vec3 UP = new Vec3(0, 1, 0);

    public static final int FLAG_TUCK = 1;
    public static final int FLAG_BRAKE = 1 << 1;
    public static final int FLAG_PUSH = 1 << 2;
    public static final int FLAG_GROUNDED = 1 << 3;
    public static final int FLAG_SIDE_BRAKE = 1 << 4;
    public static final int FLAG_SIDE_RIGHT = 1 << 5;
    public static final int FLAG_FLIP_FORWARD = 1 << 6;
    public static final int FLAG_FLIP_BACK = 1 << 7;
    public static final int FLAG_SPIN_LEFT = 1 << 8;
    public static final int FLAG_SPIN_RIGHT = 1 << 9;
    public static final int FLAG_GLIDE = 1 << 10;

    public static final float MOVING_SPEED = 0.05f;
    public static final int STOP_DELAY = 10;
    public static final float SKI_THICKNESS = 1.05f / 16f;


    boolean active;
    float heading;
    float headingO;
    float targetHeading;
    float turnVelocity;
    float turn;
    int flags;

    boolean inputForward;
    boolean inputBack;
    boolean inputLeft;
    boolean inputRight;
    boolean inputTuck;
    boolean inputJump;
    boolean jumped;
    int pushCooldown;
    SkiSurface surface = SkiSurface.GROUND;

    float visualOffset;
    float visualOffsetO;
    float sinkLift;
    float sinkLiftO;

    Vec3 normal = UP;
    Vec3 normalO = UP;
    float lean;
    float leanO;
    float turnAnim;
    float turnAnimO;
    float tuckAnim;
    float tuckAnimO;
    float plowAnim;
    float plowAnimO;
    float sideAnim;
    float sideAnimO;
    float pushAnim;
    float pushAnimO;
    float flip;
    float flipO;
    float flipVelocity;
    float spin;
    float spinO;
    float spinVelocity;
    float cameraFlip;
    float cameraFlipO;
    float cameraSpin;
    float cameraSpinO;
    float airAnim;
    float airAnimO;
    float flipAnim;
    float flipAnimO;
    float spinAnim;
    float spinAnimO;
    float glideAnim;
    float glideAnimO;
    int pushTicks = Integer.MAX_VALUE;
    int pushCount;
    boolean wasPushing;

    float lastSentHeading;
    float lastSentTurn;
    int lastSentFlags;
    int ticksSinceSync;
    int crashCooldown;
    float speed;
    int airTicks;
    int stillTicks = Integer.MAX_VALUE;

    Vec3 serverLastPos;
    double serverSpeed;
    double wearProgress;
    long lastCrashTime = Long.MIN_VALUE / 2;
    float pendingCrashImpact;

    public void setInput(boolean forward, boolean back, boolean left, boolean right, boolean tuck, boolean jump) {
        this.inputForward = forward;
        this.inputBack = back;
        this.inputLeft = left;
        this.inputRight = right;
        this.inputTuck = tuck;
        this.inputJump = jump;
    }

    public void applyRemote(float heading, float turn, int flags) {
        if(!active) {
            this.heading = heading;
            this.headingO = heading;
        }
        this.targetHeading = heading;
        this.turn = turn;
        this.flags = flags;
    }

    public boolean isActive() {
        return active;
    }

    public float getHeading(float partialTick) {
        return Mth.rotLerp(partialTick, headingO, heading);
    }

    public float getHeading() {
        return heading;
    }

    public float getTargetHeading() {
        return targetHeading;
    }

    public float getTurn() {
        return turn;
    }

    public int getFlags() {
        return flags;
    }

    public boolean isTucking() {
        return (flags & FLAG_TUCK) != 0;
    }

    public boolean isBraking() {
        return (flags & FLAG_BRAKE) != 0;
    }

    public boolean isPushing() {
        return (flags & FLAG_PUSH) != 0;
    }

    public boolean isGrounded() {
        return (flags & FLAG_GROUNDED) != 0;
    }

    public boolean isSideBraking() {
        return (flags & FLAG_SIDE_BRAKE) != 0;
    }

    public int getSideBrakeDirection() {
        if(!isSideBraking()) return 0;
        return (flags & FLAG_SIDE_RIGHT) != 0 ? 1 : -1;
    }

    public int getFlipDirection() {
        return ((flags & FLAG_FLIP_FORWARD) != 0 ? 1 : 0) - ((flags & FLAG_FLIP_BACK) != 0 ? 1 : 0);
    }

    public int getSpinDirection() {
        return ((flags & FLAG_SPIN_RIGHT) != 0 ? 1 : 0) - ((flags & FLAG_SPIN_LEFT) != 0 ? 1 : 0);
    }

    public float getFlip(float partialTick) {
        return Mth.lerp(partialTick, flipO, flip);
    }

    public float getCameraFlip(float partialTick) {
        return Mth.lerp(partialTick, cameraFlipO, cameraFlip);
    }

    public float getCameraSpin(float partialTick) {
        return Mth.lerp(partialTick, cameraSpinO, cameraSpin);
    }

    public float getSpin(float partialTick) {
        return Mth.lerp(partialTick, spinO, spin);
    }

    public float getSpeed() {
        return speed;
    }

    public boolean isMoving() {
        return active && stillTicks < STOP_DELAY;
    }

    public SkiSurface getSurface() {
        return surface;
    }

    public float getVisualOffset(float partialTick) {
        return Mth.lerp(partialTick, visualOffsetO, visualOffset);
    }

    public float getRenderLift(float partialTick) {
        return SKI_THICKNESS + Mth.lerp(partialTick, sinkLiftO, sinkLift);
    }

    public Vec3 getNormal(float partialTick) {
        return normalO.lerp(normal, partialTick).normalize();
    }

    public float getLean(float partialTick) {
        return Mth.lerp(partialTick, leanO, lean);
    }

    public float getTurnAnim(float partialTick) {
        return Mth.lerp(partialTick, turnAnimO, turnAnim);
    }

    public float getTuckAnim(float partialTick) {
        return Mth.lerp(partialTick, tuckAnimO, tuckAnim);
    }

    public float getPlowAnim(float partialTick) {
        return Mth.lerp(partialTick, plowAnimO, plowAnim);
    }

    public float getSideAnim(float partialTick) {
        return Mth.lerp(partialTick, sideAnimO, sideAnim);
    }

    public float getPushAnim(float partialTick) {
        return Mth.lerp(partialTick, pushAnimO, pushAnim);
    }

    public boolean isGliding() {
        return (flags & FLAG_GLIDE) != 0;
    }

    public float getGlideAnim(float partialTick) {
        return Mth.lerp(partialTick, glideAnimO, glideAnim);
    }

    public float getAirAnim(float partialTick) {
        return Mth.lerp(partialTick, airAnimO, airAnim);
    }

    public float getFlipAnim(float partialTick) {
        return Mth.lerp(partialTick, flipAnimO, flipAnim);
    }

    public float getSpinAnim(float partialTick) {
        return Mth.lerp(partialTick, spinAnimO, spinAnim);
    }

    public float getPushProgress(float partialTick, int duration) {
        if(pushTicks == Integer.MAX_VALUE) return 1;
        return Mth.clamp((pushTicks + partialTick) / Math.max(1, duration), 0, 1);
    }

    public int getPushSide() {
        return (pushCount & 1) == 0 ? 1 : -1;
    }
}
