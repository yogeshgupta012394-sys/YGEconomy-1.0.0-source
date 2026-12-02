package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class PayCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public PayCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        if (args.length < 2) {
            plugin.msg(player, "&cUsage: /pay <player> <amount>");
            return true;
        }
        OfflinePlayer target = plugin.economy().resolve(args[0]);
        if (target == null || target.getUniqueId().equals(player.getUniqueId())) {
            plugin.msg(player, "&cInvalid player.");
            return true;
        }
        double amount = Fmt.parse(args[1]);
        if (amount <= 0) {
            plugin.msg(player, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
            return true;
        }
        if (!plugin.economy().withdraw(player.getUniqueId(), amount)) {
            plugin.msg(player, plugin.msgRaw("not-enough-money", "&cNot enough money."));
            return true;
        }
        plugin.economy().deposit(target.getUniqueId(), amount);
        plugin.msg(player, "&aSent &e" + Fmt.money(amount) + " &ato &f" + target.getName());
        Player online = Bukkit.getPlayer(target.getUniqueId());
        if (online != null) {
            plugin.msg(online, "&aReceived &e" + Fmt.money(amount) + " &afrom &f" + player.getName());
        }
        return true;
    }
}
