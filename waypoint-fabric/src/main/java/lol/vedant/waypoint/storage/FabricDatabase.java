package lol.vedant.waypoint.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.waypoint.FabricWaypoint;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class FabricDatabase {
    //Path databaseFile = Waypoint.getInstance().getDataFolder().toPath();
    //SQLiteUtils utils;
    HikariDataSource dataSource;

    public FabricDatabase() {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.toAbsolutePath() + "/data.db");
        config.setDriverClassName("org.sqlite.JDBC");
        config.setMaximumPoolSize(1);
        config.setPoolName("Waypoint-Pool");

        String player_waypoints = "CREATE TABLE IF NOT EXISTS player_waypoints (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "uuid VARCHAR(36)," +
                "identifier VARCHAR(32)," +
                "name VARCHAR(64)," +
                "location VARCHAR(255)," +
                "create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String global_waypoints = "CREATE TABLE IF NOT EXISTS global_waypoints(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "identifier VARCHAR(32)," +
                "name VARCHAR(64)," +
                "location VARCHAR(255)," +
                "create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "created_by VARCHAR(16))";
    }

    public void init() {

    }

    FabricWaypoint getPlayerWaypoint(UUID player, String identifier) {

    }

    List<FabricWaypoint> getAllPlayerWaypoints(UUID player) {

    }

    void createPlayerWaypoint(UUID player, FabricWaypoint waypoint) {

    }

    void deletePlayerWaypoint(UUID player, String identifier) {

    }

    List<FabricWaypoint> getAllWaypoints() {

    }

    void savePlayerWaypoint(FabricWaypoint waypoint) {

    }

    FabricWaypoint getWaypoint(String identifier) {

    }

    void createWaypoint(FabricWaypoint waypoint) {

    }

    void deleteWaypoint(String identifier) {

    }

}
