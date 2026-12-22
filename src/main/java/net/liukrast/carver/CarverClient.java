package net.liukrast.carver;

import net.liukrast.carver.client.model.SkiModel;
import net.liukrast.carver.client.model.SledModel;
import net.liukrast.carver.client.model.SnowGearModels;
import net.liukrast.carver.client.model.SnowboardModel;
import net.liukrast.carver.client.renderer.ModelItemRenderer;
import net.liukrast.carver.client.renderer.SledRenderer;
import net.liukrast.carver.client.renderer.StandRenderer;
import net.liukrast.carver.registry.CarverBlockEntityTypes;
import net.liukrast.carver.registry.CarverEntityTypes;
import net.liukrast.carver.client.renderer.SkiFirstPersonRenderer;
import net.liukrast.carver.client.sound.SkiSoundManager;
import net.liukrast.carver.client.trail.SkiTrails;
import net.liukrast.carver.client.renderer.SkiItemRenderer;
import net.liukrast.carver.world.item.SkisItem;
import net.liukrast.carver.world.item.SledItem;
import net.liukrast.carver.world.item.SnowboardItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.liukrast.carver.client.renderer.SkiBodyTransform;
import net.liukrast.carver.client.renderer.SkiLayer;
import net.liukrast.carver.client.renderer.GearTextures;
import net.liukrast.carver.client.renderer.SnowboardItemRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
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

import java.util.ArrayDeque;
import java.util.Deque;

@Mod(value = CarverConstants.MOD_ID, dist = Dist.CLIENT)
public class CarverClient {
    private final Deque<Boolean> transformedPlayers = new ArrayDeque<>();

    public CarverClient(IEventBus bus, ModContainer container) {
        bus.register(this);
        container.registerConfig(ModConfig.Type.CLIENT, CarverClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        SnowGearModels.register(SkisItem.class, models -> new SkiModel(models.bakeLayer(SkiModel.LAYER)));
        SnowGearModels.register(SnowboardItem.class, models -> new SnowboardModel(models.bakeLayer(SnowboardModel.LAYER)));

        NeoForge.EVENT_BUS.addListener(this::movementInputUpdate);
        NeoForge.EVENT_BUS.addListener(SkiFirstPersonRenderer::onRenderHand);
        NeoForge.EVENT_BUS.addListener(SkiFirstPersonRenderer::renderWornGear);
        NeoForge.EVENT_BUS.addListener(SkiFirstPersonRenderer::renderCarriedGear);
        NeoForge.EVENT_BUS.addListener(SkiSoundManager::tick);
        NeoForge.EVENT_BUS.addListener(SkiTrails::tick);
        NeoForge.EVENT_BUS.addListener(SkiTrails::render);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderPlayerEvent.Pre.class, this::renderPlayer);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, RenderPlayerEvent.Post.class, this::renderPlayer);
    }

    @SubscribeEvent
    public void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SkiModel.LAYER, SkiModel::createBodyLayer);
        event.registerLayerDefinition(SnowboardModel.LAYER, SnowboardModel::createBodyLayer);
        event.registerLayerDefinition(SledModel.LAYER, SledModel::createBodyLayer);
    }

    @SubscribeEvent
    public void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CarverEntityTypes.SLED.get(), SledRenderer::new);
        event.registerBlockEntityRenderer(CarverBlockEntityTypes.STAND.get(), StandRenderer::new);
    }

    @SubscribeEvent
    public void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> {
            GearTextures.clear();
            SnowGearModels.clear();
        });
        event.registerReloadListener(itemRenderer());
        event.registerReloadListener(snowboardRenderer());
        event.registerReloadListener(sledRenderer());
    }

    @SubscribeEvent
    public void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return itemRenderer();
            }
        }, items(SkisItem.class));
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return snowboardRenderer();
            }
        }, items(SnowboardItem.class));
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return sledRenderer();
            }
        }, items(SledItem.class));
    }

    private static Item[] items(Class<? extends Item> type) {
        return BuiltInRegistries.ITEM.stream().filter(type::isInstance).toArray(Item[]::new);
    }

    private SnowboardItemRenderer snowboardRenderer;
    private ModelItemRenderer sledRenderer;

    private SnowboardItemRenderer snowboardRenderer() {
        if(snowboardRenderer == null) snowboardRenderer = new SnowboardItemRenderer();
        return snowboardRenderer;
    }

    private ModelItemRenderer sledRenderer() {
        if(sledRenderer == null) sledRenderer = new ModelItemRenderer(SledModel.LAYER, SledModel::new, 0.75f);
        return sledRenderer;
    }

    private SkiItemRenderer itemRenderer;

    private SkiItemRenderer itemRenderer() {
        if(itemRenderer == null) itemRenderer = new SkiItemRenderer();
        return itemRenderer;
    }

    @SubscribeEvent
    public void addLayers(EntityRenderersEvent.AddLayers event) {
        for(var skin : event.getSkins()) {
            if(event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new SkiLayer(renderer));
        }
    }

    public void movementInputUpdate(MovementInputUpdateEvent event) {
        var state = SkiPhysics.state(event.getEntity());
        if(!state.isActive()) return;
        var input = event.getInput();
        state.setInput(input.up, input.down, input.left, input.right, input.shiftKeyDown, input.jumping);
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
        SkiBodyTransform.apply(poseStack, state, partialTick);
    }

    public void renderPlayer(RenderPlayerEvent.Post event) {
        if(!transformedPlayers.isEmpty() && transformedPlayers.pop()) event.getPoseStack().popPose();
    }
}
