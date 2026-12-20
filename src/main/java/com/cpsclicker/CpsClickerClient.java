package com.cpsclicker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Клиентская часть мода (Minecraft 26.2, названия классов — Mojang, без маппингов).
 */
public class CpsClickerClient implements ClientModInitializer {
    public static final String MOD_ID = "cpsclicker";

    private KeyMapping.Category category;
    private KeyMapping toggleKey;
    private KeyMapping settingsKey;
    private KeyMapping cpsUpKey;
    private KeyMapping cpsDownKey;
    private KeyMapping cpsUpFineKey;
    private KeyMapping cpsDownFineKey;

    // Накопители дробной части кликов (клиентский тик = 20 раз в секунду)
    private double accLeft;
    private double accRight;

    @Override
    public void onInitializeClient() {
        ClickerConfig.get();

        category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        toggleKey = register("key.cpsclicker.toggle", GLFW.GLFW_KEY_R);
        settingsKey = register("key.cpsclicker.settings", GLFW.GLFW_KEY_RIGHT_SHIFT);
        cpsUpKey = register("key.cpsclicker.cps_up", GLFW.GLFW_KEY_PAGE_UP);
        cpsDownKey = register("key.cpsclicker.cps_down", GLFW.GLFW_KEY_PAGE_DOWN);
        cpsUpFineKey = register("key.cpsclicker.cps_up_fine", GLFW.GLFW_KEY_HOME);
        cpsDownFineKey = register("key.cpsclicker.cps_down_fine", GLFW.GLFW_KEY_END);

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "status"),
                this::extractHud);
    }

    private KeyMapping register(String name, int key) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping(name, InputConstants.Type.KEYSYM, key, category));
    }

    private void onTick(Minecraft client) {
        ClickerConfig cfg = ClickerConfig.get();

        while (toggleKey.consumeClick()) {
            cfg.enabled = !cfg.enabled;
            accLeft = 0;
            accRight = 0;
            message(client, cfg.enabled
                    ? Component.translatable("msg.cpsclicker.enabled", ClickerConfig.format(cfg.cps))
                    : Component.translatable("msg.cpsclicker.disabled"));
        }

        while (settingsKey.consumeClick()) {
            client.gui.setScreen(new ClickerScreen(null));
        }

        while (cpsUpKey.consumeClick()) {
            changeCps(client, cfg, 1.0);
        }
        while (cpsDownKey.consumeClick()) {
            changeCps(client, cfg, -1.0);
        }
        while (cpsUpFineKey.consumeClick()) {
            changeCps(client, cfg, 0.1);
        }
        while (cpsDownFineKey.consumeClick()) {
            changeCps(client, cfg, -0.1);
        }

        if (!cfg.enabled || client.player == null || client.level == null || client.gui.screen() != null) {
            accLeft = 0;
            accRight = 0;
            return;
        }

        double perTick = cfg.cps / 20.0;

        // Левая кнопка: кликаем, пока физически зажата ЛКМ
        if (cfg.clickLeft && client.options.keyAttack.isDown()) {
            accLeft += perTick;
            int n = (int) accLeft;
            accLeft -= n;
            press(client.options.keyAttack, n);
        } else {
            accLeft = 0;
        }

        // Правая кнопка: кликаем, пока физически зажата ПКМ
        if (cfg.clickRight && client.options.keyUse.isDown()) {
            accRight += perTick;
            int n = (int) accRight;
            accRight -= n;
            press(client.options.keyUse, n);
        } else {
            accRight = 0;
        }
    }

    /** Добавляет в очередь n нажатий клавиши. Игра обработает их через consumeClick() в следующем тике. */
    private static void press(KeyMapping mapping, int times) {
        for (int i = 0; i < times; i++) {
            KeyMapping.click(KeyMappingHelper.getBoundKeyOf(mapping));
        }
    }

    private static void changeCps(Minecraft client, ClickerConfig cfg, double delta) {
        cfg.setCps(cfg.cps + delta);
        cfg.save();
        message(client, Component.translatable("msg.cpsclicker.cps", ClickerConfig.format(cfg.cps)));
    }

    private static void message(Minecraft client, Component text) {
        if (client.player != null) {
            client.player.sendOverlayMessage(text);
        }
    }

    private void extractHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        ClickerConfig cfg = ClickerConfig.get();
        if (!cfg.enabled) return;

        Minecraft mc = Minecraft.getInstance();
        Component status = Component.translatable("hud.cpsclicker.status", ClickerConfig.format(cfg.cps));
        graphics.text(mc.font, status, 4, 4, 0xFF55FF55, true);
    }
}
