package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.model.Account;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Core balance storage and operations. */
public final class EconomyManager {

    private final YGEconomyPlugin plugin;
    private final Map<UUID, Account> accounts = new ConcurrentHashMap<>();
    private final File file;
    private double startingBalance;
    private double maxBalance;

    public EconomyManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/accounts.yml");
        reloadSettings();
    }

    public void reloadSettings() {
        this.startingBalance = plugin.config().getDouble("currency.starting-balance", 1000.0);
        this.maxBalance = plugin.config().getDouble("currency.max-balance", 1_000_000_000_000.0);
    }

    public void load() {
        accounts.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = yaml.getConfigurationSection("players");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            ConfigurationSection p = section.getConfigurationSection(key);
            if (p == null) {
                continue;
            }
            Account account = new Account(uuid, p.getString("name", ""), p.getDouble("balance", startingBalance));
            account.bank(p.getDouble("bank", 0.0));
            account.job(p.getString("job", ""));
            account.dailyLast(p.getLong("daily-last", 0L));
            ConfigurationSection keys = p.getConfigurationSection("keys");
            if (keys != null) {
                for (String crate : keys.getKeys(false)) {
                    account.keys().put(crate.toLowerCase(), keys.getInt(crate, 0));
                }
            }
            ConfigurationSection earnings = p.getConfigurationSection("job-earnings");
            if (earnings != null) {
                for (String job : earnings.getKeys(false)) {
                    account.jobEarnings().put(job, earnings.getDouble(job, 0.0));
                }
            }
            account.clean();
            accounts.put(uuid, account);
        }
        plugin.getLogger().info("[YGEconomy] Loaded " + accounts.size() + " account(s).");
    }

    public void save() {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            plugin.getLogger().warning("[YGEconomy] Could not create data folder.");
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (Account account : accounts.values()) {
            String base = "players." + account.uuid();
            yaml.set(base + ".name", account.name());
            yaml.set(base + ".balance", account.balance());
            yaml.set(base + ".bank", account.bank());
            yaml.set(base + ".job", account.job());
            yaml.set(base + ".daily-last", account.dailyLast());
            for (Map.Entry<String, Integer> entry : account.keys().entrySet()) {
                yaml.set(base + ".keys." + entry.getKey(), entry.getValue());
            }
            for (Map.Entry<String, Double> entry : account.jobEarnings().entrySet()) {
                yaml.set(base + ".job-earnings." + entry.getKey(), entry.getValue());
            }
            account.clean();
        }
        try {
            yaml.save(file);
        } catch (Exception e) {
            plugin.getLogger().warning("[YGEconomy] Failed to save accounts: " + e.getMessage());
        }
    }

    public Account account(UUID uuid) {
        return accounts.computeIfAbsent(uuid, id -> {
            OfflinePlayer offline = Bukkit.getOfflinePlayer(id);
            String name = offline.getName() == null ? "" : offline.getName();
            Account account = new Account(id, name, startingBalance);
            account.clean();
            return account;
        });
    }

    public Account account(OfflinePlayer player) {
        Account account = account(player.getUniqueId());
        if (player.getName() != null) {
            account.name(player.getName());
        }
        return account;
    }

    public double balance(UUID uuid) {
        return account(uuid).balance();
    }

    public boolean has(UUID uuid, double amount) {
        return account(uuid).balance() >= amount - 1e-9;
    }

    public synchronized boolean withdraw(UUID uuid, double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            return false;
        }
        Account account = account(uuid);
        if (account.balance() < amount - 1e-9) {
            return false;
        }
        account.balance(Math.max(0, account.balance() - amount));
        return true;
    }

    public synchronized boolean deposit(UUID uuid, double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            return false;
        }
        Account account = account(uuid);
        account.balance(Math.min(maxBalance, account.balance() + amount));
        return true;
    }

    public synchronized void set(UUID uuid, double amount) {
        if (!Double.isFinite(amount)) {
            return;
        }
        account(uuid).balance(Math.max(0, Math.min(maxBalance, amount)));
    }

    public double maxBalance() {
        return maxBalance;
    }

    public double startingBalance() {
        return startingBalance;
    }

    public List<Account> top(int limit) {
        List<Account> list = new ArrayList<>(accounts.values());
        list.sort(Comparator.<Account>comparingDouble(a -> a.balance()).reversed());
        if (list.size() > limit) {
            return list.subList(0, limit);
        }
        return list;
    }

    public int totalAccounts() {
        return accounts.size();
    }

    public double totalMoney() {
        double total = 0;
        for (Account account : accounts.values()) {
            total += account.balance();
        }
        return total;
    }

    public OfflinePlayer resolve(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        for (Account account : accounts.values()) {
            if (account.name().equalsIgnoreCase(name)) {
                return Bukkit.getOfflinePlayer(account.uuid());
            }
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayerIfCached(name);
        if (offline != null) {
            return offline;
        }
        // Fallback so admins can target players who have never joined this server.
        try {
            OfflinePlayer fallback = Bukkit.getOfflinePlayer(name);
            if (fallback != null && fallback.getName() != null) {
                return fallback;
            }
        } catch (Throwable ignored) {
            // lookup unavailable (offline mode / no cache) - treat as unknown
        }
        return null;
    }
}
