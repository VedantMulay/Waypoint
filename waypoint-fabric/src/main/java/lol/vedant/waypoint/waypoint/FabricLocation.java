package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.world.WaypointWorld;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class FabricLocation implements WaypointLocation {

    private WaypointWorld world;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;

    public FabricLocation(Player player) {
        this.world = new FabricWorld(player.level());
        Vec3 position = player.position();
        this.x = position.x();
        this.y = position.y();
        this.z = position.z();

        this.yaw = player.getYRot();
        this.pitch = player.getXRot();
    }

    public FabricLocation(WaypointWorld world, double x, double y, double z, float yaw, float pitch) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public WaypointWorld getWorld() {
        return world;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public double getZ() {
        return z;
    }

    @Override
    public float getYaw() {
        return yaw;
    }

    @Override
    public float getPitch() {
        return pitch;
    }
}
