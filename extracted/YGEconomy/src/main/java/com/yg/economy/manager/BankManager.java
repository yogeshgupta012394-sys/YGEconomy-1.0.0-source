package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.model.Account;
import com.yg.economy.util.Fmt;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Bank accounts with interest. */
public final class BankManager {

    private final YGEconomyPlugin plugin;
    private boolean enabled;
    private double interestPercent;
    private long interestIntervalMinutes;
    private double maxBank;

    public BankManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.enabled = plugin.config().getBoolean("bank.enabled", true);
        this.interestPercent = plugin.config().getDouble("bank.interest-percent", 1.5);
        this.interestIntervalMinutes = plugin.config().getLong("bank.interest-interval-minutes", 60);
        this.maxBank = plugin.config().getDouble("bank.max-balance", 1_000_000.0);
    }

    public boolean enabled() {
        return enabled;
    }

    public double maxBank() {
        return maxBank;
    }

    public double interestPercent() {
        return interestPercent;
    }

    public long interestIntervalMinutes() {
        return interestIntervalMinutes;
    }

    public boolean deposit(Player player, double amount) {
        if (amount <= 0) {
            return false;
        }
        Account account = plugin.economy().account(player);
        if (!plugin.economy().withdraw(player.getUniqueId(), amount)) {
            return false;
        }
        double room = maxBank - account.bank();
        double accepted = Math.min(room, amount);
        account.bank(account.bank() + accepted);
        if (accepted < amount) {
            plugin.economy().deposit(player.getUniqueId(), amount - accepted);
            return false;
        }
        return true;
    }

    public boolean withdraw(Player player, double amount) {
        if (amount <= 0) {
            return false;
        }
        Account account = plugin.economy().account(player);
        if (account.bank() < amount - 1e-9) {
            return false;
        }
        account.bank(account.bank() - amount);
        plugin.economy().deposit(player.getUniqueId(), amount);
        return true;
    }

    public void startInterestTask() {
        if (!enabled || interestIntervalMinutes <= 0) {
            return;
        }
        long ticks = interestIntervalMinutes * 60L * 20L;
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double rate = interestPercent / 100.0;
            int affected = 0;
            double paid = 0;
            for (Account account : plugin.economy().top(Integer.MAX_VALUE)) {
                if (account.bank() <= 0) {
                    continue;
                }
                double interest = Math.min(account.bank() * rate, maxBank - account.bank());
                if (interest <= 0) {
                    continue;
                }
                account.bank(account.bank() + interest);
                paid += interest;
                affected++;
                Player online = Bukkit.getPlayer(account.uuid());
                if (online != null) {
                    plugin.msg(online, "&aBank interest: &e" + Fmt.money(interest) + " &7added to your bank.");
                }
            }
            if (affected > 0) {
                plugin.getLogger().info("[YGEconomy] Bank interest paid to " + affected
                        + " account(s), total " + Fmt.money(paid));
            }
        }, ticks, ticks);
    }
}
