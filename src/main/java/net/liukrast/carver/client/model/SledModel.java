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
import net.minecraft.util.Mth;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SledModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("sled"), "main");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/sled.png");

    private static final float LENGTH = 29;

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
                        .texOffs(0, 0).addBox(-6, -29, -5, 12, 22, 2)
                        .texOffs(38, 0).mirror().addBox(2, -29, -1, 4, 29, 2).mirror(false)
                        .texOffs(38, 0).addBox(-6, -29, -1, 4, 29, 2)
                        .texOffs(52, 0).addBox(-6, -3, -3, 4, 3, 2)
                        .texOffs(52, 0).mirror().addBox(2, -3, -3, 4, 3, 2).mirror(false)
                        .texOffs(50, 5).addBox(2, -6, -6, 4, 6, 3)
                        .texOffs(50, 5).mirror().addBox(-6, -6, -6, 4, 6, 3).mirror(false)
                        .texOffs(31, 0).addBox(-5, -10, -3, 2, 2, 2)
                        .texOffs(31, 0).addBox(3, -10, -3, 2, 2, 2)
                        .texOffs(31, 0).addBox(-5, -28, -3, 2, 2, 2)
                        .texOffs(31, 0).addBox(3, -28, -3, 2, 2, 2),
                PartPose.offsetAndRotation(0, -1, -LENGTH / 2, -Mth.HALF_PI, 0, 0)
        );
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        sled.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
