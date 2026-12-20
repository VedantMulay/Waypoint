package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.world.WaypointLocation;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record WaypointData(String id, String name, String dimension, int x, int y, int z, boolean global) {

    // 7 members exceed StreamCodec.composite's overload limit, hence the manual codec
    public static final StreamCodec<ByteBuf, WaypointData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WaypointData decode(ByteBuf buf) {
            return new WaypointData(
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf));
        }

        @Override
        public void encode(ByteBuf buf, WaypointData data) {
            ByteBufCodecs.STRING_UTF8.encode(buf, data.id());
            ByteBufCodecs.STRING_UTF8.encode(buf, data.name());
            ByteBufCodecs.STRING_UTF8.encode(buf, data.dimension());
            ByteBufCodecs.VAR_INT.encode(buf, data.x());
            ByteBufCodecs.VAR_INT.encode(buf, data.y());
            ByteBufCodecs.VAR_INT.encode(buf, data.z());
            ByteBufCodecs.BOOL.encode(buf, data.global());
        }
    };

    public static WaypointData of(PlayerWaypoint waypoint, boolean global) {
        WaypointLocation location = waypoint.getLocation();
        return new WaypointData(
                waypoint.getIdentifier(),
                waypoint.getName(),
                location.getWorld().getDimension(),
                (int) location.getX(),
                (int) location.getY(),
                (int) location.getZ(),
                global
        );
    }
}
