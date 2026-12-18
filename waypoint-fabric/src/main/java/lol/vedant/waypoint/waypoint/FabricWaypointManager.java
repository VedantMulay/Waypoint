package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.world.WaypointLocation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FabricWaypointManager {

    private static final int UPDATE_INTERVAL = 10;
    private static final List<String> DIRECTIONS = List.of("↑", "↗", "→", "↘", "↓", "↙", "←", "↖");

    private final Map<UUID, PlayerWaypoint> activeWaypoints = new HashMap<>();
    private int tickCounter;

    public void startWaypoint(ServerPlayer player, PlayerWaypoint waypoint) {
        stopWaypoint(player);
        waypoint.start();
        activeWaypoints.put(player.getUUID(), waypoint);
    }

    public void stopWaypoint(ServerPlayer player) {
        PlayerWaypoint waypoint = activeWaypoints.remove(player.getUUID());
        if (waypoint != null) {
            waypoint.stop();
        }
    }

    public boolean hasActiveWaypoint(ServerPlayer player) {
        return activeWaypoints.containsKey(player.getUUID());
    }

    public void tick(MinecraftServer server) {
        if (++tickCounter % UPDATE_INTERVAL != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerWaypoint waypoint = activeWaypoints.get(player.getUUID());
            if (waypoint != null) {
                displayNavigation(player, waypoint);
            }
        }
    }

    private void displayNavigation(ServerPlayer player, PlayerWaypoint waypoint) {
        WaypointLocation location = waypoint.getLocation();
        double dx = location.getX() - player.getX();
        double dy = location.getY() - player.getY();
        double dz = location.getZ() - player.getZ();
        int distance = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);

        float yawToTarget = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float relative = Mth.wrapDegrees(yawToTarget - player.getYRot());
        String direction = DIRECTIONS.get(Math.round(((relative % 360) + 360) % 360 / 45.0f) % 8);
        String height = dy > 2 ? " ▲" : dy < -2 ? " ▼" : "";

        player.sendOverlayMessage(
                Component.literal(waypoint.getName() + " ").withStyle(ChatFormatting.GREEN)
                        .append(Component.literal(distance + "m" + height + " ").withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(direction).withStyle(ChatFormatting.WHITE)));
    }
}
