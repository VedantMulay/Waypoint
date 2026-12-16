package lol.vedant.waypoint;

import net.fabricmc.api.ModInitializer;

import lol.vedant.waypoint.storage.Database;
import lol.vedant.waypoint.storage.FabricStorage;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Waypoint implements ModInitializer {
	public static final String MOD_ID = "waypoint-fabric";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static Database database;

	public static Database getDatabase() {
		if (database == null) {
			throw new IllegalStateException("Database accessed before the server started");
		}
		return database;
	}

	@Override
	public void onInitialize() {
		// There is no world loaded at mod-init time, so the db is opened when the
		// server (integrated or dedicated) starts. This single hook covers both.
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			database = FabricStorage.create(server);
			database.init();
			LOGGER.info("Waypoint database initialized");
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			if (database != null) {
				database.close();
				database = null;
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
