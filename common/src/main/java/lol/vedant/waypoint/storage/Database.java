package lol.vedant.waypoint.storage;


import lol.vedant.waypoint.PlayerWaypoint;

import java.util.List;
import java.util.UUID;

public interface Database {

    void init();

    void close();

    PlayerWaypoint getPlayerWaypoint(UUID player, String identifier);

    List<PlayerWaypoint> getAllPlayerWaypoints(UUID player);

    void createPlayerWaypoint(UUID player, PlayerWaypoint waypoint);

    void deletePlayerWaypoint(UUID player, String identifier);

    List<PlayerWaypoint> getAllWaypoints();

    void savePlayerWaypoint(PlayerWaypoint waypoint);

    PlayerWaypoint getWaypoint(String identifier);

    void createWaypoint(PlayerWaypoint waypoint);

    void deleteWaypoint(String identifier);

}
