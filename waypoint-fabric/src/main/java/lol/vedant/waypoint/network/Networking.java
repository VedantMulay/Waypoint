package lol.vedant.waypoint.network;

import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.player.WaypointPlayer;
import lol.vedant.waypoint.storage.Database;
import lol.vedant.waypoint.waypoint.FabricPlayer;
import lol.vedant.waypoint.waypoint.FabricWaypoint;
import lol.vedant.waypoint.waypoint.FabricWaypointManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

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
                    openBrowser(context.player());
                }));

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

    public static void openBrowser(ServerPlayer player) {
        Database database = Waypoint.getDatabase();
        List<WaypointData> data = new ArrayList<>();
        for (lol.vedant.waypoint.PlayerWaypoint waypoint : database.getAllPlayerWaypoints(player.getUUID())) {
            data.add(WaypointData.of(waypoint, false));
        }
        for (lol.vedant.waypoint.PlayerWaypoint waypoint : database.getAllWaypoints()) {
            data.add(WaypointData.of(waypoint, true));
        }
        ServerPlayNetworking.send(player, new OpenWaypointsPayload(data));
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
}
