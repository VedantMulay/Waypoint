package lol.vedant.waypoint.client;

import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.config.WaypointSettings;
import lol.vedant.waypoint.network.WaypointData;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.List;

public final class WaypointHud {

    public static final int PANEL_WIDTH = 130;
    public static final int PANEL_HEIGHT = 36;

    private static final List<String> DIRECTIONS = List.of("↑", "↗", "→", "↘", "↓", "↙", "←", "↖");

    private static WaypointData active;

    private WaypointHud() {
    }

    public static WaypointData getActive() {
        return active;
    }

    public static void setActive(WaypointData waypoint) {
        active = waypoint;
    }

    public static void register() {
        HudElementRegistry.addLast(Waypoint.id("waypoint_hud"), WaypointHud::extract);
    }

    private static void extract(GuiGraphicsExtractor extractor, DeltaTracker delta) {
        WaypointSettings settings = WaypointSettings.get();
        if (active == null || !settings.hud) {
            return;
        }
        drawPanel(extractor, active.name(), active.dimension(), active.x(), active.y(), active.z(), settings.hudX, settings.hudY);
    }

    public static void drawPanel(GuiGraphicsExtractor extractor, String name, String dimension, double x, double y, double z, float normX, float normY) {
        Minecraft minecraft = Minecraft.getInstance();
        int screenX = Math.round(normX * (extractor.guiWidth() - PANEL_WIDTH));
        int screenY = Math.round(normY * (extractor.guiHeight() - PANEL_HEIGHT));

        extractor.fill(screenX, screenY, screenX + PANEL_WIDTH, screenY + PANEL_HEIGHT, 0x98000000);
        extractor.fill(screenX, screenY, screenX + PANEL_WIDTH, screenY + 1, 0xFFCC66);
        extractor.fill(screenX, screenY + PANEL_HEIGHT - 1, screenX + PANEL_WIDTH, screenY + PANEL_HEIGHT, 0xFFCC66);

        extractor.text(minecraft.font, name, screenX + 6, screenY + 5, 0x55FF55);

        Entity camera = minecraft.getCameraEntity();
        if (camera == null) {
            return;
        }
        boolean sameDimension = camera.level().dimension().identifier().toString().equals(dimension);
        if (!sameDimension) {
            extractor.text(minecraft.font, "Different dimension", screenX + 6, screenY + 20, 0xFFAA00);
            return;
        }

        double dx = x - camera.getX();
        double dy = y - camera.getY();
        double dz = z - camera.getZ();
        int distance = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);

        float yawToTarget = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float relative = Mth.wrapDegrees(yawToTarget - camera.getYRot());
        String direction = DIRECTIONS.get(Math.round(((relative % 360) + 360) % 360 / 45.0f) % 8);
        String height = dy > 2 ? " ▲" : dy < -2 ? " ▼" : "";

        extractor.text(minecraft.font, distance + "m " + direction + height, screenX + 6, screenY + 20, 0xFFFF55);
    }
}
