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
        copyEditableTree("CoinShop");
        copyEditableTree("EconomyShopGUI");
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

    private static final String[] EDITABLE_ASSETS = {
            "CoinShop/README.txt",
            "CoinShop/chatcolors.yml",
            "CoinShop/coinshop.yml",
            "CoinShop/cratekeys.yml",
            "CoinShop/namegradients.yml",
            "CoinShop/sellwands.yml",
            "CoinShop/tags.yml",
            "EconomyShopGUI/README.txt",
            "EconomyShopGUI/config.yml",
            "EconomyShopGUI/sections/Blocks.yml",
            "EconomyShopGUI/sections/Decoration.yml",
            "EconomyShopGUI/sections/Dyes.yml",
            "EconomyShopGUI/sections/Enchanting.yml",
            "EconomyShopGUI/sections/Farming.yml",
            "EconomyShopGUI/sections/Food.yml",
            "EconomyShopGUI/sections/Miscellaneous.yml",
            "EconomyShopGUI/sections/Mobs.yml",
            "EconomyShopGUI/sections/Music.yml",
            "EconomyShopGUI/sections/Ores.yml",
            "EconomyShopGUI/sections/Potions.yml",
            "EconomyShopGUI/sections/Redstone.yml",
            "EconomyShopGUI/sections/SpawnEggs.yml",
            "EconomyShopGUI/sections/Spawners.yml",
            "EconomyShopGUI/sections/Workstations.yml",
            "EconomyShopGUI/sections/Z_EverythingElse.yml",
            "EconomyShopGUI/shops/Blocks.yml",
            "EconomyShopGUI/shops/Decoration.yml",
            "EconomyShopGUI/shops/Dyes.yml",
            "EconomyShopGUI/shops/Enchanting.yml",
            "EconomyShopGUI/shops/Farming.yml",
            "EconomyShopGUI/shops/Food.yml",
            "EconomyShopGUI/shops/Miscellaneous.yml",
            "EconomyShopGUI/shops/Mobs.yml",
            "EconomyShopGUI/shops/Music.yml",
            "EconomyShopGUI/shops/Ores.yml",
            "EconomyShopGUI/shops/Potions.yml",
            "EconomyShopGUI/shops/Redstone.yml",
            "EconomyShopGUI/shops/SpawnEggs.yml",
            "EconomyShopGUI/shops/Spawners.yml",
            "EconomyShopGUI/shops/Workstations.yml",
            "EconomyShopGUI/shops/Z_EverythingElse.yml"
    };

    private void copyEditableTree(String resourceRoot) {
        for (String path : EDITABLE_ASSETS) {
            if (!path.startsWith(resourceRoot + "/")) {
                continue;
            }
            File target = new File(plugin.getDataFolder(), path);
            if (!target.exists()) {
                File parent = target.getParentFile();
                if (parent != null) {
                    parent.mkdirs();
                }
                plugin.saveResource(path, false);
            }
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
