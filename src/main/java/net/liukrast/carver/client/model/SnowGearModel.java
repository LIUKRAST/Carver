package net.liukrast.carver.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface SnowGearModel {
    void poseRider(PlayerModel<?> rider, SkiState state, float partialTick, float curve);

    void poseFlying(PlayerModel<?> rider);

    void renderCarried(PlayerModel<?> rider, HumanoidArm side, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight);

    void renderOnRider(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float partialTick);

    float carriedTilt();

    void renderOnFeet(PlayerModel<?> rider, Player player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight);

    void renderStanding(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay);

    static void position(ModelPart part, float w, float x, float y, float z) {
        part.x = Mth.lerp(w, part.x, x);
        part.y = Mth.lerp(w, part.y, y);
        part.z = Mth.lerp(w, part.z, z);
    }

    static void aim(ModelPart arm, float w, float x, float y, float z) {
        float dx = x - arm.x, dy = y - arm.y, dz = z - arm.z;
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if(w <= 0 || len < 1e-4f) return;
        arm.xRot = Mth.lerp(w, arm.xRot, (float) Math.asin(Mth.clamp(dz / len, -1, 1)));
        arm.yRot = Mth.lerp(w, arm.yRot, 0);
        arm.zRot = Mth.lerp(w, arm.zRot, (float) Mth.atan2(-dx, dy));
    }

    static void pose(ModelPart part, float w, float x, float y, float z, float xRot, float yRot, float zRot) {
        position(part, w, x, y, z);
        part.xRot = Mth.lerp(w, part.xRot, xRot);
        part.yRot = Mth.lerp(w, part.yRot, yRot);
        part.zRot = Mth.lerp(w, part.zRot, zRot);
    }
}
