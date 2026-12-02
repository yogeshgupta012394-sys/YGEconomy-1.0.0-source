package com.yg.economy.gui;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.manager.CrateManager;
import com.yg.economy.util.Items;
import com.yg.economy.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Crate selection GUI. */
public final class CrateGui {

    private final YGEconomyPlugin plugin;

    public CrateGui(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        String title = Text.c("&8YGEconomy &8| &fCrates");
        Inventory inventory = Bukkit.createInventory(new Holders.CrateHolder(), 27, title);
        ItemStack filler = Items.filler(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, filler);
        }
        int slot = 10;
        for (CrateManager.Crate crate : plugin.crates().crates().values()) {
            if (slot > 16) {
                break;
            }
            int keys = plugin.economy().account(player).keys(crate.id);
            List<String> lore = new ArrayList<>();
            lore.add("&7Your keys: &e" + keys);
            lore.add("");
            lore.add("&7Possible rewards:");
            for (CrateManager.Reward reward : crate.rewards) {
                lore.add(" &8- " + Text.c(reward.display) + " &7(" + reward.chance + "%)");
            }
            lore.add("");
            lore.add(keys > 0 ? "&aClick to open!" : "&cYou need a key");
            inventory.setItem(slot++, Items.make(crate.icon, crate.name, lore, keys > 0));
        }
        player.openInventory(inventory);
    }
}
