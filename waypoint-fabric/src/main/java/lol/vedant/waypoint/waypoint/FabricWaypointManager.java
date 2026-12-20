package lol.vedant.waypoint.waypoint;

import lol.vedant.waypoint.PlayerWaypoint;
import com.mojang.math.Transformation;
import lol.vedant.waypoint.config.WaypointSettings;
import lol.vedant.waypoint.world.WaypointLocation;
import lol.vedant.waypoint.network.ActiveWaypointPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4f;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class FabricWaypointManager {

    private static final List<String> DIRECTIONS = List.of("↑", "↗", "→", "↘", "↓", "↙", "←", "↖");
    private static final float BEAM_WIDTH = 0.3f;
    private static final float BEAM_HEIGHT = 60f;

    private final Map<UUID, PlayerWaypoint> activeWaypoints = new HashMap<>();
    private final Map<UUID, MarkerInfo> markers = new HashMap<>();
    private int tickCounter;

    private record MarkerInfo(UUID entityUuid, ResourceKey<Level> dimension) {
    }

    public void startWaypoint(ServerPlayer player, PlayerWaypoint waypoint) {
        stopWaypoint(player);
        waypoint.start();
        activeWaypoints.put(player.getUUID(), waypoint);
        WaypointLocation location = waypoint.getLocation();
        ServerPlayNetworking.send(player, new ActiveWaypointPayload(
                waypoint.getName(),
                location.getWorld().getDimension(),
                (int) location.getX(),
                (int) location.getY(),
                (int) location.getZ()));
        if (WaypointSettings.get().beam) {
            spawnBeam(player, location);
        }
    }

    public void stopWaypoint(ServerPlayer player) {
        PlayerWaypoint waypoint = activeWaypoints.remove(player.getUUID());
        removeMarker(player.level().getServer(), player.getUUID());
        if (waypoint != null) {
            waypoint.stop();
            ServerPlayNetworking.send(player, ActiveWaypointPayload.EMPTY);
        }
    }

    public boolean hasActiveWaypoint(ServerPlayer player) {
        return activeWaypoints.containsKey(player.getUUID());
    }

    public void tick(MinecraftServer server) {
        WaypointSettings settings = WaypointSettings.get();
        tickCounter++;

        // Drop navigation state (and the beacon beam) for players who left
        Set<UUID> online = server.getPlayerList().getPlayers().stream()
                .map(ServerPlayer::getUUID)
                .collect(Collectors.toSet());
        List<UUID> gone = markers.keySet().stream().filter(uuid -> !online.contains(uuid)).toList();
        for (UUID uuid : gone) {
            removeMarker(server, uuid);
            activeWaypoints.remove(uuid);
        }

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

            if (settings.actionBar && tickCounter % 2 == 0) {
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

    // A glowing block display stretched into a thin column renders like a beacon beam
    // and its glow outline is visible through walls. The marker gets a deterministic UUID
    // derived from the waypoint position, so a copy that persisted to disk while its chunk
    // was unloaded is found and removed even after relogging.
    private void spawnBeam(ServerPlayer player, WaypointLocation location) {
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION,
                Identifier.parse(location.getWorld().getDimension()));
        ServerLevel level = player.level().getServer().getLevel(dimension);
        if (level == null) {
            return;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(Identifier.parse("minecraft:block_display"))
                .map(Holder.Reference::value)
                .orElse(null);
        if (type == null) {
            return;
        }

        UUID markerUuid = markerUuid(location);
        Entity existing = level.getEntity(markerUuid);
        if (existing != null) {
            existing.discard();
        }

        Display.BlockDisplay marker = new Display.BlockDisplay(type, level);
        marker.setUUID(markerUuid);
        marker.setPos(Math.floor(location.getX()), Math.floor(location.getY()), Math.floor(location.getZ()));
        marker.setBlockState(Blocks.STAINED_GLASS.lightBlue().defaultBlockState());
        marker.setGlowingTag(true);
        marker.setInvisible(true);
        marker.setViewRange(5.0f);
        marker.setTransformation(new Transformation(new Matrix4f()
                .translate(0.5f - BEAM_WIDTH / 2, 0, 0.5f - BEAM_WIDTH / 2)
                .scale(BEAM_WIDTH, BEAM_HEIGHT, BEAM_WIDTH)));
        level.addFreshEntity(marker);
        markers.put(player.getUUID(), new MarkerInfo(markerUuid, dimension));
    }

    private static UUID markerUuid(WaypointLocation location) {
        String seed = "waypoint-marker:" + location.getWorld().getDimension()
                + ":" + Math.floor(location.getX()) + "," + Math.floor(location.getY()) + "," + Math.floor(location.getZ());
        return UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
    }

    private void removeMarker(MinecraftServer server, UUID playerUuid) {
        MarkerInfo info = markers.remove(playerUuid);
        if (info == null) {
            return;
        }
        Level level = server.getLevel(info.dimension());
        if (level == null) {
            return;
        }
        Entity marker = level.getEntity(info.entityUuid());
        if (marker != null) {
            marker.discard();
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
