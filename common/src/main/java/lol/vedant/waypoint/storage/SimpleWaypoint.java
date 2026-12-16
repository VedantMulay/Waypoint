package lol.vedant.waypoint.storage;

import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.world.WaypointLocation;

public class SimpleWaypoint implements PlayerWaypoint {

    private final String identifier;
    private final String name;
    private final String requiredPermission;
    private final WaypointLocation location;
    private WaypointPlayer player; // may be null for rows loaded from storage

    public SimpleWaypoint(String identifier, String name, String requiredPermission, WaypointLocation location) {
        this.identifier = identifier;
        this.name = name;
        this.requiredPermission = requiredPermission;
        this.location = location;
    }

    @Override
    public String getIdentifier() {
        return this.identifier;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getPermission() {
        return this.requiredPermission;
    }

    @Override
    public WaypointPlayer getPlayer() {
        return this.player;
    }

    @Override
    public void setPlayer(WaypointPlayer player) {
        this.player = player;
    }

    @Override
    public WaypointLocation getLocation() {
        return this.location;
    }

    @Override
    public void start() {

    }

    @Override
    public void stop() {

    }
}
