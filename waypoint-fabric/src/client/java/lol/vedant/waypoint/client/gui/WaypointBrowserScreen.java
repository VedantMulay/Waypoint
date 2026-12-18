package lol.vedant.waypoint.client.gui;

import lol.vedant.waypoint.network.DeleteWaypointPayload;
import lol.vedant.waypoint.network.SelectWaypointPayload;
import lol.vedant.waypoint.network.StopNavigationPayload;
import lol.vedant.waypoint.network.WaypointData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class WaypointBrowserScreen extends Screen {

    private static final int PAGE_SIZE = 7;
    private static final int PANEL_WIDTH = 260;
    private static final int ROW_HEIGHT = 26;

    private final List<WaypointData> waypoints;
    private final int page;

    public WaypointBrowserScreen(List<WaypointData> waypoints) {
        this(waypoints, 0);
    }

    public WaypointBrowserScreen(List<WaypointData> waypoints, int page) {
        super(Component.literal("Your Waypoints"));
        this.waypoints = waypoints;
        this.page = page;
    }

    @Override
    protected void init() {
        int totalPages = Math.max(1, (int) Math.ceil((double) waypoints.size() / PAGE_SIZE));
        int left = (width - PANEL_WIDTH) / 2;
        int top = Math.max(40, height / 6);
        int rows = Math.min(PAGE_SIZE, waypoints.size() - page * PAGE_SIZE);

        for (int i = 0; i < rows; i++) {
            WaypointData data = waypoints.get(page * PAGE_SIZE + i);
            int y = top + i * ROW_HEIGHT;

            Button waypointButton = Button.builder(Component.literal(data.name()), button -> select(data))
                    .bounds(left, y, PANEL_WIDTH - 24, 20)
                    .tooltip(Tooltip.create(Component.literal(data.dimension() + " (" + data.x() + ", " + data.y() + ", " + data.z() + ")")))
                    .build();
            addRenderableWidget(waypointButton);

            addRenderableWidget(Button.builder(Component.literal("✖"), button -> delete(data))
                    .bounds(left + PANEL_WIDTH - 20, y, 20, 20)
                    .tooltip(Tooltip.create(Component.literal("Delete waypoint")))
                    .build());
        }

        int footerY = top + PAGE_SIZE * ROW_HEIGHT + 10;
        if (page > 0) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> switchPage(page - 1))
                    .bounds(left, footerY, 30, 20).build());
        }
        if (page < totalPages - 1) {
            addRenderableWidget(Button.builder(Component.literal(">"), button -> switchPage(page + 1))
                    .bounds(left + PANEL_WIDTH - 30, footerY, 30, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Stop Navigation"), button -> {
            ClientPlayNetworking.send(new StopNavigationPayload());
            onClose();
        }).bounds(left + 40, footerY, PANEL_WIDTH - 80, 20).build());
    }

    private void select(WaypointData data) {
        ClientPlayNetworking.send(new SelectWaypointPayload(data.id()));
        onClose();
    }

    private void delete(WaypointData data) {
        ClientPlayNetworking.send(new DeleteWaypointPayload(data.id()));
    }

    private void switchPage(int page) {
        minecraft.setScreenAndShow(new WaypointBrowserScreen(waypoints, page));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);
        extractor.centeredText(font, title.getString(), width / 2, 20, 0xFFFFFF);
        if (waypoints.isEmpty()) {
            extractor.centeredText(font, "No waypoints yet", width / 2, height / 2 - 20, 0xAAAAAA);
        }
    }
}
