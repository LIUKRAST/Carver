package net.liukrast.carver;

import net.liukrast.carver.physics.SkiPhysics;
import net.liukrast.carver.registry.CarverAttachmentTypes;
import net.liukrast.carver.registry.CarverBlockEntityTypes;
import net.liukrast.carver.registry.CarverBlocks;
import net.liukrast.carver.registry.CarverCreativeModeTabs;
import net.liukrast.carver.registry.CarverEntityTypes;
import net.liukrast.carver.registry.CarverItems;
import net.liukrast.carver.registry.CarverPackets;
import net.liukrast.carver.registry.CarverRecipeSerializers;
import net.liukrast.carver.registry.CarverSounds;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(CarverConstants.MOD_ID)
public class Carver {

    public Carver(IEventBus bus, ModContainer container) {
        CarverBlocks.init(bus);
        CarverBlockEntityTypes.init(bus);
        CarverItems.init(bus);
        CarverEntityTypes.init(bus);
        CarverCreativeModeTabs.init(bus);
        CarverAttachmentTypes.init(bus);
        CarverRecipeSerializers.init(bus);
        CarverSounds.init(bus);
        container.registerConfig(ModConfig.Type.SERVER, CarverConfig.SPEC);
        bus.register(this);

        NeoForge.EVENT_BUS.addListener(this::playerTick);
        NeoForge.EVENT_BUS.addListener(this::livingJump);
        NeoForge.EVENT_BUS.addListener(this::livingFall);
        NeoForge.EVENT_BUS.addListener(this::startTracking);
    }

    @SubscribeEvent
    public void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        CarverPackets.register(event);
    }

    public void playerTick(PlayerTickEvent.Post event) {
        SkiPhysics.tick(event.getEntity());
    }

    public void livingJump(LivingEvent.LivingJumpEvent event) {
        if(event.getEntity() instanceof Player player) SkiPhysics.onJump(player);
    }

    public void livingFall(LivingFallEvent event) {
        if(event.getEntity() instanceof Player player) event.setDistance(SkiPhysics.fallDistance(player, event.getDistance()));
    }

    public void startTracking(PlayerEvent.StartTracking event) {
        if(event.getEntity() instanceof ServerPlayer tracker && event.getTarget() instanceof Player target) SkiPhysics.startTracking(tracker, target);
    }
}
