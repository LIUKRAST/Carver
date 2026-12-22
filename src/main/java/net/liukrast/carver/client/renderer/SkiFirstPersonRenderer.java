package net.liukrast.carver.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.liukrast.carver.CarverClientConfig;
import net.liukrast.carver.CarverConfig;
import net.liukrast.carver.client.model.SkiAnimation;
import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.client.model.SnowGearModel;
import net.liukrast.carver.client.model.SnowGearModels;
import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.physics.SkiState;
import net.liukrast.carver.world.item.SnowGearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SkiFirstPersonRenderer {
    private static final float HAND_Y = 10;

    private static PlayerModel<Player> rider;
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

    private static void shrinkTowardsHand(ModelPart arm, float side, float size) {
        float length = Mth.sqrt(size);
        Vector3f hand = new Vector3f(-side, HAND_Y, 0);
        Vector3f offset = new Vector3f(hand).sub(hand.x * size, hand.y * length, hand.z * size);
        new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot).transform(offset);
        arm.setPos(arm.x + offset.x, arm.y + offset.y, arm.z + offset.z);
        arm.xScale = arm.zScale = size;
        arm.yScale = length;
    }

    public static boolean hidesInHand(ItemDisplayContext context) {
        Player player = Minecraft.getInstance().player;
        return context.firstPerson() && player != null && CarverClientConfig.carriesOnShoulder() && SkiAnimation.carryArm(player) != null;
    }

    public static void renderCarriedGear(RenderLevelStageEvent event) {
        if(event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || !CarverClientConfig.carriesOnShoulder()) return;
        var mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if(player == null || mc.options.hideGui || player.isSleeping() || event.getCamera().isDetached() || event.getCamera().getEntity() != player) return;
        HumanoidArm side = SkiAnimation.carryArm(player);
        if(side == null) return;
        ItemStack carried = side == player.getMainArm() ? player.getMainHandItem() : player.getOffhandItem();
        SnowGearModel gear = SnowGearModels.get(carried);
        if(gear == null) return;

        PlayerModel<Player> rider = rider();
        SkiAnimation.resetPose(rider);
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        SkiBodyTransform.applyModelAtEyes(ps, event.getCamera().getYRot(), gear.carriedTilt() + CarverClientConfig.CARRIED_GEAR_TILT.get().floatValue());
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        gear.renderCarried(rider, side, carried, ps, mc.renderBuffers().bufferSource(), mc.getEntityRenderDispatcher().getPackedLightCoords(player, partialTick));
        ps.popPose();
    }

    private static PlayerModel<Player> rider() {
        if(rider == null) rider = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        return rider;
    }

    public static void renderWornGear(RenderLevelStageEvent event) {
        if(event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || !CarverClientConfig.SHOW_WORN_GEAR.get()) return;
        var mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if(player == null || event.getCamera().isDetached() || event.getCamera().getEntity() != player) return;
        SkiState state = SkiPhysics.state(player);
        ItemStack worn = player.getItemBySlot(EquipmentSlot.FEET);
        SnowGearModel gear = SnowGearModels.get(worn);
        if(gear == null || !state.isActive()) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        PlayerModel<Player> rider = rider();
        SkiAnimation.setupAnim(rider, player, 0, 0, player.tickCount + partialTick, 0, 0);

        Vec3 offset = player.getPosition(partialTick).subtract(event.getCamera().getPosition());
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(offset.x, offset.y, offset.z);
        SkiBodyTransform.apply(ps, state, partialTick);
        SkiBodyTransform.applyModel(ps, player, SkiPhysics.bodyRot(player, state.getHeading(partialTick)));
        var buffer = mc.renderBuffers().bufferSource();
        gear.renderOnFeet(rider, player, worn, ps, buffer, mc.getEntityRenderDispatcher().getPackedLightCoords(player, partialTick));
        ps.popPose();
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
        ps.translate(0, 0, -CarverClientConfig.ARM_DISTANCE.get().floatValue());
        ps.mulPose(Axis.ZP.rotation(Mth.PI));

        arm.setPos(-s * x, y, z);
        arm.setRotation(pitch, -s * inward, s * outward);
        arm.visible = true;
        shrinkTowardsHand(arm, s, CarverClientConfig.ARM_SIZE.get().floatValue());
        sleeve.copyFrom(arm);
        sleeve.visible = player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE);

        ResourceLocation skin = player.getSkin().texture();
        arm.render(ps, buffer.getBuffer(RenderType.entitySolid(skin)), light, OverlayTexture.NO_OVERLAY);
        sleeve.render(ps, buffer.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);

        SkiModel skiModel = model();
        ps.pushPose();
        arm.translateAndRotate(ps);
        ps.scale(1, arm.xScale / arm.yScale, 1);
        ps.translate(0, HAND_Y / 16f * (arm.yScale / arm.xScale - 1), 0);
        ItemStack skis = player.getItemBySlot(EquipmentSlot.FEET);
        var poleBuffer = ItemRenderer.getFoilBufferDirect(buffer, skiModel.renderType(SkiModel.TEXTURE), false, skis.hasFoil());
        skiModel.renderPoleInHand(ps, poleBuffer, light, right, poleTilt);
        if(SnowGearItem.isDecorated(skis)) {
            final float tilt = poleTilt;
            patterns().render(skis, buffer, (patternModel, vc, color) -> patternModel.renderPoleInHand(ps, vc, light, right, tilt, color));
        }
        ps.popPose();
        ps.popPose();

        arm.loadPose(armPose);
        sleeve.loadPose(sleevePose);
        arm.visible = armVisible;
        sleeve.visible = sleeveVisible;
    }
}
