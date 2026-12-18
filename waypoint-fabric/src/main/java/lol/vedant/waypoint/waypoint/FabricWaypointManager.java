package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.PlayerWaypoint;
import lol.vedant.waypoint.config.WaypointSettings;
import lol.vedant.waypoint.world.WaypointLocation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FabricWaypointManager {

    private static final int UPDATE_INTERVAL = 5;
    private static final int BEAM_HEIGHT = 12;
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
        WaypointSettings settings = WaypointSettings.get();
        tickCounter++;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerWaypoint waypoint = activeWaypoints.get(player.getUUID());
            if (waypoint == null) {
                continue;
            }
            WaypointLocation location = waypoint.getLocation();
            if (!sameDimension(player, location)) {
                continue;
            }

            double dx = location.getX() - player.getX();
            double dy = location.getY() - player.getY();
            double dz = location.getZ() - player.getZ();
            int distance = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance <= settings.arrivalDistance) {
                arrive(player, waypoint);
                continue;
            }

            if (settings.trail) {
                spawnTrail(player, dx, dy, dz);
            }
            if (settings.beam) {
                spawnBeam(player, location);
            }
            if (settings.hud && tickCounter % 2 == 0) {
                displayHud(player, waypoint, dx, dy, dz, distance);
            }
        }
    }

    private void arrive(ServerPlayer player, PlayerWaypoint waypoint) {
        stopWaypoint(player);
        player.sendSystemMessage(Component.literal("You reached " + waypoint.getName() + "!").withStyle(ChatFormatting.GREEN));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private void spawnTrail(ServerPlayer player, double dx, double dy, double dz) {
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double ux = dx / length;
        double uy = dy / length;
        double uz = dz / length;
        for (int step = 1; step <= 5; step++) {
            double offset = step * 1.5;
            player.level().sendParticles(player, ParticleTypes.END_ROD, true, false,
                    player.getX() + ux * offset,
                    player.getEyeY() + uy * offset,
                    player.getZ() + uz * offset,
                    1, 0, 0, 0, 0);
        }
    }

    private void spawnBeam(ServerPlayer player, WaypointLocation location) {
        double x = Math.floor(location.getX()) + 0.5;
        double z = Math.floor(location.getZ()) + 0.5;
        double baseY = Math.floor(location.getY());
        for (int i = 0; i <= BEAM_HEIGHT; i += 2) {
            player.level().sendParticles(player, ParticleTypes.END_ROD, true, false,
                    x, baseY + i, z, 1, 0, 0, 0, 0);
        }
    }

    private void displayHud(ServerPlayer player, PlayerWaypoint waypoint, double dx, double dy, double dz, int distance) {
        float yawToTarget = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float relative = Mth.wrapDegrees(yawToTarget - player.getYRot());
        String direction = DIRECTIONS.get(Math.round(((relative % 360) + 360) % 360 / 45.0f) % 8);
        String height = dy > 2 ? " ▲" : dy < -2 ? " ▼" : "";

        player.sendOverlayMessage(
                Component.literal(waypoint.getName() + " ").withStyle(ChatFormatting.GREEN)
                        .append(Component.literal(distance + "m" + height + " ").withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(direction).withStyle(ChatFormatting.WHITE)));
    }

    private boolean sameDimension(ServerPlayer player, WaypointLocation location) {
        return player.level().dimension().identifier().toString().equals(location.getWorld().getDimension());
    }
}
