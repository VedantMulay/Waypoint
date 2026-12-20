package lol.vedant.waypoint.network;

import io.netty.buffer.ByteBuf;
import lol.vedant.waypoint.Waypoint;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CreateWaypointPayload(String name, boolean global) implements CustomPacketPayload {

    public static final Type<CreateWaypointPayload> TYPE = new Type<>(Waypoint.id("create_waypoint"));

    public static final StreamCodec<ByteBuf, CreateWaypointPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, CreateWaypointPayload::name,
            ByteBufCodecs.BOOL, CreateWaypointPayload::global,
            CreateWaypointPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
