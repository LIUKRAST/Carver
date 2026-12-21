package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.client.model.SnowGearModel;
import net.liukrast.carver.client.model.SnowGearModels;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class SkiLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public SkiLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        PlayerModel<AbstractClientPlayer> pm = getParentModel();

        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        SnowGearModel gear = SnowGearModels.get(feet);
        if(gear != null) gear.renderOnRider(pm, player, feet, poseStack, buffer, packedLight, partialTick);

        HumanoidArm carryArm = SkiAnimation.carryArm(player);
        if(carryArm == null) return;
        ItemStack carried = carryArm == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem();
        SnowGearModel carriedGear = SnowGearModels.get(carried);
        if(carriedGear != null) carriedGear.renderCarried(pm, carryArm, carried, poseStack, buffer, packedLight);
    }
}
