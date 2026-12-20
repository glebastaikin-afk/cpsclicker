package com.cpsclicker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Настройки мода. Хранятся в config/cpsclicker.json.
 */
public final class ClickerConfig {
    public static final double MIN_CPS = 1.0;
    public static final double MAX_CPS = 30.0;
    public static final double DEFAULT_CPS = 10.0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ClickerConfig instance;

    /** Не сохраняется в файл: после запуска игры автокликер всегда выключен. */
    public transient boolean enabled = false;

    public double cps = DEFAULT_CPS;
    public boolean clickLeft = true;
    public boolean clickRight = false;

    private ClickerConfig() {}

    public static ClickerConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("cpsclicker.json");
    }

    private static ClickerConfig load() {
        Path p = path();
        if (Files.exists(p)) {
            try {
                ClickerConfig cfg = GSON.fromJson(Files.readString(p), ClickerConfig.class);
                if (cfg != null) {
                    cfg.setCps(cfg.cps);
                    return cfg;
                }
            } catch (Exception e) {
                System.err.println("[CPS Clicker] Не удалось прочитать конфиг, используются значения по умолчанию: " + e);
            }
        }
        ClickerConfig cfg = new ClickerConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[CPS Clicker] Не удалось сохранить конфиг: " + e);
        }
    }

    /** Ограничивает значение диапазоном и округляет до 0.1. */
    public void setCps(double value) {
        double clamped = Math.max(MIN_CPS, Math.min(MAX_CPS, value));
        this.cps = Math.round(clamped * 10.0) / 10.0;
    }

    public static String format(double cps) {
        return String.format(Locale.ROOT, "%.1f", cps);
    }
}
