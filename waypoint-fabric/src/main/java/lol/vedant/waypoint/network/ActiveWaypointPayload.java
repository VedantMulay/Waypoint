package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent to the client when navigation starts. An empty name means navigation stopped.
 */
public record ActiveWaypointPayload(String name, String dimension, int x, int y, int z) implements CustomPacketPayload {

    public static final Type<ActiveWaypointPayload> TYPE = new Type<>(Waypoint.id("active_waypoint"));

    public static final ActiveWaypointPayload EMPTY = new ActiveWaypointPayload("", "", 0, 0, 0);

    public static final StreamCodec<ByteBuf, ActiveWaypointPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ActiveWaypointPayload::name,
            ByteBufCodecs.STRING_UTF8, ActiveWaypointPayload::dimension,
            ByteBufCodecs.VAR_INT, ActiveWaypointPayload::x,
            ByteBufCodecs.VAR_INT, ActiveWaypointPayload::y,
            ByteBufCodecs.VAR_INT, ActiveWaypointPayload::z,
            ActiveWaypointPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
