package net.liukrast.carver;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CarverConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue SLOPE_GRAVITY;
    public static final ModConfigSpec.DoubleValue MAX_SPEED;
    public static final ModConfigSpec.DoubleValue DRAG;
    public static final ModConfigSpec.DoubleValue TUCK_DRAG;
    public static final ModConfigSpec.DoubleValue CARVE_EFFICIENCY;
    public static final ModConfigSpec.DoubleValue MAX_SLOPE;
    public static final ModConfigSpec.DoubleValue SNAP_DISTANCE;
    public static final ModConfigSpec.DoubleValue MIN_SNAP_DISTANCE;
    public static final ModConfigSpec.DoubleValue SNAP_FULL_SPEED;
    public static final ModConfigSpec.DoubleValue SNAP_MIN_SPEED;
    public static final ModConfigSpec.DoubleValue STEP_HEIGHT_BONUS;

    public static final ModConfigSpec.DoubleValue SNOW_FRICTION;
    public static final ModConfigSpec.DoubleValue SNOW_GRIP;
    public static final ModConfigSpec.DoubleValue SNOW_EDGE_HOLD;
    public static final ModConfigSpec.DoubleValue ICE_FRICTION;
    public static final ModConfigSpec.DoubleValue ICE_GRIP;
    public static final ModConfigSpec.DoubleValue ICE_EDGE_HOLD;
    public static final ModConfigSpec.DoubleValue GROUND_FRICTION;
    public static final ModConfigSpec.DoubleValue GROUND_GRIP;
    public static final ModConfigSpec.DoubleValue GROUND_EDGE_HOLD;
    public static final ModConfigSpec.DoubleValue SNOW_WEAR;
    public static final ModConfigSpec.DoubleValue ICE_WEAR;
    public static final ModConfigSpec.DoubleValue GROUND_WEAR;
    public static final ModConfigSpec.DoubleValue ABRASIVE_WEAR_MULTIPLIER;

    public static final ModConfigSpec.DoubleValue CRASH_MIN_SPEED;
    public static final ModConfigSpec.DoubleValue CRASH_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue SOFT_CRASH_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue CRASH_SKI_WEAR;

    public static final ModConfigSpec.DoubleValue TURN_SPEED;
    public static final ModConfigSpec.DoubleValue TURN_SMOOTHING;
    public static final ModConfigSpec.DoubleValue TURN_SPEED_FALLOFF;
    public static final ModConfigSpec.DoubleValue TUCK_TURN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue AIR_TURN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue CARVE_DRAG;
    public static final ModConfigSpec.DoubleValue BRAKE_STRENGTH;
    public static final ModConfigSpec.DoubleValue SIDE_BRAKE_STRENGTH;
    public static final ModConfigSpec.DoubleValue SIDE_BRAKE_TURN_SPEED;
    public static final ModConfigSpec.BooleanValue SKI_PUSH;
    public static final ModConfigSpec.BooleanValue SNOWBOARD_PUSH;
    public static final ModConfigSpec.DoubleValue PUSH_STRENGTH;
    public static final ModConfigSpec.DoubleValue PUSH_MAX_SPEED;
    public static final ModConfigSpec.IntValue PUSH_COOLDOWN;

    public static final ModConfigSpec.DoubleValue FLIP_SPEED;
    public static final ModConfigSpec.DoubleValue SPIN_SPEED;
    public static final ModConfigSpec.DoubleValue TRICK_ACCELERATION;
    public static final ModConfigSpec.DoubleValue LANDING_TOLERANCE;
    public static final ModConfigSpec.DoubleValue SKI_JUMP_LIFT;
    public static final ModConfigSpec.DoubleValue BAIL_DAMAGE;
    public static final ModConfigSpec.DoubleValue BAIL_SPEED_KEPT;

    public static final ModConfigSpec.DoubleValue SLED_TURN_SPEED;
    public static final ModConfigSpec.DoubleValue SLED_GRIP;
    public static final ModConfigSpec.DoubleValue SLED_FRICTION_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue SLED_BRAKE_STRENGTH;
    public static final ModConfigSpec.BooleanValue SLED_PUSH;
    public static final ModConfigSpec.DoubleValue SLED_PUSH_STRENGTH;
    public static final ModConfigSpec.DoubleValue SLED_PUSH_MAX_SPEED;

    public static final ModConfigSpec.DoubleValue FALL_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue VISUAL_SMOOTHING;

    static {
        var builder = new ModConfigSpec.Builder();

        builder.push("physics");
        SLOPE_GRAVITY = builder.comment("Fraction of gravity that pulls the skier down the slope").defineInRange("slopeGravity", 0.45, 0, 4);
        MAX_SPEED = builder.comment("Maximum speed in blocks per tick").defineInRange("maxSpeed", 1.8, 0.1, 8);
        DRAG = builder.comment("Quadratic air drag while standing").defineInRange("drag", 0.016, 0, 1);
        TUCK_DRAG = builder.comment("Quadratic air drag while tucking").defineInRange("tuckDrag", 0.0065, 0, 1);
        CARVE_EFFICIENCY = builder.comment("Fraction of sideways speed converted into forward speed when carving").defineInRange("carveEfficiency", 0.85, 0, 1);
        MAX_SLOPE = builder.comment("Maximum terrain gradient considered as a slope").defineInRange("maxSlope", 1.5, 0, 10);
        SNAP_DISTANCE = builder.comment("Maximum drop the skier sticks to the ground over at low speed").defineInRange("snapDistance", 1.05, 0, 3);
        MIN_SNAP_DISTANCE = builder.comment("Maximum drop the skier sticks to the ground over at high speed").defineInRange("minSnapDistance", 0.55, 0, 3);
        SNAP_FULL_SPEED = builder.comment("Speed below which the full snap distance is used").defineInRange("snapFullSpeed", 0.4, 0, 8);
        SNAP_MIN_SPEED = builder.comment("Speed above which the minimum snap distance is used").defineInRange("snapMinSpeed", 1.0, 0, 8);
        STEP_HEIGHT_BONUS = builder.comment("Extra step height while skiing").defineInRange("stepHeightBonus", 0.5, 0, 3);
        builder.pop();

        builder.push("surfaces");
        SNOW_FRICTION = builder.defineInRange("snowFriction", 0.0015, 0, 1);
        SNOW_GRIP = builder.defineInRange("snowGrip", 0.3, 0, 1);
        SNOW_EDGE_HOLD = builder.defineInRange("snowEdgeHold", 0.04, 0, 1);
        ICE_FRICTION = builder.defineInRange("iceFriction", 0.0004, 0, 1);
        ICE_GRIP = builder.defineInRange("iceGrip", 0.02, 0, 1);
        ICE_EDGE_HOLD = builder.defineInRange("iceEdgeHold", 0.0005, 0, 1);
        GROUND_FRICTION = builder.defineInRange("groundFriction", 0.04, 0, 1);
        GROUND_GRIP = builder.defineInRange("groundGrip", 0.6, 0, 1);
        GROUND_EDGE_HOLD = builder.defineInRange("groundEdgeHold", 0.06, 0, 1);
        builder.pop();

        builder.push("wear");
        SNOW_WEAR = builder.comment("Ski durability lost per block travelled on snow").defineInRange("snowWear", 0.01, 0, 10);
        ICE_WEAR = builder.comment("Ski durability lost per block travelled on ice").defineInRange("iceWear", 0.02, 0, 10);
        GROUND_WEAR = builder.comment("Ski durability lost per block travelled on any other ground").defineInRange("groundWear", 0.5, 0, 10);
        ABRASIVE_WEAR_MULTIPLIER = builder.comment("Wear multiplier on blocks in the carver:ski_abrasive tag").defineInRange("abrasiveWearMultiplier", 2.0, 0, 100);
        builder.pop();

        builder.push("crash");
        CRASH_MIN_SPEED = builder.comment("Speed lost in a wall hit, in blocks per tick, above which the skier takes damage").defineInRange("crashMinSpeed", 0.5, 0, 8);
        CRASH_DAMAGE_MULTIPLIER = builder.comment("Damage per block per tick of speed lost above the threshold").defineInRange("crashDamageMultiplier", 15.0, 0, 1000);
        SOFT_CRASH_MULTIPLIER = builder.comment("Damage multiplier when hitting blocks in the carver:soft_crash tag").defineInRange("softCrashMultiplier", 0.2, 0, 1);
        CRASH_SKI_WEAR = builder.comment("Ski durability lost per point of crash damage").defineInRange("crashSkiWear", 1.0, 0, 100);
        builder.pop();

        builder.push("controls");
        TURN_SPEED = builder.comment("Turn rate in degrees per tick").defineInRange("turnSpeed", 4.5, 0, 45);
        TURN_SMOOTHING = builder.defineInRange("turnSmoothing", 0.3, 0.01, 1);
        TURN_SPEED_FALLOFF = builder.comment("How much speed reduces the turn rate").defineInRange("turnSpeedFalloff", 0.5, 0, 10);
        TUCK_TURN_MULTIPLIER = builder.defineInRange("tuckTurnMultiplier", 0.5, 0, 1);
        AIR_TURN_MULTIPLIER = builder.defineInRange("airTurnMultiplier", 0.8, 0, 2);
        CARVE_DRAG = builder.comment("Speed lost per tick while turning at full rate").defineInRange("carveDrag", 0.004, 0, 1);
        BRAKE_STRENGTH = builder.comment("Snowplow deceleration").defineInRange("brakeStrength", 0.03, 0, 1);
        SIDE_BRAKE_STRENGTH = builder.comment("Side stop deceleration").defineInRange("sideBrakeStrength", 0.05, 0, 1);
        SIDE_BRAKE_TURN_SPEED = builder.comment("How fast the skis rotate sideways during a side stop, in degrees per tick").defineInRange("sideBrakeTurnSpeed", 12.0, 0, 90);
        SKI_PUSH = builder.comment("Whether skis can push forward with the poles").define("skiPush", true);
        SNOWBOARD_PUSH = builder.comment("Whether snowboards can push forward").define("snowboardPush", false);
        PUSH_STRENGTH = builder.defineInRange("pushStrength", 0.07, 0, 1);
        PUSH_MAX_SPEED = builder.comment("Pushing only works below this speed").defineInRange("pushMaxSpeed", 0.3, 0, 4);
        PUSH_COOLDOWN = builder.comment("Ticks between two pushes").defineInRange("pushCooldown", 10, 0, 200);
        builder.pop();

        builder.push("tricks");
        FLIP_SPEED = builder.comment("Flip rotation speed in degrees per tick").defineInRange("flipSpeed", 18.0, 0, 90);
        SPIN_SPEED = builder.comment("Spin rotation speed in degrees per tick").defineInRange("spinSpeed", 20.0, 0, 90);
        TRICK_ACCELERATION = builder.comment("How quickly flips and spins reach full speed and stop").defineInRange("trickAcceleration", 0.3, 0.01, 1);
        LANDING_TOLERANCE = builder.comment("Maximum degrees away from upright and straight for a clean landing").defineInRange("landingTolerance", 45.0, 0, 180);
        SKI_JUMP_LIFT = builder.comment("Share of gravity cancelled while flying with the skis spread (hold forward in the air)").defineInRange("skiJumpLift", 0.45, 0, 1);
        BAIL_DAMAGE = builder.comment("Damage taken when landing a trick badly").defineInRange("bailDamage", 3.0, 0, 100);
        BAIL_SPEED_KEPT = builder.comment("Fraction of speed kept after landing a trick badly").defineInRange("bailSpeedKept", 0.25, 0, 1);
        builder.pop();

        builder.push("sled");
        SLED_TURN_SPEED = builder.comment("Sled turn rate in degrees per tick").defineInRange("sledTurnSpeed", 3.0, 0, 45);
        SLED_GRIP = builder.comment("Fraction of the surface grip the sled runners keep").defineInRange("sledGrip", 0.6, 0, 1);
        SLED_FRICTION_MULTIPLIER = builder.comment("Sled friction compared to skis").defineInRange("sledFrictionMultiplier", 1.5, 0, 10);
        SLED_BRAKE_STRENGTH = builder.comment("Sled deceleration while braking with the feet").defineInRange("sledBrakeStrength", 0.025, 0, 1);
        SLED_PUSH = builder.comment("Whether the sled can be pushed forward with the hands").define("sledPush", true);
        SLED_PUSH_STRENGTH = builder.comment("Speed gained per tick pushing the sled with the hands").defineInRange("sledPushStrength", 0.015, 0, 1);
        SLED_PUSH_MAX_SPEED = builder.comment("Pushing the sled only works below this speed").defineInRange("sledPushMaxSpeed", 0.15, 0, 4);
        builder.pop();

        builder.push("misc");
        FALL_DAMAGE_MULTIPLIER = builder.comment("Fall damage multiplier when landing on snow with skis").defineInRange("fallDamageMultiplier", 0.4, 0, 1);
        VISUAL_SMOOTHING = builder.comment("How quickly the view follows block steps").defineInRange("visualSmoothing", 0.35, 0.01, 1);
        builder.pop();

        SPEC = builder.build();
    }

    private CarverConfig() {}
}
