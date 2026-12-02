package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import com.yg.economy.util.Items;
import com.yg.economy.util.Items;
import com.yg.economy.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Crate system with weighted rewards. */
public final class CrateManager {

    public static final class Reward {
        public final String type;
        public final double amount;
        public final Material material;
        public final String command;
        public final double chance;
        public final String display;

        public Reward(String type, double amount, Material material, String command, double chance, String display) {
            this.type = type;
            this.amount = amount;
            this.material = material;
            this.command = command;
            this.chance = chance;
            this.display = display;
        }
    }

    public static final class Crate {
        public final String id;
        public final String name;
        public final Material icon;
        public final List<Reward> rewards = new ArrayList<>();

        public Crate(String id, String name, Material icon) {
            this.id = id;
            this.name = name;
            this.icon = icon;
        }
    }

    private final YGEconomyPlugin plugin;
    private final Map<String, Crate> crates = new LinkedHashMap<>();
    private final File file;

    public CrateManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "crates.yml");
    }

    public void load() {
        crates.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("crates");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(id);
            if (s == null) {
                continue;
            }
            Crate crate = new Crate(
                    id.toLowerCase(),
                    s.getString("name", id),
                    Items.material(s.getString("icon"), Material.CHEST));
            List<Map<?, ?>> list = s.getMapList("rewards");
            for (Map<?, ?> map : list) {
                Object typeRaw = map.get("type");
                String type = (typeRaw == null ? "MONEY" : String.valueOf(typeRaw)).toUpperCase();
                double amount = toDouble(map.get("amount"));
                Object matRaw = map.get("material");
                Material material = Items.material(matRaw == null ? "" : String.valueOf(matRaw), null);
                Object cmdRaw = map.get("command");
                String command = cmdRaw == null ? "" : String.valueOf(cmdRaw);
                double chance = toDouble(map.get("chance"));
                if (!Double.isFinite(chance) || chance <= 0) {
                    continue;
                }
                Object dispRaw = map.get("display");
                String display = dispRaw == null ? type : String.valueOf(dispRaw);
                crate.rewards.add(new Reward(type, amount, material, command, Math.max(0.01, chance), display));
            }
            crates.put(crate.id, crate);
        }
        plugin.getLogger().info("[YGEconomy] Loaded " + crates.size() + " crate(s).");
    }

    private static double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }

    public Map<String, Crate> crates() {
        return crates;
    }

    public Crate crate(String id) {
        return id == null ? null : crates.get(id.toLowerCase());
    }

    public Reward roll(Crate crate) {
        if (crate == null || crate.rewards.isEmpty()) {
            return null;
        }
        double total = 0;
        for (Reward reward : crate.rewards) {
            total += reward.chance;
        }
        double pick = ThreadLocalRandom.current().nextDouble(total);
        double cursor = 0;
        for (Reward reward : crate.rewards) {
            cursor += reward.chance;
            if (pick <= cursor) {
                return reward;
            }
        }
        return crate.rewards.get(crate.rewards.size() - 1);
    }

    /** Opens a crate for the player, consuming one key. */
    public boolean open(Player player, Crate crate) {
        if (crate == null) {
            plugin.msg(player, "&cUnknown crate.");
            return false;
        }
        if (!plugin.economy().account(player).takeKey(crate.id)) {
            plugin.msg(player, "&cYou need a &e" + Text.strip(crate.name) + " &ckey to open this.");
            return false;
        }
        Reward reward = roll(crate);
        if (reward == null) {
            plugin.economy().account(player).addKeys(crate.id, 1);
            plugin.msg(player, "&cThis crate has no rewards configured.");
            return false;
        }
        give(player, reward);
        plugin.msg(player, "&aYou opened " + crate.name + " &aand won " + Text.c(reward.display) + "&a!");
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!online.equals(player)) {
                plugin.msg(online, "&7" + player.getName() + " &7opened " + crate.name
                        + " &7and won " + Text.c(reward.display) + "&7!");
            }
        }
        return true;
    }

    public void give(Player player, Reward reward) {
        switch (reward.type) {
            case "MONEY" -> plugin.economy().deposit(player.getUniqueId(), reward.amount);
            case "ITEM" -> {
                Material material = reward.material == null ? Material.STONE : reward.material;
                int amount = Math.max(1, (int) reward.amount);
                ItemStack stack = new ItemStack(material, amount);
                Items.give(player, stack);
            }
            case "COMMAND" -> {
                String command = reward.command.replace("%player%", player.getName());
                Bukkit.getScheduler().runTask(plugin, () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
            }
            default -> plugin.getLogger().warning("[YGEconomy] Unknown crate reward type: " + reward.type);
        }
    }

    public String summary(Crate crate) {
        StringBuilder builder = new StringBuilder();
        for (Reward reward : crate.rewards) {
            if (builder.length() > 0) {
                builder.append("&7, ");
            }
            builder.append(Text.c(reward.display));
        }
        return builder.toString();
    }

    public String money(double amount) {
        return Fmt.money(amount);
    }
}
