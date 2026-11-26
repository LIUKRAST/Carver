package net.liukrast.carver.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.liukrast.carver.CarverConstants;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SkiModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("ski"), "main");
    public static final ModelLayerLocation PATTERN_LAYER = new ModelLayerLocation(CarverConstants.id("ski"), "pattern");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/ski.png");

    private final ModelPart ski;
    private final ModelPart pole;

    public SkiModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.ski = root.getChild("ski");
        this.pole = root.getChild("pole");
    }

    public static final int PATTERN_TEXTURE_WIDTH = 32;
    public static final int PATTERN_TEXTURE_HEIGHT = 32;

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(createMesh(), 32, 32);
    }

    public static LayerDefinition createPatternLayer() {
        return LayerDefinition.create(createMesh(), PATTERN_TEXTURE_WIDTH, PATTERN_TEXTURE_HEIGHT);
    }

    private static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "ski",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2, -28, -1, 4, 28, 1)
                        .texOffs(19, 0).addBox(-1, -15, -2, 2, 6, 1)
                        .texOffs(0, 30).addBox(-2, -28, -2, 4, 1, 1),
                PartPose.offsetAndRotation(0, 0, 0, -Mth.HALF_PI, Mth.PI, 0)
        );

        root.addOrReplaceChild(
                "pole",
                CubeListBuilder.create()
                        .texOffs(10, 0).addBox(0, -22, -1, 1, 22, 1)
                        .texOffs(14, 0).addBox(0, -22, -1, 1, 22, 1, new CubeDeformation(0.2f))
                        .texOffs(5, 27).addBox(-2, -1, -3, 5, 0, 5),
                PartPose.offsetAndRotation(0, 0, 15, Mth.HALF_PI, 0, 0)
        );

        return mesh;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        ski.render(poseStack, buffer, packedLight, packedOverlay, color);
        pole.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderSkiOnly(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        ski.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderPoleOnly(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        pole.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public void renderPoleInHand(PoseStack poseStack, VertexConsumer buffer, int packedLight, boolean rightArm, float tilt) {
        renderPoleInHand(poseStack, buffer, packedLight, rightArm, tilt, -1);
    }

    public void renderPoleInHand(PoseStack poseStack, VertexConsumer buffer, int packedLight, boolean rightArm, float tilt, int color) {
        poseStack.pushPose();
        poseStack.translate(0, 8/16f, 0);
        if(tilt != 0) poseStack.mulPose(Axis.XP.rotation(tilt));
        poseStack.translate(rightArm ? 0.001f : -1.001f/16f, 0, 3/16f);
        pole.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, color);
        poseStack.popPose();
    }
}
