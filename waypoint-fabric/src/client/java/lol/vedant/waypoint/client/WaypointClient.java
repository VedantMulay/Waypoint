package lol.vedant.waypoint.client;

import lol.vedant.waypoint.client.gui.WaypointBrowserScreen;
import lol.vedant.waypoint.config.WaypointSettings;
import lol.vedant.waypoint.network.ActiveWaypointPayload;
import lol.vedant.waypoint.network.OpenWaypointsPayload;
import lol.vedant.waypoint.network.WaypointData;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class WaypointClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Path settingsFile = FabricLoader.getInstance().getConfigDir().resolve("waypoint/settings.json");
		WaypointSettings.get().load(settingsFile);
		WaypointHud.register();
		ClientPlayNetworking.registerGlobalReceiver(OpenWaypointsPayload.TYPE, (payload, context) ->
				context.client().execute(() -> context.client().setScreenAndShow(
						new WaypointBrowserScreen(payload.waypoints(), payload.global(), payload.canManageGlobals()))));
		ClientPlayNetworking.registerGlobalReceiver(ActiveWaypointPayload.TYPE, (payload, context) ->
				context.client().execute(() -> {
					if (payload.name().isEmpty()) {
						WaypointHud.setActive(null);
					} else {
						WaypointHud.setActive(new WaypointData(payload.name(), payload.name(), payload.dimension(), payload.x(), payload.y(), payload.z(), false));
					}
				}));
	}
}
