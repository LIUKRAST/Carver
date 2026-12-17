package net.liukrast.carver.network.protocol;

import io.netty.buffer.ByteBuf;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ServerboundSkiStatePacket(float heading, float turn, int flags) implements CustomPacketPayload {
    public static final Type<ServerboundSkiStatePacket> TYPE = new Type<>(CarverConstants.id("ski_state_serverbound"));
    public static final StreamCodec<ByteBuf, ServerboundSkiStatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, ServerboundSkiStatePacket::heading,
            ByteBufCodecs.FLOAT, ServerboundSkiStatePacket::turn,
            ByteBufCodecs.VAR_INT, ServerboundSkiStatePacket::flags,
            ServerboundSkiStatePacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerboundSkiStatePacket packet, IPayloadContext context) {
        if(!Float.isFinite(packet.heading) || !Float.isFinite(packet.turn)) return;
        var player = context.player();
        float heading = Mth.wrapDegrees(packet.heading);
        float turn = Mth.clamp(packet.turn, -1, 1);
        SkiPhysics.state(player).applyRemote(heading, turn, packet.flags);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ClientboundSkiStatePacket(player.getId(), heading, turn, packet.flags));
    }
}
