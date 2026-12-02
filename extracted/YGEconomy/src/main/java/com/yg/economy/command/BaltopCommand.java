package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.model.Account;
import com.yg.economy.util.Fmt;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public final class BaltopCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public BaltopCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<Account> top = plugin.economy().top(10);
        plugin.msg(sender, "&6&lTop 10 Richest Players");
        if (top.isEmpty()) {
            plugin.msg(sender, "&7No accounts yet.");
            return true;
        }
        int rank = 1;
        for (Account account : top) {
            String name = account.name().isEmpty() ? account.uuid().toString().substring(0, 8) : account.name();
            plugin.msg(sender, "&e#" + rank + " &f" + name + " &8- &a" + Fmt.money(account.balance()));
            rank++;
        }
        return true;
    }
}
