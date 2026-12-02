package com.yg.economy.gui;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.manager.ShopManager;
import com.yg.economy.util.Fmt;
import com.yg.economy.util.Items;
import com.yg.economy.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Shop GUIs. */
public final class ShopGui {

    private final YGEconomyPlugin plugin;

    public ShopGui(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMain(Player player) {
        String title = Text.c("&8YGEconomy &8| &fShop");
        Inventory inventory = Bukkit.createInventory(new Holders.ShopMainHolder(), 27, title);
        ItemStack filler = Items.filler(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, filler);
        }
        int slot = 10;
        for (ShopManager.Category category : plugin.shop().categories().values()) {
            if (slot > 16) {
                break;
            }
            List<String> lore = new ArrayList<>();
            lore.add("&7" + category.items.size() + " item(s)");
            lore.add("");
            lore.add("&eClick to browse");
            inventory.setItem(slot, Items.make(category.icon, category.name, lore, false));
            slot++;
        }
        inventory.setItem(22, Items.make(Material.EMERALD,
                "&a&lYour Balance",
                "&7You have &e" + Fmt.money(plugin.economy().balance(player.getUniqueId()))));
        player.openInventory(inventory);
    }

    public void openCategory(Player player, ShopManager.Category category) {
        String title = Text.c("&8Shop &8| &f" + Text.strip(category.name));
        Inventory inventory = Bukkit.createInventory(new Holders.ShopCategoryHolder(category.id), 54, title);
        ItemStack filler = Items.filler(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 45; i < 54; i++) {
            inventory.setItem(i, filler);
        }
        int slot = 0;
        for (ShopManager.ShopItem item : category.items.values()) {
            if (slot >= 45) {
                break;
            }
            List<String> lore = new ArrayList<>();
            lore.add("&7Amount: &f" + item.amount);
            lore.add("");
            if (item.buy > 0) {
                lore.add("&aLeft-Click &7to buy for &e" + Fmt.money(item.buy));
            }
            double sell = plugin.shop().sellPrice(item);
            if (sell > 0) {
                lore.add("&cRight-Click &7to sell for &e" + Fmt.money(sell));
            }
            inventory.setItem(slot++, Items.make(item.material,
                    "&f" + pretty(item.material), lore, false));
        }
        inventory.setItem(45, Items.make(Material.ARROW, "&c&lBack", "&7Return to categories"));
        inventory.setItem(49, Items.make(Material.EMERALD,
                "&a&lBalance",
                "&7You have &e" + Fmt.money(plugin.economy().balance(player.getUniqueId()))));
        player.openInventory(inventory);
    }

    public static String pretty(Material material) {
        String name = material.name().toLowerCase().replace('_', ' ');
        StringBuilder builder = new StringBuilder();
        for (String word : name.split(" ")) {
            if (word.isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return builder.toString();
    }
}
