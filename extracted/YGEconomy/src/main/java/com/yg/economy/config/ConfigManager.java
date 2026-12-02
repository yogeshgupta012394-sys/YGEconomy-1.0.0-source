package com.yg.economy.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Loads one editable YAML file per YGEconomy feature. */
public final class ConfigManager {
    private final JavaPlugin plugin;
    private final Map<String, FileConfiguration> files = new LinkedHashMap<>();
    private static final Map<String, String> ROOT_FILES = Map.ofEntries(
            Map.entry("currency", "currency.yml"),
            Map.entry("storage", "storage.yml"),
            Map.entry("bank", "bank.yml"),
            Map.entry("shop", "shop-settings.yml"),
            Map.entry("auction", "auction.yml"),
            Map.entry("crates", "crates-settings.yml"),
            Map.entry("jobs", "jobs.yml"),
            Map.entry("daily", "daily.yml"),
            Map.entry("messages", "messages.yml"),
            Map.entry("permissions", "permissions.yml"));

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        files.clear();
        for (String resource : ROOT_FILES.values()) {
            File target = new File(plugin.getDataFolder(), resource);
            if (!target.exists()) {
                migrateLegacySection(target, resource);
                if (!target.exists()) {
                    plugin.saveResource(resource, false);
                }
            }
            files.put(resource, YamlConfiguration.loadConfiguration(target));
        }
    }

    public void reload() {
        load();
    }

    private void migrateLegacySection(File target, String resource) {
        File legacyFile = new File(plugin.getDataFolder(), "config.yml");
        if (!legacyFile.exists()) {
            return;
        }
        String root = resource.substring(0, resource.indexOf('.'));
        FileConfiguration legacy = YamlConfiguration.loadConfiguration(legacyFile);
        ConfigurationSection section = legacy.getConfigurationSection(root);
        if (section == null) {
            return;
        }
        YamlConfiguration migrated = new YamlConfiguration();
        migrated.set(root, section);
        try {
            migrated.save(target);
            plugin.getLogger().info("[YGEconomy] Migrated " + root + " settings to " + resource + ".");
        } catch (IOException e) {
            plugin.getLogger().warning("[YGEconomy] Could not migrate " + resource + ": " + e.getMessage());
        }
    }

    private FileConfiguration file(String path) {
        int dot = path.indexOf('.');
        String root = dot < 0 ? path : path.substring(0, dot);
        String resource = ROOT_FILES.get(root);
        if (resource == null) {
            return null;
        }
        return files.get(resource);
    }

    private String localPath(String path) {
        int dot = path.indexOf('.');
        return dot < 0 ? "" : path.substring(dot + 1);
    }

    public String getString(String path, String fallback) {
        FileConfiguration config = file(path);
        return config == null ? fallback : config.getString(localPath(path), fallback);
    }

    public boolean getBoolean(String path, boolean fallback) {
        FileConfiguration config = file(path);
        return config == null ? fallback : config.getBoolean(localPath(path), fallback);
    }

    public double getDouble(String path, double fallback) {
        FileConfiguration config = file(path);
        return config == null ? fallback : config.getDouble(localPath(path), fallback);
    }

    public long getLong(String path, long fallback) {
        FileConfiguration config = file(path);
        return config == null ? fallback : config.getLong(localPath(path), fallback);
    }

    public int getInt(String path, int fallback) {
        FileConfiguration config = file(path);
        return config == null ? fallback : config.getInt(localPath(path), fallback);
    }
}
