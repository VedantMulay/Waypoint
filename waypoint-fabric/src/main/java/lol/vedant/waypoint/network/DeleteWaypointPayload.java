package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record DeleteWaypointPayload(String id, boolean global) implements CustomPacketPayload {

    public static final Type<DeleteWaypointPayload> TYPE = new Type<>(Waypoint.id("delete_waypoint"));

    public static final StreamCodec<ByteBuf, DeleteWaypointPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public DeleteWaypointPayload decode(ByteBuf buf) {
            return new DeleteWaypointPayload(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.BOOL.decode(buf));
        }

        @Override
        public void encode(ByteBuf buf, DeleteWaypointPayload payload) {
            ByteBufCodecs.STRING_UTF8.encode(buf, payload.id());
            ByteBufCodecs.BOOL.encode(buf, payload.global());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
