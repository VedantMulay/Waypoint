package lol.vedant.waypoint.client;

import lol.vedant.waypoint.client.gui.WaypointBrowserScreen;
import lol.vedant.waypoint.config.WaypointSettings;
import lol.vedant.waypoint.network.OpenWaypointsPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class WaypointClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Path settingsFile = FabricLoader.getInstance().getConfigDir().resolve("waypoint/settings.json");
		WaypointSettings.get().load(settingsFile);
		ClientPlayNetworking.registerGlobalReceiver(OpenWaypointsPayload.TYPE, (payload, context) ->
				context.client().execute(() -> context.client().setScreenAndShow(new WaypointBrowserScreen(payload.waypoints()))));
	}
}
