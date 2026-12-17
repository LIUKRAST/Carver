package net.liukrast.carver.registry;

import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.network.protocol.ClientboundSkiStatePacket;
import net.liukrast.carver.network.protocol.ServerboundSkiBailPacket;
import net.liukrast.carver.network.protocol.ServerboundSkiCrashPacket;
import net.liukrast.carver.network.protocol.ServerboundSkiStatePacket;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class CarverPackets {
    private CarverPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registry = event.registrar(CarverConstants.MOD_ID).versioned(CarverConstants.PROTOCOL_VERSION);
        registry.playToServer(ServerboundSkiStatePacket.TYPE, ServerboundSkiStatePacket.STREAM_CODEC, ServerboundSkiStatePacket::handle);
        registry.playToServer(ServerboundSkiCrashPacket.TYPE, ServerboundSkiCrashPacket.STREAM_CODEC, ServerboundSkiCrashPacket::handle);
        registry.playToServer(ServerboundSkiBailPacket.TYPE, ServerboundSkiBailPacket.STREAM_CODEC, ServerboundSkiBailPacket::handle);
        registry.playToClient(ClientboundSkiStatePacket.TYPE, ClientboundSkiStatePacket.STREAM_CODEC, ClientboundSkiStatePacket::handle);
    }
}
