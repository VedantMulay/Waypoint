package lol.vedant.waypoint.client;

import lol.vedant.waypoint.client.gui.WaypointBrowserScreen;
import lol.vedant.waypoint.network.OpenWaypointsPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class WaypointClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(OpenWaypointsPayload.TYPE, (payload, context) ->
				context.client().execute(() -> context.client().setScreenAndShow(new WaypointBrowserScreen(payload.waypoints()))));
	}
}
