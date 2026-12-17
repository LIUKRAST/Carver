package net.liukrast.carver.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.liukrast.carver.CarverConstants;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SledModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("sled"), "main");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/sled.png");

    private final ModelPart sled;

    public SledModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.sled = root.getChild("sled");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "sled",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6, -1, -11, 1, 1, 22)
                        .texOffs(0, 0).addBox(5, -1, -11, 1, 1, 22)
                        .texOffs(0, 24).addBox(-6, -4, -10, 12, 2, 20)
                        .texOffs(0, 48).addBox(-6, -6, -11, 12, 2, 1),
                PartPose.ZERO
        );
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        sled.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
