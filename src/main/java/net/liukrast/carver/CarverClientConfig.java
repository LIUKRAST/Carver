package net.liukrast.carver;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CarverClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue LEAN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue MAX_LEAN_ANGLE;
    public static final ModConfigSpec.DoubleValue SLOPE_ALIGNMENT;
    public static final ModConfigSpec.DoubleValue SLOPE_LEAN;
    public static final ModConfigSpec.DoubleValue SPRAY_PARTICLES;
    public static final ModConfigSpec.BooleanValue VIEW_BOBBING;
    public static final ModConfigSpec.DoubleValue ARM_SCALE;
    public static final ModConfigSpec.DoubleValue ARM_DISTANCE;
    public static final ModConfigSpec.DoubleValue SKI_VOLUME;
    public static final ModConfigSpec.BooleanValue WIND_SOUND;
    public static final ModConfigSpec.IntValue TRAIL_DURATION;
    public static final ModConfigSpec.IntValue TRAIL_MAX_CELLS;

    static {
        var builder = new ModConfigSpec.Builder();

        builder.push("visual");
        LEAN_MULTIPLIER = builder.comment("Multiplier of the whole body lean in turns and side stops").defineInRange("leanMultiplier", 1.0, 0, 2);
        MAX_LEAN_ANGLE = builder.comment("Maximum whole body lean in degrees").defineInRange("maxLeanAngle", 40.0, 0, 80);
        SLOPE_ALIGNMENT = builder.comment("How much the skier tilts to follow the slope, 0 is vertical and 1 is perpendicular to the slope").defineInRange("slopeAlignment", 0.5, 0, 1);
        SLOPE_LEAN = builder.comment("How much the body leans into the hill when crossing a slope, as a fraction of the turn pose per 45 degrees of slope").defineInRange("slopeLean", 0.5, 0, 2);
        SPRAY_PARTICLES = builder.comment("Amount of snow sprayed when turning and side stopping, 0 disables it").defineInRange("sprayParticles", 1.0, 0, 3);
        VIEW_BOBBING = builder.comment("Keep the vanilla view bobbing while skiing. It follows the distance travelled, so at ski speeds it shakes the camera a lot").define("viewBobbing", false);
        builder.pop();

        builder.push("firstPerson");
        ARM_SCALE = builder.comment("Size of the arms holding the poles in first person").defineInRange("armScale", 0.8, 0.3, 1.5);
        ARM_DISTANCE = builder.comment("How far the arms are pushed away from the camera in first person, in blocks").defineInRange("armDistance", 0.1, -0.3, 0.6);
        builder.pop();

        builder.push("sounds");
        SKI_VOLUME = builder.comment("Volume multiplier of all the ski sounds, 0 mutes them").defineInRange("skiVolume", 1.0, 0, 2);
        WIND_SOUND = builder.comment("Play the wind sound at high speed").define("windSound", true);
        builder.pop();

        builder.push("trails");
        TRAIL_DURATION = builder.comment("Seconds the ski trails stay on snow and ice before fading away, 0 disables them").defineInRange("trailDuration", 90, 0, 1800);
        TRAIL_MAX_CELLS = builder.comment("Maximum amount of block faces holding trails at once, the oldest are removed first").defineInRange("trailMaxCells", 8192, 256, 16384);
        builder.pop();

        SPEC = builder.build();
    }

    private CarverClientConfig() {}
}
