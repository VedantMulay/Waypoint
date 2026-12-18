package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.world.WaypointWorld;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class FabricPlayer implements WaypointPlayer {

    Player player;


    public FabricPlayer(Player player) {
        this.player = player;
    }

    @Override
    public String getName() {
        return player.getName().getString();
    }

    @Override
    public UUID getUUID() {
        return player.getUUID();
    }

    @Override
    public WaypointWorld getWorld() {
        return new FabricWorld(player.level());
    }

    @Override
    public WaypointLocation getLocation() {
        return new FabricLocation(player);
    }

    @Override
    public int getDistance(WaypointLocation location) {
        if (!player.level().dimension().identifier().toString().equals(location.getWorld().getDimension())) {
            return -1;
        }
        double dx = location.getX() - player.getX();
        double dy = location.getY() - player.getY();
        double dz = location.getZ() - player.getZ();
        return (int) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
