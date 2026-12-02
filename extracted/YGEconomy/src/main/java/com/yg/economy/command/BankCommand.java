package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.model.Account;
import com.yg.economy.util.Fmt;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BankCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public BankCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        if (!plugin.bank().enabled()) {
            plugin.msg(player, "&cBank is disabled.");
            return true;
        }
        Account account = plugin.economy().account(player);
        if (args.length == 0 || args[0].equalsIgnoreCase("balance")) {
            plugin.msg(player, "&7Bank: &e" + Fmt.money(account.bank())
                    + " &8| &7Wallet: &e" + Fmt.money(account.balance()));
            plugin.msg(player, "&7Interest: &e" + plugin.bank().interestPercent()
                    + "% &7every &e" + plugin.bank().interestIntervalMinutes() + "m");
            return true;
        }
        String sub = args[0].toLowerCase();
        if (args.length < 2) {
            plugin.msg(player, "&cUsage: /bank <deposit|withdraw> <amount>");
            return true;
        }
        double amount = Fmt.parse(args[1]);
        if (amount <= 0) {
            plugin.msg(player, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
            return true;
        }
        switch (sub) {
            case "deposit" -> {
                if (plugin.bank().deposit(player, amount)) {
                    plugin.msg(player, "&aDeposited &e" + Fmt.money(amount) + " &ainto your bank.");
                } else {
                    plugin.msg(player, "&cCould not deposit (not enough money or bank full).");
                }
            }
            case "withdraw" -> {
                if (plugin.bank().withdraw(player, amount)) {
                    plugin.msg(player, "&aWithdrew &e" + Fmt.money(amount) + " &afrom your bank.");
                } else {
                    plugin.msg(player, "&cNot enough money in your bank.");
                }
            }
            default -> plugin.msg(player, "&cUsage: /bank <deposit|withdraw> <amount>");
        }
        return true;
    }
}
