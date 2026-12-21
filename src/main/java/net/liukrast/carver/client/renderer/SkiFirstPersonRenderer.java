package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import net.liukrast.carver.world.item.SnowGearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderHandEvent;

public final class SkiFirstPersonRenderer {
    private static SkiModel model;
    private static SkiPatternRenderer<SkiModel> patterns;

    private SkiFirstPersonRenderer() {}

    public static boolean drawsHand(Player player, ItemStack held) {
        if(!SkiPhysics.state(player).isActive() || SkiPhysics.isSnowboarding(player)) return false;
        return held.isEmpty() || SkiAnimation.hidesHeldItems(player);
    }

    public static void onRenderHand(RenderHandEvent event) {
        var mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if(player == null) return;
        if(!drawsHand(player, event.getItemStack())) return;
        SkiState state = SkiPhysics.state(player);
        if(!(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;

        HumanoidArm side = event.getHand() == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        renderArm(renderer, player, state, side, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                event.getPartialTick(), event.getSwingProgress(), event.getEquipProgress());
        event.setCanceled(true);
    }

    private static SkiModel model() {
        if(model == null) model = new SkiModel(Minecraft.getInstance().getEntityModels().bakeLayer(SkiModel.LAYER));
        return model;
    }

    private static SkiPatternRenderer<SkiModel> patterns() {
        if(patterns == null) patterns = SkiPatternRenderer.skis(Minecraft.getInstance().getEntityModels());
        return patterns;
    }

    private static void renderArm(PlayerRenderer renderer, AbstractClientPlayer player, SkiState state, HumanoidArm side,
                                  PoseStack ps, MultiBufferSource buffer, int light,
                                  float partialTick, float swingProgress, float equipProgress) {
        boolean right = side == HumanoidArm.RIGHT;
        float s = right ? 1 : -1;

        float turn = state.getTurnAnim(partialTick);
        float tuck = state.getTuckAnim(partialTick);
        float plow = state.getPlowAnim(partialTick);
        float sideBrake = state.getSideAnim(partialTick);
        float push = state.getPushAnim(partialTick) * Mth.sin(Mth.PI * state.getPushProgress(partialTick, CarverConfig.PUSH_COOLDOWN.get()));
        float age = player.tickCount + partialTick;
        float speed = Math.min(state.getSpeed(), 1.5f);

        float x = 5.5f, y = 3.5f, z = 1f;
        float pitch = -1.45f, inward = 0.12f, outward = 0f, poleTilt = 0.45f;

        x = Mth.lerp(tuck, x, 4f);
        y = Mth.lerp(tuck, y, 4.5f);
        z = Mth.lerp(tuck, z, -1f);
        pitch = Mth.lerp(tuck, pitch, -1.5f);
        inward = Mth.lerp(tuck, inward, 0.45f);
        poleTilt = Mth.lerp(tuck, poleTilt, 1.1f);

        x = Mth.lerp(plow, x, 6.5f);
        y = Mth.lerp(plow, y, 4f);
        pitch = Mth.lerp(plow, pitch, -1.35f);
        inward = Mth.lerp(plow, inward, -0.1f);
        outward = Mth.lerp(plow, outward, 0.2f);
        poleTilt = Mth.lerp(plow, poleTilt, 0.25f);

        y += 1.5f * s * turn;
        pitch += 0.12f * s * turn;

        pitch += 0.45f * state.getPushSide() * s * push;
        poleTilt += 0.35f * push;

        pitch += 0.025f * Mth.sin(age * 0.08f + (right ? 0 : 1.3f));
        y += 0.08f * speed * Mth.sin(age * 0.6f + s);

        float swing = Mth.sin(Mth.sqrt(swingProgress) * Mth.PI);
        pitch -= 0.5f * swing;
        z -= 3f * swing;

        PlayerModel<AbstractClientPlayer> pm = renderer.getModel();
        ModelPart arm = right ? pm.rightArm : pm.leftArm;
        ModelPart sleeve = right ? pm.rightSleeve : pm.leftSleeve;
        PartPose armPose = arm.storePose();
        PartPose sleevePose = sleeve.storePose();
        boolean armVisible = arm.visible;
        boolean sleeveVisible = sleeve.visible;

        ps.pushPose();
        ps.mulPose(Axis.ZP.rotationDegrees(-6f * turn));
        ps.mulPose(Axis.YP.rotationDegrees(-12f * sideBrake));
        ps.translate(0, -0.6f * equipProgress, 0);
        float scale = CarverClientConfig.ARM_SCALE.get().floatValue();
        ps.translate(0, 0, -CarverClientConfig.ARM_DISTANCE.get().floatValue());
        ps.scale(scale, scale, scale);
        ps.mulPose(Axis.ZP.rotation(Mth.PI));

        arm.setPos(-s * x, y, z);
        arm.setRotation(pitch, -s * inward, s * outward);
        arm.visible = true;
        sleeve.copyFrom(arm);
        sleeve.visible = player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);

        ResourceLocation skin = player.getSkin().texture();
        arm.render(ps, buffer.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        sleeve.render(ps, buffer.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);

        SkiModel skiModel = model();
        arm.translateAndRotate(ps);
        skiModel.renderPoleInHand(ps, buffer.getBuffer(skiModel.renderType(SkiModel.TEXTURE)), light, right, poleTilt);
        ItemStack skis = player.getItemBySlot(EquipmentSlot.FEET);
        if(SnowGearItem.isDecorated(skis)) {
            final float tilt = poleTilt;
            patterns().render(skis, buffer, (patternModel, vc, color) -> patternModel.renderPoleInHand(ps, vc, light, right, tilt, color));
        }
        ps.popPose();

        arm.loadPose(armPose);
        sleeve.loadPose(sleevePose);
        arm.visible = armVisible;
        sleeve.visible = sleeveVisible;
    }
}
