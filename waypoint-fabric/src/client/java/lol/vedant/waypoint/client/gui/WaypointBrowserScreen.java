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
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

public class WaypointBrowserScreen extends Screen {

    private static final int ROW_HEIGHT = 26;
    private static final int MAX_PAGE_SIZE = 8;
    private static final int MAX_PANEL_WIDTH = 300;

    private final List<WaypointData> waypoints;
    private final int page;
    private int pageSize;
    private int panelWidth;
    private int left;
    private int top;

    public WaypointBrowserScreen(List<WaypointData> waypoints) {
        this(waypoints, 0);
    }

    public WaypointBrowserScreen(List<WaypointData> waypoints, int page) {
        super(Component.literal("Your Waypoints"));
        this.waypoints = waypoints;
        this.page = page;
    }

    private int totalPages() {
        return Math.max(1, (int) Math.ceil((double) waypoints.size() / pageSize));
    }

    @Override
    protected void init() {
        // Adapt to any window size: fewer rows on short screens, narrower panel on tiny windows.
        pageSize = Math.max(1, Math.min(MAX_PAGE_SIZE, (height - 150) / ROW_HEIGHT));
        panelWidth = Math.min(MAX_PANEL_WIDTH, width - 60);
        left = (width - panelWidth) / 2;
        int panelHeight = pageSize * ROW_HEIGHT + 66;
        top = Math.max(40, (height - panelHeight) / 2);

        int rows = Math.min(pageSize, waypoints.size() - page * pageSize);
        for (int i = 0; i < rows; i++) {
            WaypointData data = waypoints.get(page * pageSize + i);
            int y = top + i * ROW_HEIGHT;
            String label = data.global() ? data.name() + " ✦" : data.name();

            Button rowButton = Button.builder(Component.literal(label).withStyle(data.global() ? ChatFormatting.AQUA : ChatFormatting.WHITE), button -> select(data))
                    .bounds(left, y, data.global() ? panelWidth : panelWidth - 24, 20)
                    .tooltip(Tooltip.create(Component.literal(
                            (data.global() ? "Global waypoint — " : "") + data.dimension() + " (" + data.x() + ", " + data.y() + ", " + data.z() + ")")))
                    .build();
            addRenderableWidget(rowButton);

            if (!data.global()) {
                addRenderableWidget(Button.builder(Component.literal("✖"), button -> delete(data))
                        .bounds(left + panelWidth - 20, y, 20, 20)
                        .tooltip(Tooltip.create(Component.literal("Delete waypoint")))
                        .build());
            }
        }

        addRenderableWidget(Button.builder(Component.literal("✕"), button -> onClose())
                .bounds(left + panelWidth - 20, top - 28, 20, 20)
                .tooltip(Tooltip.create(Component.literal("Close")))
                .build());

        int footerY = top + pageSize * ROW_HEIGHT + 10;
        if (page > 0) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> switchPage(page - 1))
                    .bounds(left, footerY, 30, 20).build());
        }
        if (page < totalPages() - 1) {
            addRenderableWidget(Button.builder(Component.literal(">"), button -> switchPage(page + 1))
                    .bounds(left + panelWidth - 30, footerY, 30, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Stop Navigation"), button -> {
            ClientPlayNetworking.send(new StopNavigationPayload());
            onClose();
        }).bounds(left + 40, footerY, panelWidth - 80, 20).build());
    }

    private void select(WaypointData data) {
        ClientPlayNetworking.send(new SelectWaypointPayload(data.id()));
        onClose();
    }

    private void delete(WaypointData data) {
        ClientPlayNetworking.send(new DeleteWaypointPayload(data.id(), data.global()));
    }

    private void switchPage(int page) {
        minecraft.setScreenAndShow(new WaypointBrowserScreen(waypoints, page));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        int footerY = top + pageSize * ROW_HEIGHT + 10;
        extractor.fill(left - 10, top - 36, left + panelWidth + 10, footerY + 30, 0xB0000000);
        super.extractRenderState(extractor, mouseX, mouseY, delta);

        extractor.centeredText(font, title.getString() + " (" + (page + 1) + "/" + totalPages() + ")", width / 2, top - 30, 0xFFCC66);
        if (waypoints.isEmpty()) {
            extractor.centeredText(font, "No waypoints yet", width / 2, height / 2 - 20, 0xAAAAAA);
        }
    }
}
