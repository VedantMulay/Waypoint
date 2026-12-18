package lol.vedant.waypoint.client.gui;

import lol.vedant.waypoint.config.WaypointSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WaypointConfigScreen extends Screen {

    private static final int WIDTH = 240;
    private static final int ROW = 24;

    private final Screen parent;

    public WaypointConfigScreen(Screen parent) {
        super(Component.literal("Waypoint Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        WaypointSettings settings = WaypointSettings.get();
        int left = (width - WIDTH) / 2;
        int top = Math.max(40, (height - 140) / 2);

        addRenderableWidget(CycleButton.onOffBuilder(settings.hud)
                .create(left, top, WIDTH, 20, Component.literal("Navigation HUD"), (button, value) -> settings.hud = value));
        addRenderableWidget(CycleButton.onOffBuilder(settings.actionBar)
                .create(left, top + ROW, WIDTH, 20, Component.literal("Server Action Bar"), (button, value) -> settings.actionBar = value));
        addRenderableWidget(CycleButton.onOffBuilder(settings.beam)
                .create(left, top + ROW * 2, WIDTH, 20, Component.literal("Destination Beam"), (button, value) -> settings.beam = value));

        Button distanceButton = Button.builder(Component.literal("Arrival distance: " + settings.arrivalDistance + "m"), button -> {
            settings.cycleArrivalDistance();
            button.setMessage(Component.literal("Arrival distance: " + settings.arrivalDistance + "m"));
        }).bounds(left, top + ROW * 3, WIDTH, 20).build();
        addRenderableWidget(distanceButton);

        addRenderableWidget(Button.builder(Component.literal("Edit HUD Position"), button ->
                        minecraft.setScreenAndShow(new WaypointHudEditScreen(this)))
                .bounds(left, top + ROW * 4, WIDTH, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(left, top + ROW * 5 + 10, WIDTH, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);
        extractor.centeredText(font, title.getString(), width / 2, 15, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        WaypointSettings.get().save();
        minecraft.setScreenAndShow(parent);
    }
}
