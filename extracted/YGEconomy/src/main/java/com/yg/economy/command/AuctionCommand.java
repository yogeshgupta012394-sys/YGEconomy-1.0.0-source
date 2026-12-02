package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.gui.GuiListener;
import com.yg.economy.util.Fmt;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class AuctionCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;
    private final GuiListener gui;

    public AuctionCommand(YGEconomyPlugin plugin, GuiListener gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        if (!plugin.config().getBoolean("auction.enabled", true)) {
            plugin.msg(player, "&cAuction house is disabled.");
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("sell")) {
            sell(player, args[1]);
            return true;
        }
        gui.auctionGui().open(player, 1);
        return true;
    }

    private void sell(Player player, String priceArg) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR) {
            plugin.msg(player, "&cHold the item you want to sell.");
            return;
        }
        if (plugin.auction().countFor(player.getUniqueId()) >= plugin.auction().maxPerPlayer()) {
            plugin.msg(player, "&cYou reached your listing limit ("
                    + plugin.auction().maxPerPlayer() + ").");
            return;
        }
        double price = Fmt.parse(priceArg);
        if (!Double.isFinite(price) || price <= 0) {
            plugin.msg(player, plugin.msgRaw("invalid-amount", "&cInvalid amount."));
            return;
        }
        ItemStack item = hand.clone();
        player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        plugin.auction().create(player, item, price);
        plugin.msg(player, "&aListed &f" + item.getAmount() + "x " + item.getType().name()
                + " &afor &e" + Fmt.money(price) + " &7(tax " + plugin.auction().taxPercent() + "%)");
    }
}
