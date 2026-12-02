package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class EcoCommand implements CommandExecutor, TabCompleter {

    private final YGEconomyPlugin plugin;

    public EcoCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("ygeconomy.admin")) {
            plugin.msg(sender, plugin.msgRaw("no-permission", "&cNo permission."));
            return true;
        }
        if (args.length == 0) {
            plugin.msg(sender, "&cUsage: /eco <give|take|set|reset|reload> <player> [amount]");
            return true;
        }
        String sub = args[0].toLowerCase();
        if (sub.equals("reload")) {
            plugin.config().reload();
            plugin.economy().reloadSettings();
            plugin.bank().reload();
            plugin.auction().reload();
            plugin.jobs().reload();
            plugin.shop().load();
            plugin.crates().load();
            plugin.msg(sender, "&aConfiguration reloaded.");
            return true;
        }
        if (args.length < 2) {
            plugin.msg(sender, "&cUsage: /eco " + sub + " <player> [amount]");
            return true;
        }
        OfflinePlayer target = plugin.economy().resolve(args[1]);
        if (target == null) {
            plugin.msg(sender, plugin.msgRaw("unknown-player", "&cPlayer not found."));
            return true;
        }
        plugin.economy().account(target); // ensure the account exists and has a name
        double amount = args.length > 2 ? Fmt.parse(args[2]) : 0;
        switch (sub) {
            case "give" -> {
                if (amount <= 0) {
                    plugin.msg(sender, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
                    return true;
                }
                plugin.economy().deposit(target.getUniqueId(), amount);
                plugin.msg(sender, "&aGave &e" + Fmt.money(amount) + " &ato &f" + target.getName());
            }
            case "take" -> {
                if (amount <= 0) {
                    plugin.msg(sender, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
                    return true;
                }
                plugin.economy().withdraw(target.getUniqueId(), amount);
                plugin.msg(sender, "&aTook &e" + Fmt.money(amount) + " &afrom &f" + target.getName());
            }
            case "set" -> {
                if (amount < 0) {
                    plugin.msg(sender, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
                    return true;
                }
                plugin.economy().set(target.getUniqueId(), amount);
                plugin.msg(sender, "&aSet &f" + target.getName() + "&a's balance to &e" + Fmt.money(amount));
            }
            case "reset" -> {
                plugin.economy().set(target.getUniqueId(), plugin.economy().startingBalance());
                plugin.msg(sender, "&aReset &f" + target.getName() + "&a's balance.");
            }
            default -> plugin.msg(sender, "&cUnknown subcommand: " + sub);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(Arrays.asList("give", "take", "set", "reset", "reload"), args[0]);
        }
        if (args.length == 2) {
            List<String> names = new ArrayList<>();
            for (var player : plugin.getServer().getOnlinePlayers()) {
                names.add(player.getName());
            }
            return filter(names, args[1]);
        }
        return new ArrayList<>();
    }

    private List<String> filter(List<String> options, String prefix) {
        List<String> out = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(prefix.toLowerCase())) {
                out.add(option);
            }
        }
        return out;
    }
}
