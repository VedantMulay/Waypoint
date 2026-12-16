package lol.vedant.waypoint.storage;

import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.world.WaypointLocation;

public class SimpleWaypoint implements PlayerWaypoint {



    @Override
    public String getIdentifier() {
        return "";
    }

    @Override
    public String getName() {
        return "";
    }

    @Override
    public String getPermission() {
        return "";
    }

    @Override
    public WaypointPlayer getPlayer() {
        return null;
    }

    @Override
    public void setPlayer(WaypointPlayer player) {

    }

    @Override
    public WaypointLocation getLocation() {
        return null;
    }

    @Override
    public void start() {

    }

    @Override
    public void stop() {

    }
}
