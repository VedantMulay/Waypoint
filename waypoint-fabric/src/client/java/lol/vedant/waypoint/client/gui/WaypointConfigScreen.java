package lol.vedant.waypoint.client.gui;

import lol.vedant.waypoint.config.WaypointSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WaypointConfigScreen extends Screen {

    private static final int WIDTH = 240;

    private final Screen parent;

    public WaypointConfigScreen(Screen parent) {
        super(Component.literal("Waypoint Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        WaypointSettings settings = WaypointSettings.get();
        int left = (width - WIDTH) / 2;
        int top = Math.max(40, height / 4);

        addRenderableWidget(CycleButton.onOffBuilder(settings.hud)
                .create(left, top, WIDTH, 20, Component.literal("Navigation HUD"), (button, value) -> settings.hud = value));
        addRenderableWidget(CycleButton.onOffBuilder(settings.beam)
                .create(left, top + 26, WIDTH, 20, Component.literal("Destination Beam"), (button, value) -> settings.beam = value));
        addRenderableWidget(CycleButton.onOffBuilder(settings.trail)
                .create(left, top + 52, WIDTH, 20, Component.literal("Direction Trail"), (button, value) -> settings.trail = value));

        Button distanceButton = Button.builder(Component.literal("Arrival distance: " + settings.arrivalDistance + "m"), button -> {
            settings.cycleArrivalDistance();
            button.setMessage(Component.literal("Arrival distance: " + settings.arrivalDistance + "m"));
        }).bounds(left, top + 78, WIDTH, 20).build();
        addRenderableWidget(distanceButton);

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left, top + 104, WIDTH, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);
        extractor.centeredText(font, title.getString(), width / 2, Math.max(20, height / 4 - 20), 0xFFFFFF);
    }

    @Override
    public void onClose() {
        WaypointSettings.get().save();
        minecraft.setScreenAndShow(parent);
    }
}
