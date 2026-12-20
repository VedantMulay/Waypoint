package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BrowseWaypointsPayload(boolean global) implements CustomPacketPayload {

    public static final Type<BrowseWaypointsPayload> TYPE = new Type<>(Waypoint.id("browse_waypoints"));

    public static final StreamCodec<ByteBuf, BrowseWaypointsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, BrowseWaypointsPayload::global,
            BrowseWaypointsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
