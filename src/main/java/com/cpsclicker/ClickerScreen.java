package com.cpsclicker;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Экран настроек: ползунок CPS (шаг 0.1) и выбор кнопок мыши.
 */
public class ClickerScreen extends Screen {
    private final Screen parent;
    private final ClickerConfig cfg = ClickerConfig.get();

    private Button leftButton;
    private Button rightButton;

    public ClickerScreen(Screen parent) {
        super(Component.translatable("gui.cpsclicker.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 40;

        this.addRenderableWidget(new CpsSlider(x, y, 200, 20));

        this.leftButton = this.addRenderableWidget(
                Button.builder(leftText(), b -> {
                    cfg.clickLeft = !cfg.clickLeft;
                    this.leftButton.setMessage(leftText());
                }).bounds(x, y + 24, 200, 20).build());

        this.rightButton = this.addRenderableWidget(
                Button.builder(rightText(), b -> {
                    cfg.clickRight = !cfg.clickRight;
                    this.rightButton.setMessage(rightText());
                }).bounds(x, y + 48, 200, 20).build());

        this.addRenderableWidget(
                Button.builder(Component.translatable("gui.cpsclicker.done"), b -> this.onClose())
                        .bounds(x, y + 80, 200, 20).build());
    }

    private Component leftText() {
        return Component.translatable("gui.cpsclicker.left", onOff(cfg.clickLeft));
    }

    private Component rightText() {
        return Component.translatable("gui.cpsclicker.right", onOff(cfg.clickRight));
    }

    private static Component onOff(boolean value) {
        return Component.translatable(value ? "gui.cpsclicker.on" : "gui.cpsclicker.off");
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public void removed() {
        cfg.save();
    }

    private static final class CpsSlider extends AbstractSliderButton {
        CpsSlider(int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty(), toSlider(ClickerConfig.get().cps));
            updateMessage();
        }

        private static double toSlider(double cps) {
            return (cps - ClickerConfig.MIN_CPS) / (ClickerConfig.MAX_CPS - ClickerConfig.MIN_CPS);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("gui.cpsclicker.cps",
                    ClickerConfig.format(ClickerConfig.get().cps)));
        }

        @Override
        protected void applyValue() {
            double raw = ClickerConfig.MIN_CPS + this.value * (ClickerConfig.MAX_CPS - ClickerConfig.MIN_CPS);
            ClickerConfig.get().setCps(raw);
            // «прилипаем» к шагу 0.1
            this.value = toSlider(ClickerConfig.get().cps);
        }
    }
}
