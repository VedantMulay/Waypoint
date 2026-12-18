package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.world.WaypointWorld;
import net.minecraft.world.level.Level;

public class FabricWorld implements WaypointWorld {

    private final Level level;

    public FabricWorld(Level level) {
        this.level = level;
    }

    @Override
    public String getName() {
        return "World"; //Useless on fabric servers
    }

    @Override
    public String getDimension() {
        return level.dimension().identifier().toString();
    }

    @Override
    public WaypointLocation getLocation() {
        return null;
    }
}
