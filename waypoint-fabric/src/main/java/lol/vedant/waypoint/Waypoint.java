package lol.vedant.waypoint;

import lol.vedant.waypoint.command.WaypointCommands;
import lol.vedant.waypoint.config.WaypointSettings;
import lol.vedant.waypoint.network.Networking;
import lol.vedant.waypoint.storage.Database;
import lol.vedant.waypoint.storage.FabricStorage;
import lol.vedant.waypoint.waypoint.FabricWaypointManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Waypoint implements ModInitializer {
	public static final String MOD_ID = "waypoint-fabric";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static Database database;
	private static FabricWaypointManager waypointManager;

	public static Database getDatabase() {
		if (database == null) {
			throw new IllegalStateException("Database accessed before the server started");
		}
		return database;
	}

	public static FabricWaypointManager getWaypointManager() {
		return waypointManager;
	}

	@Override
	public void onInitialize() {
		Networking.register();
		waypointManager = new FabricWaypointManager();

		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) -> WaypointCommands.register(dispatcher));

		// There is no world loaded at mod-init time, so the db is opened when the
		// server (integrated or dedicated) starts. This single hook covers both.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			database = FabricStorage.create(server);
			database.init();
			Networking.registerServerHandlers();
			WaypointSettings.get().load(FabricLoader.getInstance().getConfigDir().resolve("waypoint/settings.json"));
			LOGGER.info("Waypoint database initialized");
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			if (database != null) {
				database.close();
				database = null;
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> waypointManager.tick(server));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
