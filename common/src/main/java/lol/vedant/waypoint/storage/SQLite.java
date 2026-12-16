package lol.vedant.waypoint.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.world.WaypointWorld;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SQLite implements Database {
    private final Path databaseFile;
    private SQLiteUtils utils;
    private HikariDataSource dataSource;

    /**
     * @param dataFolder folder the data.db file is created in; the platform module decides where this is
     */
    public SQLite(Path dataFolder) {
        this.databaseFile = dataFolder;
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(databaseFile);
        } catch (Exception e) {
            throw new RuntimeException("Could not create database folder " + databaseFile, e);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + databaseFile.resolve("data.db").toAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setMaximumPoolSize(1);
        config.setPoolName("Waypoint-Pool");

        String player_waypoints = "CREATE TABLE IF NOT EXISTS player_waypoints (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "uuid VARCHAR(36)," +
                "identifier VARCHAR(32)," +
                "name VARCHAR(64)," +
                "world VARCHAR(64)," +
                "location VARCHAR(255)," +
                "create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String global_waypoints = "CREATE TABLE IF NOT EXISTS global_waypoints(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "identifier VARCHAR(32)," +
                "name VARCHAR(64)," +
                "world VARCHAR(64)," +
                "location VARCHAR(255)," +
                "create_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "created_by VARCHAR(36))";

        dataSource = new HikariDataSource(config);
        this.utils = new SQLiteUtils(dataSource);

        utils.update(player_waypoints);
        utils.update(global_waypoints);
    }

    public void close() {
        if (dataSource != null) dataSource.close();
    }

    // Location is stored as "dimension,x,y,z,yaw,pitch"
    private String serializeLocation(WaypointLocation loc) {
        return loc.getWorld().getDimension() + ","
                + loc.getX() + "," + loc.getY() + "," + loc.getZ()
                + "," + loc.getYaw() + "," + loc.getPitch();
    }

    private WaypointLocation deserializeLocation(String raw) {
        String[] p = raw.split(",");
        return new SimpleLocation(p[0],
                Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                Float.parseFloat(p[4]), Float.parseFloat(p[5]));
    }

    private PlayerWaypoint map(ResultSet rs) throws SQLException {
        return new SimpleWaypoint(
                rs.getString("identifier"),
                rs.getString("name"),
                null,
                deserializeLocation(rs.getString("location")));
    }

    @Override
    public PlayerWaypoint getPlayerWaypoint(UUID player, String identifier) {
        return utils.query(
                "SELECT identifier, name, location FROM player_waypoints WHERE uuid = ? AND identifier = ? LIMIT 1",
                rs -> rs.next() ? map(rs) : null, player.toString(), identifier);
    }

    @Override
    public List<PlayerWaypoint> getAllPlayerWaypoints(UUID player) {
        return utils.query(
                "SELECT identifier, name, location FROM player_waypoints WHERE uuid = ?",
                rs -> {
                    List<PlayerWaypoint> out = new ArrayList<>();
                    while (rs.next()) out.add(map(rs));
                    return out;
                }, player.toString());
    }

    @Override
    public void createPlayerWaypoint(UUID player, PlayerWaypoint waypoint) {
        utils.update("INSERT INTO player_waypoints(uuid, identifier, name, world, location) VALUES(?,?,?,?,?)",
                player.toString(), waypoint.getIdentifier(), waypoint.getName(),
                waypoint.getLocation().getWorld().getDimension(),
                serializeLocation(waypoint.getLocation()));
    }

    @Override
    public void deletePlayerWaypoint(UUID player, String identifier) {
        utils.update("DELETE FROM player_waypoints WHERE uuid = ? AND identifier = ?",
                player.toString(), identifier);
    }

    @Override
    public List<PlayerWaypoint> getAllWaypoints() {
        return utils.query("SELECT identifier, name, location FROM global_waypoints", rs -> {
            List<PlayerWaypoint> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        });
    }

    @Override
    public void savePlayerWaypoint(PlayerWaypoint waypoint) {
        WaypointPlayer player = waypoint.getPlayer();
        if (player == null) {
            throw new IllegalArgumentException("Cannot save a player waypoint without a player: " + waypoint.getIdentifier());
        }
        utils.update("UPDATE player_waypoints SET name = ?, world = ?, location = ? WHERE uuid = ? AND identifier = ?",
                waypoint.getName(),
                waypoint.getLocation().getWorld().getDimension(),
                serializeLocation(waypoint.getLocation()),
                player.getUUID().toString(),
                waypoint.getIdentifier());
    }

    @Override
    public PlayerWaypoint getWaypoint(String identifier) {
        return utils.query(
                "SELECT identifier, name, location FROM global_waypoints WHERE identifier = ? LIMIT 1",
                rs -> rs.next() ? map(rs) : null, identifier);
    }

    @Override
    public void createWaypoint(PlayerWaypoint waypoint) {
        WaypointPlayer creator = waypoint.getPlayer();
        utils.update("INSERT INTO global_waypoints(identifier, name, world, location, created_by) VALUES(?,?,?,?,?)",
                waypoint.getIdentifier(), waypoint.getName(),
                waypoint.getLocation().getWorld().getDimension(),
                serializeLocation(waypoint.getLocation()),
                creator != null ? creator.getUUID().toString() : null);
    }

    @Override
    public void deleteWaypoint(String identifier) {
        utils.update("DELETE FROM global_waypoints WHERE identifier = ?", identifier);
    }

    // Minimal location/world holders for rows read back from the database
    private record SimpleLocation(String dimension, double x, double y, double z, float yaw, float pitch)
            implements WaypointLocation {
        @Override
        public WaypointWorld getWorld() {
            return new WaypointWorld() {
                @Override
                public String getName() {
                    return dimension;
                }

                @Override
                public String getDimension() {
                    return dimension;
                }

                @Override
                public WaypointLocation getLocation() {
                    return SimpleLocation.this;
                }
            };
        }

        @Override
        public double getX() { return x; }

        @Override
        public double getY() { return y; }

        @Override
        public double getZ() { return z; }

        @Override
        public float getYaw() { return yaw; }

        @Override
        public float getPitch() { return pitch; }
    }
}
