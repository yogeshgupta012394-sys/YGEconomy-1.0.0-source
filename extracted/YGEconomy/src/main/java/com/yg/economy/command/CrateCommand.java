package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.gui.GuiListener;
import com.yg.economy.manager.CrateManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class CrateCommand implements CommandExecutor, TabCompleter {

    private final YGEconomyPlugin plugin;
    private final GuiListener gui;

    public CrateCommand(YGEconomyPlugin plugin, GuiListener gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("ygeconomy.admin")) {
                plugin.msg(sender, plugin.msgRaw("no-permission", "&cNo permission."));
                return true;
            }
            if (args.length < 4) {
                plugin.msg(sender, "&cUsage: /crate give <player> <crate> <amount>");
                return true;
            }
            OfflinePlayer target = plugin.economy().resolve(args[1]);
            CrateManager.Crate crate = plugin.crates().crate(args[2]);
            if (target == null || crate == null) {
                plugin.msg(sender, "&cUnknown player or crate.");
                return true;
            }
            int amount;
            try {
                amount = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                plugin.msg(sender, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
                return true;
            }
            plugin.economy().account(target.getUniqueId()).addKeys(crate.id, amount);
            plugin.msg(sender, "&aGave &e" + amount + "x " + crate.name + " &akey(s) to &f" + target.getName());
            return true;
        }
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        if (args.length > 0) {
            CrateManager.Crate crate = plugin.crates().crate(args[0]);
            if (crate == null) {
                plugin.msg(player, "&cUnknown crate.");
                return true;
            }
            if (plugin.crates().open(player, crate)) {
                return true;
            }
            gui.crateGui().open(player);
            return true;
        }
        gui.crateGui().open(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.add("give");
            out.addAll(plugin.crates().crates().keySet());
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                out.add(player.getName());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            out.addAll(plugin.crates().crates().keySet());
        }
        String prefix = args[args.length - 1].toLowerCase();
        out.removeIf(value -> !value.toLowerCase().startsWith(prefix));
        return out;
    }
}
