package lol.vedant.waypoint.client.gui;

import lol.vedant.waypoint.client.WaypointHud;
import lol.vedant.waypoint.config.WaypointSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class WaypointHudEditScreen extends Screen {

    private final Screen parent;
    private boolean dragging;

    public WaypointHudEditScreen(Screen parent) {
        super(Component.literal("Edit HUD Position"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int bottom = height - 30;
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> {
            WaypointSettings settings = WaypointSettings.get();
            settings.hudX = 0.5f;
            settings.hudY = 0.15f;
            settings.save();
        }).bounds(width / 2 - 105, bottom, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 + 5, bottom, 100, 20).build());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        WaypointSettings settings = WaypointSettings.get();
        double mouseX = event.x();
        double mouseY = event.y();
        int panelX = Math.round(settings.hudX * (width - WaypointHud.PANEL_WIDTH));
        int panelY = Math.round(settings.hudY * (height - WaypointHud.PANEL_HEIGHT));
        dragging = mouseX >= panelX && mouseX <= panelX + WaypointHud.PANEL_WIDTH
                && mouseY >= panelY && mouseY <= panelY + WaypointHud.PANEL_HEIGHT;
        return dragging || super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (!dragging) {
            return super.mouseDragged(event, dragX, dragY);
        }
        WaypointSettings settings = WaypointSettings.get();
        settings.hudX = (float) Mth.clamp((event.x() - WaypointHud.PANEL_WIDTH / 2.0) / (width - WaypointHud.PANEL_WIDTH), 0.0, 1.0);
        settings.hudY = (float) Mth.clamp((event.y() - WaypointHud.PANEL_HEIGHT / 2.0) / (height - WaypointHud.PANEL_HEIGHT), 0.0, 1.0);
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        extractor.fill(0, 0, width, height, 0xA0000000);
        super.extractRenderState(extractor, mouseX, mouseY, delta);

        WaypointSettings settings = WaypointSettings.get();
        WaypointHud.drawPanel(extractor, "Sample Waypoint", "minecraft:overworld", 1000, 64, 1000, settings.hudX, settings.hudY, true);
        extractor.centeredText(font, title.getString(), width / 2, 12, 0xFFFFFF);
        extractor.centeredText(font, "Drag the panel anywhere on screen", width / 2, height - 52, 0xAAAAAA);
    }

    @Override
    public void onClose() {
        WaypointSettings.get().save();
        minecraft.setScreenAndShow(parent);
    }
}
