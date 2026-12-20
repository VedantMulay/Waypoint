package lol.vedant.waypoint.network;

import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.storage.Database;
import lol.vedant.waypoint.storage.SimpleWaypoint;
import lol.vedant.waypoint.waypoint.FabricLocation;
import lol.vedant.waypoint.waypoint.FabricPlayer;
import lol.vedant.waypoint.waypoint.FabricWaypoint;
import lol.vedant.waypoint.waypoint.FabricWaypointManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.ArrayList;
import java.util.List;

public final class Networking {

    private Networking() {
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(OpenWaypointsPayload.TYPE, OpenWaypointsPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ActiveWaypointPayload.TYPE, ActiveWaypointPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SelectWaypointPayload.TYPE, SelectWaypointPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DeleteWaypointPayload.TYPE, DeleteWaypointPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CreateWaypointPayload.TYPE, CreateWaypointPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BrowseWaypointsPayload.TYPE, BrowseWaypointsPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StopNavigationPayload.TYPE, StopNavigationPayload.STREAM_CODEC);
    }

    public static void registerServerHandlers() {
        ServerPlayNetworking.registerGlobalReceiver(SelectWaypointPayload.TYPE, (payload, context) ->
                context.server().execute(() -> select(context.player(), payload.id())));

        ServerPlayNetworking.registerGlobalReceiver(DeleteWaypointPayload.TYPE, (payload, context) ->
                context.server().execute(() -> {
                    if (payload.global()) {
                        Waypoint.getDatabase().deleteWaypoint(payload.id());
                    } else {
                        Waypoint.getDatabase().deletePlayerWaypoint(context.player().getUUID(), payload.id());
                    }
                    openBrowser(context.player(), payload.global());
                }));

        ServerPlayNetworking.registerGlobalReceiver(BrowseWaypointsPayload.TYPE, (payload, context) ->
                context.server().execute(() -> openBrowser(context.player(), payload.global())));

        ServerPlayNetworking.registerGlobalReceiver(CreateWaypointPayload.TYPE, (payload, context) ->
                context.server().execute(() -> create(context.player(), payload.name().trim(), payload.global())));

        ServerPlayNetworking.registerGlobalReceiver(StopNavigationPayload.TYPE, (payload, context) ->
                context.server().execute(() -> {
                    FabricWaypointManager manager = Waypoint.getWaypointManager();
                    if (manager.hasActiveWaypoint(context.player())) {
                        manager.stopWaypoint(context.player());
                        context.player().sendSystemMessage(Component.literal("Your active waypoint has been stopped.").withStyle(ChatFormatting.RED));
                    } else {
                        context.player().sendSystemMessage(Component.literal("You don't have an active waypoint.").withStyle(ChatFormatting.RED));
                    }
                }));
    }

    public static void openBrowser(ServerPlayer player, boolean global) {
        Database database = Waypoint.getDatabase();
        List<WaypointData> data = new ArrayList<>();
        if (global) {
            for (lol.vedant.waypoint.PlayerWaypoint waypoint : database.getAllWaypoints()) {
                data.add(WaypointData.of(waypoint, true));
            }
        } else {
            for (lol.vedant.waypoint.PlayerWaypoint waypoint : database.getAllPlayerWaypoints(player.getUUID())) {
                data.add(WaypointData.of(waypoint, false));
            }
        }
        boolean canManageGlobals = player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS));
        ServerPlayNetworking.send(player, new OpenWaypointsPayload(data, global, canManageGlobals));
    }

    private static void select(ServerPlayer player, String id) {
        Database database = Waypoint.getDatabase();
        lol.vedant.waypoint.PlayerWaypoint stored = database.getPlayerWaypoint(player.getUUID(), id);
        if (stored == null) {
            stored = database.getWaypoint(id);
        }
        if (stored == null) {
            player.sendSystemMessage(Component.literal("Waypoint not found!").withStyle(ChatFormatting.RED));
            return;
        }

        WaypointPlayer fabricPlayer = new FabricPlayer(player);
        FabricWaypoint waypoint = new FabricWaypoint(stored.getIdentifier(), stored.getName(), stored.getLocation(), fabricPlayer);
        Waypoint.getWaypointManager().startWaypoint(player, waypoint);
        player.sendSystemMessage(Component.literal("Navigating to " + stored.getName()).withStyle(ChatFormatting.GREEN));
    }

    private static void create(ServerPlayer player, String name, boolean global) {
        if (name.isBlank()) {
            player.sendSystemMessage(Component.literal("Waypoint name cannot be empty!").withStyle(ChatFormatting.RED));
            return;
        }
        if (global && !player.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS))) {
            player.sendSystemMessage(Component.literal("Only operators can create global waypoints!").withStyle(ChatFormatting.RED));
            return;
        }

        Database database = Waypoint.getDatabase();
        String base = name.toLowerCase().replaceAll("[^a-z0-9_-]", "_");
        String id = base;
        int suffix = 2;
        while (database.getPlayerWaypoint(player.getUUID(), id) != null || database.getWaypoint(id) != null) {
            id = base + "-" + suffix++;
        }

        SimpleWaypoint waypoint = new SimpleWaypoint(id, name, null, new FabricLocation(player));
        if (global) {
            database.createWaypoint(waypoint);
        } else {
            database.createPlayerWaypoint(player.getUUID(), waypoint);
        }
        player.sendSystemMessage(Component.literal((global ? "Global waypoint " : "Waypoint ") + name + " created!").withStyle(ChatFormatting.GREEN));
        openBrowser(player, global);
    }
}
