package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class DailyCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public DailyCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        long remaining = plugin.daily().remaining(player);
        if (remaining > 0) {
            plugin.msg(player, "&cAlready claimed. Next reward in &e" + Fmt.duration(remaining));
            return true;
        }
        plugin.daily().claim(player);
        return true;
    }
}
