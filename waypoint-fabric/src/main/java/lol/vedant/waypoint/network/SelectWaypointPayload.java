package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SelectWaypointPayload(String id) implements CustomPacketPayload {

    public static final Type<SelectWaypointPayload> TYPE = new Type<>(Waypoint.id("select_waypoint"));

    public static final StreamCodec<ByteBuf, SelectWaypointPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SelectWaypointPayload::id,
            SelectWaypointPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
