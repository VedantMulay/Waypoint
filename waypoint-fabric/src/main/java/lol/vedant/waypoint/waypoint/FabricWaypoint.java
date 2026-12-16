package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.world.WaypointLocation;

public class FabricWaypoint implements PlayerWaypoint {

    private final String identifier;
    private final String name;
    private WaypointPlayer player;
    private final String yUp = "&a(↑)";
    private final String yDown = "&a(↓)";
    private String requiredPermission = null;
    private final WaypointLocation location;
    private String yIndicator = "";

    public FabricWaypoint(String identifier, String name, WaypointLocation location) {
        this.identifier = identifier;
        this.name = name;
        this.location = location;
    }

    public FabricWaypoint(String identifier, String name, WaypointLocation location, String requiredPermission) {
        this.identifier = identifier;
        this.name = name;
        this.location = location;
        this.requiredPermission = requiredPermission;
    }

    public FabricWaypoint(String identifier, String name, WaypointLocation location, WaypointPlayer player) {
        this.identifier = identifier;
        this.name = name;
        this.location = location;
        this.player = player;
    }

    public FabricWaypoint(String identifier, String name, WaypointLocation location, WaypointPlayer player, String requiredPermission) {
        this.identifier = identifier;
        this.name = name;
        this.location = location;
        this.player = player;
        this.requiredPermission = requiredPermission;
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
        // TODO: Starting logic of the waypoint (Fabric)
    }

    @Override
    public void stop() {
        //TODO: Stopping logic of the waypoint (Fabric)
    }
}
