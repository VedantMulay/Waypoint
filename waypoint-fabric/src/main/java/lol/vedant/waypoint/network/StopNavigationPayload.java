package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record StopNavigationPayload() implements CustomPacketPayload {

    public static final Type<StopNavigationPayload> TYPE = new Type<>(Waypoint.id("stop_navigation"));

    public static final StreamCodec<ByteBuf, StopNavigationPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public StopNavigationPayload decode(ByteBuf buf) {
            return new StopNavigationPayload();
        }

        @Override
        public void encode(ByteBuf buf, StopNavigationPayload payload) {
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
