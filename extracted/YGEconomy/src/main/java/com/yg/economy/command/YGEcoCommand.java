package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class YGEcoCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public YGEcoCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("ygeconomy.admin")) {
                plugin.msg(sender, plugin.msgRaw("no-permission", "&cNo permission."));
                return true;
            }
            plugin.config().reload();
            plugin.economy().reloadSettings();
            plugin.bank().reload();
            plugin.auction().reload();
            plugin.jobs().reload();
            plugin.shop().load();
            plugin.crates().load();
            plugin.msg(sender, "&aYGEconomy reloaded.");
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("version")) {
            plugin.msg(sender, "&eYGEconomy v" + plugin.getDescription().getVersion());
            return true;
        }
        plugin.msg(sender, "&6&lYGEconomy &7- All-in-One Economy");
        plugin.msg(sender, "&e/bal [player] &7- check balance");
        plugin.msg(sender, "&e/pay <player> <amount> &7- send money");
        plugin.msg(sender, "&e/baltop &7- richest players");
        plugin.msg(sender, "&e/bank <deposit|withdraw> <amount> &7- bank + interest");
        plugin.msg(sender, "&e/shop &7- server shop GUI");
        plugin.msg(sender, "&e/ah [sell <price>] &7- auction house");
        plugin.msg(sender, "&e/sell <hand|all> &7- quick sell");
        plugin.msg(sender, "&e/crate [crate] &7- crates & keys");
        plugin.msg(sender, "&e/jobs [join|leave|stats] &7- jobs");
        plugin.msg(sender, "&e/daily &7- daily reward");
        plugin.msg(sender, "&e/eco give|take|set|reset|reload &7- admin");
        plugin.msg(sender, "&7Accounts: &f" + plugin.economy().totalAccounts()
                + " &8| &7Total money: &f" + Fmt.money(plugin.economy().totalMoney()));
        return true;
    }
}
