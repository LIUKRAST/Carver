package net.liukrast.carver.network.protocol;

import io.netty.buffer.ByteBuf;
import net.liukrast.carver.CarverConstants;
import net.liukrast.carver.physics.SkiPhysics;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ServerboundSkiBailPacket() implements CustomPacketPayload {
    public static final ServerboundSkiBailPacket INSTANCE = new ServerboundSkiBailPacket();
    public static final Type<ServerboundSkiBailPacket> TYPE = new Type<>(CarverConstants.id("ski_bail"));
    public static final StreamCodec<ByteBuf, ServerboundSkiBailPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerboundSkiBailPacket packet, IPayloadContext context) {
        SkiPhysics.handleBail(context.player());
    }
}
