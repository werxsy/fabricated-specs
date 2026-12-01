package dev.fabricatedspecs.gui;

import dev.fabricatedspecs.config.FabricatedSpecsConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public final class FabricatedSpecsScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 230;

    private final @Nullable Screen parent;

    private EditBox fpsField;
    private EditBox minFpsField;
    private EditBox maxFpsField;
    private EditBox cpuField;
    private EditBox gpuField;
    private Button enabledButton;
    private Button dynamicButton;

    private boolean enabled;
    private boolean dynamic;

    public FabricatedSpecsScreen(@Nullable Screen parent) {
        super(Component.translatable("fabricatedspecs.title"));
        this.parent = parent;
        FabricatedSpecsConfig config = FabricatedSpecsConfig.get();
        this.enabled = config.enabled;
        this.dynamic = config.dynamic;
    }

    private int left() {
        return (width - PANEL_WIDTH) / 2;
    }

    private int top() {
        return (height - PANEL_HEIGHT) / 2;
    }

    @Override
    protected void init() {
        FabricatedSpecsConfig config = FabricatedSpecsConfig.get();
        int left = left();
        int top = top();

        enabledButton = addRenderableWidget(Button.builder(enabledText(), button -> {
            enabled = !enabled;
            button.setMessage(enabledText());
        }).bounds(left + 20, top + 32, 340, 20).build());

        dynamicButton = addRenderableWidget(Button.builder(dynamicText(), button -> toggleDynamic())
                .bounds(left + 20, top + 58, 340, 20).build());

        fpsField = new EditBox(font, left + 90, top + 86, 270, 20,
                Component.translatable("fabricatedspecs.fps"));
        fpsField.setMaxLength(6);
        fpsField.setFilter(FabricatedSpecsScreen::isDigits);
        fpsField.setValue(config.fps > 0 ? Integer.toString(config.fps) : "");
        fpsField.setHint(Component.translatable("fabricatedspecs.hint.fps"));

        minFpsField = new EditBox(font, left + 90, top + 86, 100, 20,
                Component.translatable("fabricatedspecs.fps.min"));
        minFpsField.setMaxLength(6);
        minFpsField.setFilter(FabricatedSpecsScreen::isDigits);
        minFpsField.setValue(Integer.toString(config.fpsMin));

        maxFpsField = new EditBox(font, left + 260, top + 86, 100, 20,
                Component.translatable("fabricatedspecs.fps.max"));
        maxFpsField.setMaxLength(6);
        maxFpsField.setFilter(FabricatedSpecsScreen::isDigits);
        maxFpsField.setValue(Integer.toString(config.fpsMax));

        // The FPS row shows either one static field or two dynamic fields, never both.
        if (dynamic) {
            addRenderableWidget(minFpsField);
            addRenderableWidget(maxFpsField);
        } else {
            addRenderableWidget(fpsField);
        }

        cpuField = addRenderableWidget(new EditBox(font, left + 90, top + 118, 270, 20,
                Component.translatable("fabricatedspecs.cpu")));
        cpuField.setMaxLength(256);
        cpuField.setValue(config.cpu);
        cpuField.setHint(Component.translatable("fabricatedspecs.hint.empty"));

        gpuField = addRenderableWidget(new EditBox(font, left + 90, top + 150, 270, 20,
                Component.translatable("fabricatedspecs.gpu")));
        gpuField.setMaxLength(256);
        gpuField.setValue(config.gpu);
        gpuField.setHint(Component.translatable("fabricatedspecs.hint.empty"));

        addRenderableWidget(Button.builder(Component.translatable("fabricatedspecs.save"), button -> onClose())
                .bounds(left + 70, top + 198, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("fabricatedspecs.reset"), button -> reset())
                .bounds(left + 210, top + 198, 100, 20).build());
    }

    private static boolean isDigits(String value) {
        return value.isEmpty() || value.chars().allMatch(Character::isDigit);
    }

    private Component enabledText() {
        return Component.translatable(enabled ? "fabricatedspecs.enabled.on" : "fabricatedspecs.enabled.off");
    }

    private Component dynamicText() {
        return Component.translatable(dynamic ? "fabricatedspecs.dynamic.on" : "fabricatedspecs.dynamic.off");
    }

    private void toggleDynamic() {
        captureValues();
        dynamic = !dynamic;
        FabricatedSpecsConfig.get().dynamic = dynamic;
        dynamicButton.setMessage(dynamicText());
        rebuildNextTick();
    }

    private void rebuildNextTick() {
        if (minecraft == null) {
            rebuildWidgets();
            return;
        }
        minecraft.execute(() -> {
            if (minecraft.screen == this) {
                rebuildWidgets();
            }
        });
    }

    private void reset() {
        FabricatedSpecsConfig config = FabricatedSpecsConfig.get();
        config.resetToDefaults();
        enabled = config.enabled;
        boolean modeChanged = dynamic != config.dynamic;
        dynamic = config.dynamic;

        if (modeChanged) {
            rebuildNextTick();
            return;
        }

        fpsField.setValue(config.fps > 0 ? Integer.toString(config.fps) : "");
        minFpsField.setValue(Integer.toString(config.fpsMin));
        maxFpsField.setValue(Integer.toString(config.fpsMax));
        cpuField.setValue(config.cpu);
        gpuField.setValue(config.gpu);
        enabledButton.setMessage(enabledText());
        dynamicButton.setMessage(dynamicText());
    }

    @Override
    public void onClose() {
        captureValues();
        FabricatedSpecsConfig.get().save();

        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    private void captureValues() {
        FabricatedSpecsConfig config = FabricatedSpecsConfig.get();
        config.enabled = enabled;
        config.dynamic = dynamic;
        config.fps = parsePositive(fpsField, 0);

        int min = parsePositive(minFpsField, FabricatedSpecsConfig.DEFAULT_FPS_MIN);
        int max = parsePositive(maxFpsField, FabricatedSpecsConfig.DEFAULT_FPS_MAX);
        if (min > max) {
            int swap = min;
            min = max;
            max = swap;
        }
        config.fpsMin = min;
        config.fpsMax = max;

        config.cpu = cpuField.getValue().trim();
        config.gpu = gpuField.getValue().trim();
    }

    private static int parsePositive(EditBox field, int fallback) {
        String value = field.getValue().trim();
        if (value.isEmpty()) {
            return fallback;
        }
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = left();
        int top = top();

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE0101010);

        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawCenteredString(font, getTitle(), width / 2, top + 12, 0xFFFFFFFF);
        if (dynamic) {
            graphics.drawString(font, Component.translatable("fabricatedspecs.fps.min"), left + 20, top + 92, 0xFFFFFFFF);
            graphics.drawString(font, Component.translatable("fabricatedspecs.fps.max"), left + 200, top + 92, 0xFFFFFFFF);
        } else {
            graphics.drawString(font, Component.translatable("fabricatedspecs.fps"), left + 20, top + 92, 0xFFFFFFFF);
        }
        graphics.drawString(font, Component.translatable("fabricatedspecs.cpu"), left + 20, top + 124, 0xFFFFFFFF);
        graphics.drawString(font, Component.translatable("fabricatedspecs.gpu"), left + 20, top + 156, 0xFFFFFFFF);
        graphics.drawString(font, Component.translatable("fabricatedspecs.hint"), left + 20, top + 176, 0xFF9A9A9A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
