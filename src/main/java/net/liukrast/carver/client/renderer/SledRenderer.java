package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.carver.client.model.SledModel;
import net.liukrast.carver.world.entity.SledEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SledRenderer extends EntityRenderer<SledEntity> {
    private final SledModel model;

    public SledRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SledModel(context.bakeLayer(SledModel.LAYER));
        this.shadowRadius = 0.5f;
    }

    @Override
    public void render(SledEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0, entity.getRenderLift(partialTick), 0);
        var up = new Vector3f(0, 1, 0);
        poseStack.mulPose(new Quaternionf().rotationTo(up, entity.getNormal(partialTick).toVector3f()));
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - entityYaw));
        float hurt = entity.getHurtTime() - partialTick;
        float damage = Math.max(0, entity.getDamage() - partialTick);
        if(hurt > 0) poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10f * entity.getHurtDir()));
        poseStack.scale(-1, -1, 1);
        model.renderToBuffer(poseStack, buffer.getBuffer(model.renderType(getTextureLocation(entity))), packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SledEntity entity) {
        return GearTextures.wood(entity.getItem());
    }
}
