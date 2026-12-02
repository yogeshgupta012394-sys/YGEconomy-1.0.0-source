package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Items;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads shop.yml into memory. */
public final class ShopManager {

    public static final class ShopItem {
        public final Material material;
        public final double buy;
        public final double sell;
        public final int amount;

        public ShopItem(Material material, double buy, double sell, int amount) {
            this.material = material;
            this.buy = buy;
            this.sell = sell;
            this.amount = Math.max(1, amount);
        }
    }

    public static final class Category {
        public final String id;
        public final String name;
        public final Material icon;
        public final Map<Material, ShopItem> items = new LinkedHashMap<>();

        public Category(String id, String name, Material icon) {
            this.id = id;
            this.name = name;
            this.icon = icon;
        }
    }

    private final YGEconomyPlugin plugin;
    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final File file;
    private double sellMultiplier;

    public ShopManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "shop.yml");
        this.sellMultiplier = plugin.config().getDouble("shop.sell-multiplier", 0.5);
    }

    public void load() {
        categories.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("categories");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection cat = root.getConfigurationSection(id);
            if (cat == null) {
                continue;
            }
            Category category = new Category(
                    id,
                    cat.getString("name", id),
                    Items.material(cat.getString("icon"), Material.CHEST));
            ConfigurationSection items = cat.getConfigurationSection("items");
            if (items != null) {
                for (String matName : items.getKeys(false)) {
                    Material material = Items.material(matName, null);
                    if (material == null) {
                        plugin.getLogger().warning("[YGEconomy] Unknown material in shop.yml: " + matName);
                        continue;
                    }
                    ConfigurationSection item = items.getConfigurationSection(matName);
                    if (item == null) {
                        continue;
                    }
                    category.items.put(material, new ShopItem(
                            material,
                            item.getDouble("buy", 0),
                            item.getDouble("sell", 0),
                            item.getInt("amount", 1)));
                }
            }
            categories.put(id.toLowerCase(), category);
        }
        plugin.getLogger().info("[YGEconomy] Loaded " + categories.size() + " shop categories.");
    }

    public void save() {
        // shop.yml is user-edited; nothing to persist.
    }

    public Map<String, Category> categories() {
        return categories;
    }

    public Category category(String id) {
        return categories.get(id.toLowerCase());
    }

    public double sellMultiplier() {
        return sellMultiplier;
    }

    public double sellPrice(ShopItem item) {
        return Math.max(0, item.sell * sellMultiplier);
    }

    public ShopItem findSellable(Material material) {
        for (Category category : categories.values()) {
            ShopItem item = category.items.get(material);
            if (item != null && item.sell > 0) {
                return item;
            }
        }
        return null;
    }

    public List<ShopItem> allItems() {
        List<ShopItem> out = new ArrayList<>();
        for (Category category : categories.values()) {
            out.addAll(category.items.values());
        }
        return out;
    }
}
