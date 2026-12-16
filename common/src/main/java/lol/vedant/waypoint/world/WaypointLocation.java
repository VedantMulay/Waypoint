package lol.vedant.waypoint.world;

public interface WaypointLocation {

    public WaypointWorld getWorld();

    public double getX();

    public double getY();

    public double getZ();

    public float getYaw();

    public float getPitch();
}
