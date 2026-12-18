package lol.vedant.waypoint.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.file.Files;
import java.nio.file.Path;

public class WaypointSettings {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean hud = true;
    public boolean actionBar = true;
    public boolean beam = true;
    public int arrivalDistance = 3;
    public float hudX = 0.01f;
    public float hudY = 0.01f;

    private static WaypointSettings instance;
    private Path file;

    public static WaypointSettings get() {
        if (instance == null) {
            instance = new WaypointSettings();
        }
        return instance;
    }

    public void load(Path file) {
        this.file = file;
        try {
            if (Files.exists(file)) {
                WaypointSettings loaded = GSON.fromJson(Files.readString(file), WaypointSettings.class);
                if (loaded != null) {
                    hud = loaded.hud;
                    actionBar = loaded.actionBar;
                    beam = loaded.beam;
                    arrivalDistance = loaded.arrivalDistance;
                    hudX = loaded.hudX;
                    hudY = loaded.hudY;
                }
            } else {
                save();
            }
        } catch (Exception e) {
            System.err.println("Could not load Waypoint settings, using defaults: " + e.getMessage());
        }
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(this));
        } catch (Exception e) {
            System.err.println("Could not save Waypoint settings: " + e.getMessage());
        }
    }

    public void cycleArrivalDistance() {
        int[] options = {1, 3, 5, 10};
        int index = 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i] == arrivalDistance) {
                index = i;
                break;
            }
        }
        arrivalDistance = options[(index + 1) % options.length];
        save();
    }
}
