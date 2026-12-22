package net.liukrast.carver;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

import java.util.Locale;

public class CarverClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue LEAN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue MAX_LEAN_ANGLE;
    public static final ModConfigSpec.DoubleValue SLOPE_ALIGNMENT;
    public static final ModConfigSpec.DoubleValue SLOPE_LEAN;
    public static final ModConfigSpec.DoubleValue SPRAY_PARTICLES;
    public static final ModConfigSpec.BooleanValue VIEW_BOBBING;
    public static final ModConfigSpec.DoubleValue ARM_SIZE;
    public static final ModConfigSpec.DoubleValue ARM_DISTANCE;
    public static final ModConfigSpec.BooleanValue SHOW_WORN_GEAR;
    public static final ModConfigSpec.EnumValue<CarriedGearView> CARRIED_GEAR_VIEW;
    public static final ModConfigSpec.DoubleValue CARRIED_GEAR_TILT;
    public static final ModConfigSpec.BooleanValue TRICK_CAMERA;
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
        ARM_SIZE = builder.comment("Size of the arms and poles in first person, 1 is the size of the player model").defineInRange("armSize", 0.6, 0.3, 1.5);
        ARM_DISTANCE = builder.comment("How far the arms are pushed away from the camera in first person, in blocks").defineInRange("armDistance", 0.1, -0.3, 0.6);
        SHOW_WORN_GEAR = builder.comment("Show the skis or the snowboard on your feet in first person").define("showWornGear", true);
        CARRIED_GEAR_VIEW = builder.comment("How the skis or the snowboard you hold are shown in first person: on the shoulder as in third person, or in the hand like any other item").defineEnum("carriedGearView", CarriedGearView.HAND);
        CARRIED_GEAR_TILT = builder.comment("Raises (or lowers, if negative) the gear carried on the shoulder in the first person view, in degrees").defineInRange("carriedGearTilt", 0.0, -45, 45);
        TRICK_CAMERA = builder.comment("Rotate the first person camera with the body during flips and spins").define("trickCamera", true);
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

    public enum CarriedGearView implements TranslatableEnum {
        SHOULDER, HAND;

        @Override
        public Component getTranslatedName() {
            return Component.translatable("carver.configuration.carriedGearView." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static boolean carriesOnShoulder() {
        return CARRIED_GEAR_VIEW.get() == CarriedGearView.SHOULDER;
    }

    private CarverClientConfig() {}
}
