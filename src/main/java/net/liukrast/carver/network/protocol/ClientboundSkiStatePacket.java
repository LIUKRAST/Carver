package net.liukrast.carver.network.protocol;

import io.netty.buffer.ByteBuf;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ClientboundSkiStatePacket(int entityId, float heading, float turn, int flags) implements CustomPacketPayload {
    public static final Type<ClientboundSkiStatePacket> TYPE = new Type<>(CarverConstants.id("ski_state_clientbound"));
    public static final StreamCodec<ByteBuf, ClientboundSkiStatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClientboundSkiStatePacket::entityId,
            ByteBufCodecs.FLOAT, ClientboundSkiStatePacket::heading,
            ByteBufCodecs.FLOAT, ClientboundSkiStatePacket::turn,
            ByteBufCodecs.VAR_INT, ClientboundSkiStatePacket::flags,
            ClientboundSkiStatePacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientboundSkiStatePacket packet, IPayloadContext context) {
        if(!(context.player().level().getEntity(packet.entityId) instanceof Player player) || player.isLocalPlayer()) return;
        SkiPhysics.state(player).applyRemote(packet.heading, packet.turn, packet.flags);
    }
}
