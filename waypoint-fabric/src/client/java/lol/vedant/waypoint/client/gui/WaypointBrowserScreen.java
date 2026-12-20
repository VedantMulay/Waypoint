package lol.vedant.waypoint.client.gui;

import lol.vedant.waypoint.network.BrowseWaypointsPayload;
import lol.vedant.waypoint.network.CreateWaypointPayload;
import lol.vedant.waypoint.network.DeleteWaypointPayload;
import lol.vedant.waypoint.network.SelectWaypointPayload;
import lol.vedant.waypoint.network.StopNavigationPayload;
import lol.vedant.waypoint.network.WaypointData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class WaypointBrowserScreen extends Screen {

    private static final int ROW_HEIGHT = 24;
    private static final int MAX_PAGE_SIZE = 8;
    private static final int MAX_PANEL_WIDTH = 300;

    private final List<WaypointData> waypoints;
    private final boolean globalMode;
    private final boolean canManageGlobals;
    private final int page;
    private int pageSize;
    private int panelWidth;
    private int left;
    private int top;
    private final List<Row> rows = new ArrayList<>();

    private record Row(WaypointData data, int x, int y, int w, int h) {
    }

    public WaypointBrowserScreen(List<WaypointData> waypoints, boolean globalMode, boolean canManageGlobals) {
        this(waypoints, globalMode, canManageGlobals, 0);
    }

    public WaypointBrowserScreen(List<WaypointData> waypoints, boolean globalMode, boolean canManageGlobals, int page) {
        super(Component.literal(globalMode ? "Global Waypoints" : "Your Waypoints"));
        this.waypoints = waypoints;
        this.globalMode = globalMode;
        this.canManageGlobals = canManageGlobals;
        this.page = page;
    }

    private int totalPages() {
        return Math.max(1, (int) Math.ceil((double) waypoints.size() / pageSize));
    }

    @Override
    protected void init() {
        rows.clear();
        pageSize = Math.max(1, Math.min(MAX_PAGE_SIZE, (height - 150) / ROW_HEIGHT));
        panelWidth = Math.min(MAX_PANEL_WIDTH, width - 60);
        left = (width - panelWidth) / 2;
        int panelHeight = pageSize * ROW_HEIGHT + 66;
        top = Math.max(40, (height - panelHeight) / 2);

        int rowCount = Math.min(pageSize, waypoints.size() - page * pageSize);
        for (int i = 0; i < rowCount; i++) {
            WaypointData data = waypoints.get(page * pageSize + i);
            rows.add(new Row(data, left, top + i * ROW_HEIGHT, panelWidth, ROW_HEIGHT - 2));
        }

        addRenderableWidget(Button.builder(Component.literal("✕"), button -> onClose())
                .bounds(left + panelWidth - 20, top - 28, 20, 20)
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
        addRenderableWidget(Button.builder(Component.literal(globalMode ? "Personal" : "Global ✦"), button ->
                        ClientPlayNetworking.send(new BrowseWaypointsPayload(!globalMode)))
                .bounds(left + 35, footerY, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("New"), button ->
                        minecraft.setScreenAndShow(new CreateWaypointScreen(this)))
                .bounds(left + 110, footerY, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Stop"), button -> {
            ClientPlayNetworking.send(new StopNavigationPayload());
            onClose();
        }).bounds(left + 165, footerY, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left + panelWidth - 80, footerY, 80, 20).build());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (super.mouseClicked(event, doubled)) {
            return true;
        }
        double mouseX = event.x();
        double mouseY = event.y();
        for (Row row : rows) {
            if (mouseX >= row.x() && mouseX <= row.x() + row.w() && mouseY >= row.y() && mouseY <= row.y() + row.h()) {
                WaypointData data = row.data();
                boolean canDelete = data.global() ? canManageGlobals : true;
                if (canDelete && mouseX >= row.x() + row.w() - 22) {
                    ClientPlayNetworking.send(new DeleteWaypointPayload(data.id(), data.global()));
                } else {
                    ClientPlayNetworking.send(new SelectWaypointPayload(data.id()));
                    onClose();
                }
                return true;
            }
        }
        return false;
    }

    private void switchPage(int page) {
        minecraft.setScreenAndShow(new WaypointBrowserScreen(waypoints, globalMode, canManageGlobals, page));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        int footerY = top + pageSize * ROW_HEIGHT + 10;
        extractor.fill(left - 10, top - 36, left + panelWidth + 10, footerY + 30, 0xB0000000);
        super.extractRenderState(extractor, mouseX, mouseY, delta);

        for (Row row : rows) {
            boolean hovered = mouseX >= row.x() && mouseX <= row.x() + row.w() && mouseY >= row.y() && mouseY <= row.y() + row.h();
            extractor.fill(row.x(), row.y(), row.x() + row.w(), row.y() + row.h(), hovered ? 0x40606060 : 0x30303030);

            WaypointData data = row.data();
            boolean canDelete = data.global() ? canManageGlobals : true;
            int nameColor = data.global() ? 0xFF55FFFF : 0xFFFFFFFF;
            String name = data.global() ? "✦ " + data.name() : data.name();
            extractor.text(font, name, row.x() + 6, row.y() + 4, nameColor);
            String coords = data.dimension() + " (" + data.x() + ", " + data.y() + ", " + data.z() + ")";
            extractor.text(font, coords, row.x() + 6, row.y() + 14, 0xFF909090);
            if (canDelete) {
                extractor.fill(row.x() + row.w() - 22, row.y() + 2, row.x() + row.w() - 21, row.y() + row.h() - 2, 0x50606060);
                extractor.text(font, "✖", row.x() + row.w() - 14, row.y() + 7, 0xFFFF6666);
            }
        }

        extractor.centeredText(font, title.getString() + " (" + (page + 1) + "/" + totalPages() + ")", width / 2, top - 30, 0xFFCC66);
        if (waypoints.isEmpty()) {
            extractor.centeredText(font, globalMode ? "No global waypoints" : "No waypoints yet", width / 2, height / 2 - 20, 0xFFAAAAAA);
        }
    }
}
