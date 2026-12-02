package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BalanceCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public BalanceCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0) {
            OfflinePlayer target = plugin.economy().resolve(args[0]);
            if (target == null) {
                plugin.msg(sender, plugin.msgRaw("unknown-player", "&cPlayer not found."));
                return true;
            }
            plugin.msg(sender, "&f" + target.getName() + " &7has &e"
                    + Fmt.money(plugin.economy().balance(target.getUniqueId())));
            return true;
        }
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        plugin.msg(player, "&7Your balance: &e" + Fmt.money(plugin.economy().balance(player.getUniqueId())));
        return true;
    }
}
