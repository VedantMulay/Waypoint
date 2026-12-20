package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record OpenWaypointsPayload(List<WaypointData> waypoints, boolean global, boolean canManageGlobals)
        implements CustomPacketPayload {

    public static final Type<OpenWaypointsPayload> TYPE = new Type<>(Waypoint.id("open_waypoints"));

    public static final StreamCodec<ByteBuf, OpenWaypointsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(ArrayList::new, WaypointData.STREAM_CODEC),
            OpenWaypointsPayload::waypoints,
            ByteBufCodecs.BOOL, OpenWaypointsPayload::global,
            ByteBufCodecs.BOOL, OpenWaypointsPayload::canManageGlobals,
            OpenWaypointsPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
