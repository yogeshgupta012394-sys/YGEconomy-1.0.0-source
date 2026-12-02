package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.gui.GuiListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ShopCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;
    private final GuiListener gui;

    public ShopCommand(YGEconomyPlugin plugin, GuiListener gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        if (!plugin.config().getBoolean("shop.enabled", true)) {
            plugin.msg(player, "&cShop is disabled.");
            return true;
        }
        gui.shopGui().openMain(player);
        return true;
    }
}
