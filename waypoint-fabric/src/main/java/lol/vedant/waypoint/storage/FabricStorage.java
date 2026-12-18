package lol.vedant.waypoint.storage;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;

public final class FabricStorage {

    private FabricStorage() {
    }

    /**
     * Singleplayer: the db lives inside the save so it travels with the world.
     * Dedicated server: one db per server instance in the config folder.
     */
    public static SQLite create(MinecraftServer server) {
        return new SQLite(dataFolder(server));
    }

    public static Path dataFolder(MinecraftServer server) {
        Path folder;
        if (server.isSingleplayer()) {
            folder = server.getWorldPath(LevelResource.ROOT).resolve("waypoint");
        } else {
            folder = FabricLoader.getInstance().getConfigDir().resolve("waypoint");
        }
        return folder;
    }
}
