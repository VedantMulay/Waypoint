package lol.vedant.waypoint.player;

import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.world.WaypointWorld;

import java.util.UUID;

public interface WaypointPlayer {

    public String getName();

    public UUID getUUID();

    public WaypointWorld getWorld();

    public WaypointLocation getLocation();

    public int getDistance(WaypointLocation location);
}
