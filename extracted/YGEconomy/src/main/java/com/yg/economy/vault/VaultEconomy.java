package com.yg.economy.vault;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.model.Account;
import com.yg.economy.util.Fmt;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Vault economy provider backed by YGEconomy. */
public final class VaultEconomy implements Economy {

    private final YGEconomyPlugin plugin;

    public VaultEconomy(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    private UUID id(OfflinePlayer player) {
        return player.getUniqueId();
    }

    private UUID id(String name) {
        OfflinePlayer offline = plugin.economy().resolve(name);
        return offline == null ? null : offline.getUniqueId();
    }

    private EconomyResponse fail(String message) {
        return new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, message);
    }

    @Override
    public boolean isEnabled() {
        return plugin.isEnabled();
    }

    @Override
    public String getName() {
        return "YGEconomy";
    }

    @Override
    public boolean hasBankSupport() {
        return false;
    }

    @Override
    public int fractionalDigits() {
        return plugin.config().getInt("currency.decimals", 2);
    }

    @Override
    public String format(double amount) {
        return Fmt.money(amount);
    }

    @Override
    public String currencyNamePlural() {
        return "Dollars";
    }

    @Override
    public String currencyNameSingular() {
        return "Dollar";
    }

    @Override
    public boolean hasAccount(String playerName) {
        UUID uuid = id(playerName);
        return uuid != null && plugin.economy().account(uuid) != null;
    }

    @Override
    public boolean hasAccount(OfflinePlayer player) {
        return player != null && plugin.economy().account(id(player)) != null;
    }

    @Override
    public boolean hasAccount(String playerName, String worldName) {
        return hasAccount(playerName);
    }

    @Override
    public boolean hasAccount(OfflinePlayer player, String worldName) {
        return hasAccount(player);
    }

    @Override
    public double getBalance(String playerName) {
        UUID uuid = id(playerName);
        return uuid == null ? 0 : plugin.economy().balance(uuid);
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        return player == null ? 0 : plugin.economy().balance(id(player));
    }

    @Override
    public double getBalance(String playerName, String world) {
        return getBalance(playerName);
    }

    @Override
    public double getBalance(OfflinePlayer player, String world) {
        return getBalance(player);
    }

    @Override
    public boolean has(String playerName, double amount) {
        UUID uuid = id(playerName);
        return uuid != null && plugin.economy().has(uuid, amount);
    }

    @Override
    public boolean has(OfflinePlayer player, double amount) {
        return player != null && plugin.economy().has(id(player), amount);
    }

    @Override
    public boolean has(String playerName, String worldName, double amount) {
        return has(playerName, amount);
    }

    @Override
    public boolean has(OfflinePlayer player, String worldName, double amount) {
        return has(player, amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(String playerName, double amount) {
        UUID uuid = id(playerName);
        if (uuid == null) {
            return fail("Unknown player");
        }
        if (!plugin.economy().withdraw(uuid, amount)) {
            return fail("Insufficient funds");
        }
        return new EconomyResponse(amount, plugin.economy().balance(uuid),
                EconomyResponse.ResponseType.SUCCESS, null);
    }

    @Override
    public EconomyResponse withdrawPlayer(OfflinePlayer player, double amount) {
        return withdrawPlayer(player == null ? "" : player.getName(), amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(String playerName, String worldName, double amount) {
        return withdrawPlayer(playerName, amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(OfflinePlayer player, String worldName, double amount) {
        return withdrawPlayer(player, amount);
    }

    @Override
    public EconomyResponse depositPlayer(String playerName, double amount) {
        UUID uuid = id(playerName);
        if (uuid == null) {
            return fail("Unknown player");
        }
        plugin.economy().deposit(uuid, amount);
        return new EconomyResponse(amount, plugin.economy().balance(uuid),
                EconomyResponse.ResponseType.SUCCESS, null);
    }

    @Override
    public EconomyResponse depositPlayer(OfflinePlayer player, double amount) {
        return depositPlayer(player == null ? "" : player.getName(), amount);
    }

    @Override
    public EconomyResponse depositPlayer(String playerName, String worldName, double amount) {
        return depositPlayer(playerName, amount);
    }

    @Override
    public EconomyResponse depositPlayer(OfflinePlayer player, String worldName, double amount) {
        return depositPlayer(player, amount);
    }

    @Override
    public EconomyResponse createBank(String name, String player) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse createBank(String name, OfflinePlayer player) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse deleteBank(String name) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse bankBalance(String name) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse bankHas(String name, double amount) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse bankWithdraw(String name, double amount) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse bankDeposit(String name, double amount) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse isBankOwner(String name, String playerName) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse isBankOwner(String name, OfflinePlayer player) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse isBankMember(String name, String playerName) {
        return fail("Banks are not supported");
    }

    @Override
    public EconomyResponse isBankMember(String name, OfflinePlayer player) {
        return fail("Banks are not supported");
    }

    @Override
    public List<String> getBanks() {
        return new ArrayList<>();
    }

    @Override
    public boolean createPlayerAccount(String playerName) {
        UUID uuid = id(playerName);
        return uuid != null && plugin.economy().account(uuid) != null;
    }

    @Override
    public boolean createPlayerAccount(OfflinePlayer player) {
        return player != null && plugin.economy().account(id(player)) != null;
    }

    @Override
    public boolean createPlayerAccount(String playerName, String worldName) {
        return createPlayerAccount(playerName);
    }

    @Override
    public boolean createPlayerAccount(OfflinePlayer player, String worldName) {
        return createPlayerAccount(player);
    }

    public static boolean vaultPresent() {
        return Bukkit.getPluginManager().getPlugin("Vault") != null;
    }

    public Account account(OfflinePlayer player) {
        return plugin.economy().account(player);
    }
}
