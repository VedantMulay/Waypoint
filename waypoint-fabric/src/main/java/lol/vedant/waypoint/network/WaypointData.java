package lol.vedant.waypoint.network;

import lol.vedant.waypoint.PlayerWaypoint;
import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.world.WaypointLocation;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record WaypointData(String id, String name, String dimension, int x, int y, int z) {

    public static WaypointData of(PlayerWaypoint waypoint) {
        WaypointLocation location = waypoint.getLocation();
        return new WaypointData(
                waypoint.getIdentifier(),
                waypoint.getName(),
                location.getWorld().getDimension(),
                (int) location.getX(),
                (int) location.getY(),
                (int) location.getZ()
        );
    }

    public static final StreamCodec<ByteBuf, WaypointData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, WaypointData::id,
            ByteBufCodecs.STRING_UTF8, WaypointData::name,
            ByteBufCodecs.STRING_UTF8, WaypointData::dimension,
            ByteBufCodecs.VAR_INT, WaypointData::x,
            ByteBufCodecs.VAR_INT, WaypointData::y,
            ByteBufCodecs.VAR_INT, WaypointData::z,
            WaypointData::new
    );
}
