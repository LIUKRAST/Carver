package net.liukrast.carver.network.protocol;

import io.netty.buffer.ByteBuf;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ServerboundSkiCrashPacket(float impact) implements CustomPacketPayload {
    public static final Type<ServerboundSkiCrashPacket> TYPE = new Type<>(CarverConstants.id("ski_crash"));
    public static final StreamCodec<ByteBuf, ServerboundSkiCrashPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, ServerboundSkiCrashPacket::impact,
            ServerboundSkiCrashPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerboundSkiCrashPacket packet, IPayloadContext context) {
        if(context.player() instanceof ServerPlayer player) SkiPhysics.handleCrash(player, packet.impact);
    }
}
