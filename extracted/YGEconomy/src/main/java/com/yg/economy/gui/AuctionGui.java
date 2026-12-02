package com.yg.economy.gui;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.manager.AuctionManager;
import com.yg.economy.util.Fmt;
import com.yg.economy.util.Items;
import com.yg.economy.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** Auction house GUI. */
public final class AuctionGui {

    public static final int PER_PAGE = 45;

    private final YGEconomyPlugin plugin;

    public AuctionGui(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int page) {
        List<AuctionManager.Listing> listings = plugin.auction().all();
        int pages = Math.max(1, (int) Math.ceil(listings.size() / (double) PER_PAGE));
        int current = Math.max(1, Math.min(page, pages));

        String title = Text.c("&8Auction House &8| &fPage " + current + "/" + pages);
        Inventory inventory = Bukkit.createInventory(new Holders.AuctionHolder(current), 54, title);

        ItemStack filler = Items.filler(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 45; i < 54; i++) {
            inventory.setItem(i, filler);
        }

        int start = (current - 1) * PER_PAGE;
        int end = Math.min(start + PER_PAGE, listings.size());
        int slot = 0;
        for (int i = start; i < end; i++) {
            AuctionManager.Listing listing = listings.get(i);
            ItemStack display = listing.item.clone();
            ItemMeta meta = display.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());
                lore.add(Text.c("&8&m                        "));
                lore.add(Text.c("&7Seller: &f" + listing.sellerName));
                lore.add(Text.c("&7Price: &e" + Fmt.money(listing.price)));
                long left = listing.expires - System.currentTimeMillis();
                lore.add(Text.c("&7Expires in: &f" + (left > 0 ? Fmt.duration(left) : "expired")));
                lore.add("");
                if (listing.seller.equals(player.getUniqueId())) {
                    lore.add(Text.c("&cRight-Click &7to cancel your auction"));
                } else {
                    lore.add(Text.c("&aLeft-Click &7to buy"));
                }
                meta.setLore(lore);
                display.setItemMeta(meta);
            }
            inventory.setItem(slot++, display);
        }

        if (current > 1) {
            inventory.setItem(45, Items.make(Material.ARROW, "&e&lPrevious Page", "&7Page " + (current - 1)));
        }
        if (current < pages) {
            inventory.setItem(53, Items.make(Material.ARROW, "&e&lNext Page", "&7Page " + (current + 1)));
        }
        inventory.setItem(48, Items.make(Material.CHEST,
                "&6&lSell Item",
                "&7Hold the item you want to sell and run",
                "&e/ah sell <price>"));
        inventory.setItem(49, Items.make(Material.EMERALD,
                "&a&lYour Balance",
                "&7You have &e" + Fmt.money(plugin.economy().balance(player.getUniqueId()))));
        inventory.setItem(50, Items.make(Material.BOOK,
                "&b&lListings",
                "&7Total: &f" + listings.size(),
                "&7Yours: &f" + plugin.auction().countFor(player.getUniqueId())
                        + "&7/&f" + plugin.auction().maxPerPlayer(),
                "&7Tax: &f" + plugin.auction().taxPercent() + "%"));
        player.openInventory(inventory);
    }
}
