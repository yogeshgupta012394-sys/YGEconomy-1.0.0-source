package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.gui.GuiListener;
import com.yg.economy.manager.ShopManager;
import com.yg.economy.util.Fmt;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class SellCommand implements CommandExecutor {

    private final YGEconomyPlugin plugin;

    public SellCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        String mode = args.length > 0 ? args[0].toLowerCase() : "hand";
        if (mode.equals("all")) {
            sellAll(player);
        } else {
            sellHand(player);
        }
        return true;
    }

    private void sellHand(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR) {
            plugin.msg(player, "&cYou are not holding anything.");
            return;
        }
        ShopManager.ShopItem item = plugin.shop().findSellable(hand.getType());
        if (item == null) {
            plugin.msg(player, "&cThis item cannot be sold to the shop.");
            return;
        }
        int amount = hand.getAmount();
        double total = plugin.shop().sellPrice(item) * amount;
        player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        plugin.economy().deposit(player.getUniqueId(), total);
        plugin.msg(player, "&aSold &f" + amount + "x " + hand.getType().name()
                + " &afor &e" + Fmt.money(total));
    }

    private void sellAll(Player player) {
        double total = 0;
        int sold = 0;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            ShopManager.ShopItem item = plugin.shop().findSellable(stack.getType());
            if (item == null) {
                continue;
            }
            total += plugin.shop().sellPrice(item) * stack.getAmount();
            sold += stack.getAmount();
            player.getInventory().setItem(i, null);
        }
        if (sold == 0) {
            plugin.msg(player, "&cYou have nothing sellable in your inventory.");
            return;
        }
        plugin.economy().deposit(player.getUniqueId(), total);
        plugin.msg(player, "&aSold &f" + sold + " item(s) &afor &e" + Fmt.money(total));
    }
}
