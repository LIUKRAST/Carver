package net.liukrast.carver;

import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.client.renderer.SkiFirstPersonRenderer;
import net.liukrast.carver.client.sound.SkiSoundManager;
import net.liukrast.carver.client.trail.SkiTrails;
import net.liukrast.carver.client.renderer.SkiItemRenderer;
import net.liukrast.carver.registry.CarverItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.liukrast.carver.client.renderer.SkiLayer;
import net.liukrast.carver.client.renderer.SkiPatternRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.Deque;

@Mod(value = CarverConstants.MOD_ID, dist = Dist.CLIENT)
public class CarverClient {
    private final Deque<Boolean> transformedPlayers = new ArrayDeque<>();

    public CarverClient(IEventBus bus, ModContainer container) {
        bus.register(this);
        container.registerConfig(ModConfig.Type.CLIENT, CarverClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        NeoForge.EVENT_BUS.addListener(this::movementInputUpdate);
        NeoForge.EVENT_BUS.addListener(SkiFirstPersonRenderer::onRenderHand);
        NeoForge.EVENT_BUS.addListener(SkiSoundManager::tick);
        NeoForge.EVENT_BUS.addListener(SkiTrails::tick);
        NeoForge.EVENT_BUS.addListener(SkiTrails::render);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderPlayerEvent.Pre.class, this::renderPlayer);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderPlayerEvent.Post.class, this::renderPlayer);
    }

    @SubscribeEvent
    public void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SkiModel.LAYER, SkiModel::createBodyLayer);
        event.registerLayerDefinition(SkiModel.PATTERN_LAYER, SkiModel::createPatternLayer);
    }

    @SubscribeEvent
    public void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> SkiPatternRenderer.clearCache());
        event.registerReloadListener(itemRenderer());
    }

    @SubscribeEvent
    public void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return itemRenderer();
            }
        }, CarverItems.SKIS.get());
    }

    private SkiItemRenderer itemRenderer;

    private SkiItemRenderer itemRenderer() {
        if(itemRenderer == null) itemRenderer = new SkiItemRenderer();
        return itemRenderer;
    }

    @SubscribeEvent
    public void addLayers(EntityRenderersEvent.AddLayers event) {
        for(var skin : event.getSkins()) {
            if(event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new SkiLayer(renderer, event.getEntityModels()));
        }
    }

    public void movementInputUpdate(MovementInputUpdateEvent event) {
        var state = SkiPhysics.state(event.getEntity());
        if(!state.isActive()) return;
        var input = event.getInput();
        state.setInput(input.up, input.down, input.left, input.right, input.shiftKeyDown);
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
    }

    public void renderPlayer(RenderPlayerEvent.Pre event) {
        var state = SkiPhysics.state(event.getEntity());
        boolean active = state.isActive();
        transformedPlayers.push(active);
        if(!active) return;

        float partialTick = event.getPartialTick();
        var poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(0, state.getVisualOffset(partialTick) + state.getRenderLift(partialTick), 0);

        var up = new Vector3f(0, 1, 0);
        var normal = state.getNormal(partialTick).toVector3f();
        var tilt = up.lerp(normal, CarverClientConfig.SLOPE_ALIGNMENT.get().floatValue(), new Vector3f()).normalize();
        poseStack.mulPose(new Quaternionf().rotationTo(up, tilt));

        float maxLean = CarverClientConfig.MAX_LEAN_ANGLE.get().floatValue();
        float lean = Mth.clamp(state.getLean(partialTick) * CarverClientConfig.LEAN_MULTIPLIER.get().floatValue(), -maxLean, maxLean);
        float yaw = state.getHeading(partialTick) * Mth.DEG_TO_RAD;
        poseStack.mulPose(new Quaternionf().rotationAxis(lean * Mth.DEG_TO_RAD, -Mth.sin(yaw), 0, Mth.cos(yaw)));
    }

    public void renderPlayer(RenderPlayerEvent.Post event) {
        if(!transformedPlayers.isEmpty() && transformedPlayers.pop()) event.getPoseStack().popPose();
    }
}
