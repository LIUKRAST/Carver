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
public class SnowboardModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(CarverConstants.id("snowboard"), "main");
    public static final ResourceLocation TEXTURE = CarverConstants.id("textures/entity/snowboard.png");

    private final ModelPart board;

    public SnowboardModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.board = root.getChild("board");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(
                "board",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-12, 0, -4.5f, 24, 1, 9)
                        .texOffs(0, 10).addBox(12, -1, -4.5f, 2, 1, 9)
                        .texOffs(0, 20).addBox(-14, -1, -4.5f, 2, 1, 9)
                        .texOffs(24, 10).addBox(-6.5f, -2, -3, 3, 2, 6)
                        .texOffs(24, 20).addBox(3.5f, -2, -3, 3, 2, 6),
                PartPose.ZERO
        );
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        board.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
