package lol.vedant.waypoint.storage;

import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.world.WaypointWorld;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SQLiteTest {

    @TempDir
    Path tempDir;

    private WaypointLocation loc(String dimension) {
        return new WaypointLocation() {
            @Override public WaypointWorld getWorld() {
                return new WaypointWorld() {
                    @Override public String getName() { return dimension; }
                    @Override public String getDimension() { return dimension; }
                    @Override public WaypointLocation getLocation() { return null; }
                };
            }
            @Override public double getX() { return 1.5; }
            @Override public double getY() { return 64.0; }
            @Override public double getZ() { return -3.25; }
            @Override public float getYaw() { return 90.0f; }
            @Override public float getPitch() { return -10.5f; }
        };
    }

    @Test
    void createAndGetWaypointRoundTrip() {
        SQLite db = new SQLite(tempDir.resolve("wptest"));
        db.init();
        try {
            db.createWaypoint(new SimpleWaypoint("home", "Home", null, loc("minecraft:overworld")));

            PlayerWaypoint loaded = db.getWaypoint("home");
            assertEquals("home", loaded.getIdentifier());
            assertEquals("Home", loaded.getName());
            assertEquals("minecraft:overworld", loaded.getLocation().getWorld().getDimension());
            assertEquals(1.5, loaded.getLocation().getX());
            assertEquals(64.0, loaded.getLocation().getY());
            assertEquals(-3.25, loaded.getLocation().getZ());
            assertEquals(90.0f, loaded.getLocation().getYaw());
            assertEquals(-10.5f, loaded.getLocation().getPitch());

            assertEquals(null, db.getWaypoint("missing"));
        } finally {
            db.close();
        }
    }

    @Test
    void playerWaypointCrud() {
        SQLite db = new SQLite(tempDir.resolve("wptest2"));
        db.init();
        try {
            UUID uuid = UUID.randomUUID();
            db.createPlayerWaypoint(uuid, new SimpleWaypoint("mine", "Mine", null, loc("minecraft:the_nether")));

            assertEquals(1, db.getAllPlayerWaypoints(uuid).size());
            assertEquals("Mine", db.getPlayerWaypoint(uuid, "mine").getName());

            db.deletePlayerWaypoint(uuid, "mine");
            assertNull(db.getPlayerWaypoint(uuid, "mine"));
        } finally {
            db.close();
        }
    }
}
