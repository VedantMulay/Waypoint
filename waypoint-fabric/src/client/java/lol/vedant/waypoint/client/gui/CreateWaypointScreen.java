package lol.vedant.waypoint.client.gui;

import lol.vedant.waypoint.network.CreateWaypointPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CreateWaypointScreen extends Screen {

    private static final int WIDTH = 240;

    private final Screen parent;
    private EditBox nameBox;
    private CycleButton<Boolean> globalButton;

    public CreateWaypointScreen(Screen parent) {
        super(Component.literal("Create Waypoint"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = Math.max(50, (height - 120) / 2);

        nameBox = new EditBox(font, left, top + 20, WIDTH, 20, Component.literal("Name"));
        nameBox.setMaxLength(32);
        nameBox.setHint(Component.literal("Waypoint name"));
        setInitialFocus(nameBox);
        addRenderableWidget(nameBox);

        globalButton = CycleButton.onOffBuilder(false)
                .create(left, top + 46, WIDTH, 20, Component.literal("Global (operators)"), (button, value) -> {});
        addRenderableWidget(globalButton);

        addRenderableWidget(Button.builder(Component.literal("Create"), button -> {
            if (!nameBox.getValue().isBlank()) {
                ClientPlayNetworking.send(new CreateWaypointPayload(nameBox.getValue().trim(), globalButton.getValue()));
                onClose();
            }
        }).bounds(left, top + 72, WIDTH, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
                .bounds(left, top + 98, WIDTH, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        super.extractRenderState(extractor, mouseX, mouseY, delta);
        extractor.centeredText(font, title.getString(), width / 2, 15, 0xFFCC66);
        int left = (width - WIDTH) / 2;
        extractor.text(font, "Created at your current position", left, Math.max(50, (height - 120) / 2) + 4, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }
}
