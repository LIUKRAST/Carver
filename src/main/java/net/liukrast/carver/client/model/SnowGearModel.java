package net.liukrast.carver.client.model;

import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public interface SnowGearModel {
    void poseRider(PlayerModel<?> rider, SkiState state, float partialTick, float curve);

    static void position(ModelPart part, float w, float x, float y, float z) {
        part.x = Mth.lerp(w, part.x, x);
        part.y = Mth.lerp(w, part.y, y);
        part.z = Mth.lerp(w, part.z, z);
    }

    static void pose(ModelPart part, float w, float x, float y, float z, float xRot, float yRot, float zRot) {
        position(part, w, x, y, z);
        part.xRot = Mth.lerp(w, part.xRot, xRot);
        part.yRot = Mth.lerp(w, part.yRot, yRot);
        part.zRot = Mth.lerp(w, part.zRot, zRot);
    }
}
