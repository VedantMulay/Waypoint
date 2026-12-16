package lol.vedant.waypoint.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.api.database.Database;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class SQLite implements Database {
    Path databaseFile = "some path";
    SQLiteUtils utils;
    HikariDataSource dataSource;

    @Override
    public void init() {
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

        dataSource = new HikariDataSource(config);
        this.utils = new SQLiteUtils(dataSource);

        utils.update(player_waypoints);
        utils.update(global_waypoints);
    }

    @Override
    public PlayerWaypoint getPlayerWaypoint(UUID player, String identifier) {
        return null;
    }

    @Override
    public List<PlayerWaypoint> getAllPlayerWaypoints(UUID player) {
        return List.of();
    }

    @Override
    public void createPlayerWaypoint(UUID player, PlayerWaypoint waypoint) {

    }

    @Override
    public void deletePlayerWaypoint(UUID player, String identifier) {

    }

    @Override
    public List<PlayerWaypoint> getAllWaypoints() {
        return List.of();
    }

    @Override
    public void savePlayerWaypoint(PlayerWaypoint waypoint) {

    }

    @Override
    public PlayerWaypoint getWaypoint(String identifier) {
        return null;
    }

    @Override
    public void createWaypoint(PlayerWaypoint waypoint) {

    }

    @Override
    public void deleteWaypoint(String identifier) {

    }
}
