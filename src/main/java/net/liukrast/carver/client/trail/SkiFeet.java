package net.liukrast.carver.client.trail;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.client.model.SnowboardModel;
import net.liukrast.carver.client.renderer.SkiBodyTransform;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public final class SkiFeet {
    private static final float SKI_CENTER_Y = -0.5f / 16f;
    private static final float SKI_CENTER_Z = -14f / 16f;

    @Nullable
    private static PlayerModel<Player> model;

    private SkiFeet() {}

    public static Vec3[] positions(Player player) {
        PlayerModel<Player> m = model();
        SkiState state = SkiPhysics.state(player);
        SkiAnimation.setupAnim(m, player, 0, 0, player.tickCount + 1, 0, 0);

        PoseStack ps = new PoseStack();
        SkiBodyTransform.apply(ps, state, 1);
        SkiBodyTransform.applyModel(ps, player, SkiPhysics.bodyRot(player, state.getHeading()));

        if(SkiPhysics.isSnowboarding(player)) {
            SnowboardModel.applyBoard(ps, m);
            Vector3f c = ps.last().pose().transformPosition(0, 0, 0, new Vector3f());
            Vec3 center = new Vec3(player.getX() + c.x, player.getY() + c.y, player.getZ() + c.z);
            return new Vec3[]{center, center};
        }

        ModelPart[] legs = {m.rightLeg, m.leftLeg};
        Vec3[] feet = new Vec3[legs.length];
        for(int i = 0; i < legs.length; i++) {
            ps.pushPose();
            SkiBodyTransform.applySki(ps, legs[i], true);
            Vector3f p = ps.last().pose().transformPosition(0, SKI_CENTER_Y, SKI_CENTER_Z, new Vector3f());
            ps.popPose();
            feet[i] = new Vec3(player.getX() + p.x, player.getY() + p.y, player.getZ() + p.z);
        }
        return feet;
    }

    private static PlayerModel<Player> model() {
        if(model == null) model = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        return model;
    }
}
