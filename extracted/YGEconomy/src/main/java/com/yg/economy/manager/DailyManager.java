package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.model.Account;
import com.yg.economy.util.Fmt;
import org.bukkit.entity.Player;

/** Daily reward. */
public final class DailyManager {

    private final YGEconomyPlugin plugin;

    public DailyManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean enabled() {
        return plugin.config().getBoolean("daily.enabled", true);
    }

    public double amount() {
        return plugin.config().getDouble("daily.amount", 500.0);
    }

    public long cooldownMillis() {
        return plugin.config().getLong("daily.cooldown-hours", 24) * 3600_000L;
    }

    public long remaining(Player player) {
        Account account = plugin.economy().account(player);
        long next = account.dailyLast() + cooldownMillis();
        return Math.max(0, next - System.currentTimeMillis());
    }

    public boolean claim(Player player) {
        if (!enabled()) {
            plugin.msg(player, "&cDaily rewards are disabled.");
            return false;
        }
        long remaining = remaining(player);
        if (remaining > 0) {
            plugin.msg(player, "&cYou already claimed your daily. Come back in &e"
                    + Fmt.duration(remaining) + "&c.");
            return false;
        }
        Account account = plugin.economy().account(player);
        account.dailyLast(System.currentTimeMillis());
        plugin.economy().deposit(player.getUniqueId(), amount());
        plugin.msg(player, "&aDaily reward claimed: &e" + Fmt.money(amount()));
        return true;
    }
}
