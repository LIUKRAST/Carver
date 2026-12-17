package net.liukrast.carver.client.model;

import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.liukrast.carver.world.item.SkisItem;
import org.jetbrains.annotations.Nullable;

public class SkiAnimation {
    public static boolean renderingFirstPersonHand;

    public static boolean hidesHeldItems(Player player) {
        return SkiPhysics.state(player).isMoving() && !player.isUsingItem();
    }

    public static final float CARRY_ARM_PITCH = -0.95f;
    public static final float TUCK_LEG_PITCH = 0.5f;
    public static final float TUCK_POLE_PITCH = -0.3f;
    public static final float SKI_CAPE_MAX_ANGLE = 25f;
    public static final float BOARD_KNEE = 0.45f;
    public static final float BOARD_TUCK_KNEE = 0.85f;
    public static final float BOARD_BODY_PITCH = 0.25f;
    public static final float BOARD_LEG_X = 4.2f;

    @Nullable
    public static HumanoidArm carryArm(Player player) {
        if(SkiPhysics.state(player).isActive()) return null;
        if(player.getMainHandItem().getItem() instanceof SkisItem) return player.getMainArm();
        if(player.getOffhandItem().getItem() instanceof SkisItem) return player.getMainArm().getOpposite();
        return null;
    }

    public static void carryPose(HumanoidModel<?> m, Player player) {
        HumanoidArm side = carryArm(player);
        if(side == null) return;
        if(m.attackTime > 0 && player.swingingArm != null
                && (player.swingingArm == InteractionHand.MAIN_HAND) == (side == player.getMainArm())) return;
        ModelPart arm = side == HumanoidArm.RIGHT ? m.rightArm : m.leftArm;
        float s = side == HumanoidArm.RIGHT ? 1 : -1;
        arm.xRot = CARRY_ARM_PITCH + (m.crouching ? 0.4f : 0);
        arm.yRot = -0.1f * s;
        arm.zRot = 0.05f * s;
    }

    public static void followBody(PoseStack poseStack, EntityModel<?> model, LivingEntity entity) {
        if(!(model instanceof PlayerModel<?> pm) || !(entity instanceof Player player) || !SkiPhysics.state(player).isActive()) return;
        pm.body.translateAndRotate(poseStack);
    }

    public static float poleTilt(ModelPart arm, Player player, float partialTick) {
        float w = SkiPhysics.state(player).getTuckAnim(partialTick);
        if(w <= 0) return 0;
        return w * (TUCK_POLE_PITCH - arm.xRot);
    }

    public static float capeAngle(float angle, Player player) {
        if(!SkiPhysics.state(player).isActive()) return angle;
        if(player.isCrouching()) angle -= 25;
        return Mth.clamp(angle, 6, SKI_CAPE_MAX_ANGLE);
    }

    public static void resetPose(HumanoidModel<?> m) {
        m.head.resetPose();
        m.body.resetPose();
        m.rightArm.resetPose();
        m.leftArm.resetPose();
        m.rightLeg.resetPose();
        m.leftLeg.resetPose();
    }

    public static void setupAnim(PlayerModel<?> m, Player player, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

        SkiState state = SkiPhysics.state(player);
        float partialTick = Mth.clamp(ageInTicks - player.tickCount, 0, 1);
        float curve = Mth.clamp(state.getTurnAnim(partialTick) + slopeCurve(state, partialTick), -1, 1);
        if(SkiPhysics.isSnowboarding(player)) {
            snowboard(m, state, partialTick, curve);
            m.hat.copyFrom(m.head);
            return;
        }

        m.head.x = curve(curve, -3, 0, 3);
        m.head.y = curve(curve, 8, 0, 8);
        m.head.z = -Mth.abs(curve);
        m.head.yRot = Mth.clamp(m.head.yRot, -Mth.HALF_PI, Mth.HALF_PI);
        m.head.zRot = -0.2f * curve;

        m.body.x = curve(curve, -2, 0, 2);
        m.body.y = curve(curve, 7, 0, 7);
        m.body.z = curve(curve, -1, 0, -1);
        m.body.xRot = 0.2182f * Mth.abs(curve);
        m.body.yRot = 0;
        m.body.zRot = -0.7854f * curve;

        m.rightArm.x = curve(curve, -6, -5, -2);
        m.rightArm.y = curve(curve, 12, 2, 4);
        m.rightArm.z = 0;
        m.rightArm.xRot = 0;
        m.rightArm.yRot = 0;
        m.rightArm.zRot = curve(curve, 0.3927f, 0, 1.2654f);

        m.leftArm.x = curve(curve, 2, 5, 6);
        m.leftArm.y = curve(curve, 4, 2, 12);
        m.leftArm.z = 0;
        m.leftArm.xRot = 0;
        m.leftArm.yRot = 0;
        m.leftArm.zRot = curve(curve, -1.2654f, 0, -0.3927f);

        m.rightLeg.x = curve(curve, 1.1f, -1.9f, -8.1f);
        m.rightLeg.y = curve(curve, 14, 12, 14);
        m.rightLeg.z = curve(curve, -2, 0, 0);
        m.rightLeg.xRot = 0;
        m.rightLeg.yRot = 0;
        m.rightLeg.zRot = -0.7418f * curve;

        m.leftLeg.x = curve(curve, 8.1f, 1.9f, -1.1f);
        m.leftLeg.y = curve(curve, 14, 12, 14);
        m.leftLeg.z = curve(curve, 0, 0, -2);
        m.leftLeg.xRot = 0;
        m.leftLeg.yRot = 0;
        m.leftLeg.zRot = -0.7418f * curve;

        tuck(m, state.getTuckAnim(partialTick));
        snowplow(m, state.getPlowAnim(partialTick));
        sideBrake(m, state.getSideAnim(partialTick));
        float push = state.getPushAnim(partialTick) * Mth.sin(Mth.PI * state.getPushProgress(partialTick, CarverConfig.PUSH_COOLDOWN.get()));
        push(m, push, state.getPushSide());
        m.hat.copyFrom(m.head);
    }

    private static void snowboard(PlayerModel<?> m, SkiState state, float partialTick, float curve) {
        float tuck = state.getTuckAnim(partialTick);
        float brake = Math.max(state.getPlowAnim(partialTick), Mth.abs(state.getSideAnim(partialTick)));
        float knee = Mth.lerp(tuck, BOARD_KNEE, BOARD_TUCK_KNEE) + 0.15f * brake;
        float legY = 24 - 12 * Mth.cos(knee);
        float legZ = 12 * Mth.sin(knee);
        float pitch = BOARD_BODY_PITCH + 0.35f * curve - 0.35f * brake + 0.3f * tuck;
        float bodyY = legY - 12;
        float bodyZ = legZ - 12 * Mth.sin(pitch);
        float shoulderY = bodyY + 2 * Mth.cos(pitch);
        float shoulderZ = bodyZ + 2 * Mth.sin(pitch);
        float spread = 0.55f + 0.3f * brake - 0.25f * tuck;

        m.head.x = 0;
        m.head.y = bodyY;
        m.head.z = bodyZ;
        m.head.yRot = Mth.clamp(m.head.yRot, -Mth.HALF_PI, Mth.HALF_PI);
        m.head.zRot = 0;

        m.body.setPos(0, bodyY, bodyZ);
        m.body.setRotation(pitch, 0, 0);

        m.rightArm.setPos(-5, shoulderY, shoulderZ);
        m.rightArm.setRotation(-0.3f * pitch - 0.4f * tuck, 0, spread);
        m.leftArm.setPos(5, shoulderY, shoulderZ);
        m.leftArm.setRotation(-0.3f * pitch - 0.4f * tuck, 0, -spread);

        m.rightLeg.setPos(-BOARD_LEG_X, legY, legZ);
        m.rightLeg.setRotation(-knee, 0, 0.08f);
        m.leftLeg.setPos(BOARD_LEG_X, legY, legZ);
        m.leftLeg.setRotation(-knee, 0, -0.08f);
    }

    private static float slopeCurve(SkiState state, float partialTick) {
        float amount = CarverClientConfig.SLOPE_LEAN.get().floatValue();
        if(amount <= 0) return 0;
        Vec3 normal = state.getNormal(partialTick);
        float yaw = state.getHeading(partialTick) * Mth.DEG_TO_RAD;
        double side = -normal.x * Mth.cos(yaw) - normal.z * Mth.sin(yaw);
        float roll = (float) Math.asin(Mth.clamp(side, -1, 1));
        return -roll / (Mth.PI / 4) * amount;
    }

    private static void tuck(PlayerModel<?> m, float w) {
        if(w <= 0) return;
        position(m.head, w, 0, 6, -2);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        pose(m.body, w, 0, 6, -1, 0.75f, 0, 0);
        pose(m.rightArm, w, -5, 7.5f, -2, -1.3f, -0.35f, 0.1f);
        pose(m.leftArm, w, 5, 7.5f, -2, -1.3f, 0.35f, -0.1f);
        float legY = 24 - 12 * Mth.cos(TUCK_LEG_PITCH);
        pose(m.rightLeg, w, -2.2f, legY, 5, -TUCK_LEG_PITCH, 0, 0);
        pose(m.leftLeg, w, 2.2f, legY, 5, -TUCK_LEG_PITCH, 0, 0);
    }

    private static void snowplow(PlayerModel<?> m, float w) {
        if(w <= 0) return;
        position(m.head, w, 0, 2, -0.5f);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        pose(m.body, w, 0, 2, -0.5f, 0.35f, 0, 0);
        pose(m.rightArm, w, -5, 4, -0.5f, -0.45f, 0, 0.35f);
        pose(m.leftArm, w, 5, 4, -0.5f, -0.45f, 0, -0.35f);
        pose(m.rightLeg, w, -3.6f, 13, 1.5f, 0, -0.35f, 0.15f);
        pose(m.leftLeg, w, 3.6f, 13, 1.5f, 0, 0.35f, -0.15f);
    }

    private static void sideBrake(PlayerModel<?> m, float side) {
        float w = Mth.abs(side);
        if(w <= 0) return;
        float d = Math.signum(side);
        float twist = -0.6f * d;
        float shoulderX = 5 * Mth.cos(twist);
        float shoulderZ = 5 * Mth.sin(twist);
        position(m.head, w, 0, 3, -0.5f);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        pose(m.body, w, 0, 3, -0.5f, 0.3f, twist, 0);
        pose(m.rightArm, w, -shoulderX, 5, shoulderZ - 0.5f, -0.4f, twist, 0.5f);
        pose(m.leftArm, w, shoulderX, 5, -shoulderZ - 0.5f, -0.4f, twist, -0.5f);
        pose(m.rightLeg, w, -2.4f, 13, 1.5f, 0, 0, -0.3f * d);
        pose(m.leftLeg, w, 2.4f, 13, 1.5f, 0, 0, -0.3f * d);
    }

    private static void push(PlayerModel<?> m, float w, int side) {
        if(w <= 0) return;
        float s = side;
        ModelPart pushLeg = side > 0 ? m.rightLeg : m.leftLeg;
        ModelPart glideLeg = side > 0 ? m.leftLeg : m.rightLeg;
        float shift = 1.2f * s;
        position(m.head, w, shift, 1, -0.5f);
        m.head.zRot = Mth.lerp(w, m.head.zRot, 0);
        pose(m.body, w, shift, 1, 0, 0.25f, 0, 0.15f * s);
        pose(m.rightArm, w, -5 + shift, 3, 0, 0.6f * s, 0, 0);
        pose(m.leftArm, w, 5 + shift, 3, 0, -0.6f * s, 0, 0);
        pose(pushLeg, w, -3.5f * s, 12, 1.5f, 0, 0.4f * s, 0.3f * s);
        pose(glideLeg, w, 1.9f * s, 13, -0.5f, 0, 0, 0);
    }

    private static void position(ModelPart part, float w, float x, float y, float z) {
        part.x = Mth.lerp(w, part.x, x);
        part.y = Mth.lerp(w, part.y, y);
        part.z = Mth.lerp(w, part.z, z);
    }

    private static void pose(ModelPart part, float w, float x, float y, float z, float xRot, float yRot, float zRot) {
        position(part, w, x, y, z);
        part.xRot = Mth.lerp(w, part.xRot, xRot);
        part.yRot = Mth.lerp(w, part.yRot, yRot);
        part.zRot = Mth.lerp(w, part.zRot, zRot);
    }

    private static float curve(float x, float a, float b, float c) {
        float f = (1-Mth.cos(x*Mth.PI))/2;
        float m = x > 0 ? a : c;
        return f*(m-b) + b;
    }
}
