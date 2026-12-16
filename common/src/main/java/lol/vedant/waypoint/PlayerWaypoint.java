package lol.vedant.waypoint;

import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.world.WaypointLocation;

public interface PlayerWaypoint {

    public String getIdentifier();

    public String getName();

    public String getPermission();

    public WaypointPlayer getPlayer();

    public void setPlayer(WaypointPlayer player);

    public WaypointLocation getLocation();

    public void start();

    public void stop();



}
