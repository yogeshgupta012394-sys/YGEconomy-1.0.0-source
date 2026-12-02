package com.yg.economy.gui;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.manager.AuctionManager;
import com.yg.economy.manager.CrateManager;
import com.yg.economy.manager.ShopManager;
import com.yg.economy.util.Fmt;
import com.yg.economy.util.Items;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/** Routes clicks inside our GUIs. */
public final class GuiListener implements Listener {

    private final YGEconomyPlugin plugin;
    private final ShopGui shopGui;
    private final AuctionGui auctionGui;
    private final CrateGui crateGui;

    public GuiListener(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        this.shopGui = new ShopGui(plugin);
        this.auctionGui = new AuctionGui(plugin);
        this.crateGui = new CrateGui(plugin);
    }

    public ShopGui shopGui() {
        return shopGui;
    }

    public AuctionGui auctionGui() {
        return auctionGui;
    }

    public CrateGui crateGui() {
        return crateGui;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof Holders.ShopMainHolder
                || event.getInventory().getHolder() instanceof Holders.ShopCategoryHolder
                || event.getInventory().getHolder() instanceof Holders.AuctionHolder
                || event.getInventory().getHolder() instanceof Holders.CrateHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        Object holder = top.getHolder();
        if (holder == null) {
            return;
        }
        if (holder instanceof Holders.ShopMainHolder) {
            event.setCancelled(true);
            handleShopMain(player, event.getRawSlot());
        } else if (holder instanceof Holders.ShopCategoryHolder categoryHolder) {
            event.setCancelled(true);
            handleShopCategory(player, categoryHolder.category, event);
        } else if (holder instanceof Holders.AuctionHolder auctionHolder) {
            event.setCancelled(true);
            handleAuction(player, auctionHolder.page, event);
        } else if (holder instanceof Holders.CrateHolder) {
            event.setCancelled(true);
            handleCrate(player, event.getRawSlot());
        }
    }

    private void handleShopMain(Player player, int slot) {
        if (slot < 0 || slot >= 27) {
            return;
        }
        int index = 0;
        for (ShopManager.Category category : plugin.shop().categories().values()) {
            if (10 + index == slot) {
                shopGui.openCategory(player, category);
                return;
            }
            index++;
            if (index > 6) {
                break;
            }
        }
    }

    private void handleShopCategory(Player player, String categoryId, InventoryClickEvent event) {
        ShopManager.Category category = plugin.shop().category(categoryId);
        if (category == null) {
            return;
        }
        int slot = event.getRawSlot();
        if (slot == 45) {
            shopGui.openMain(player);
            return;
        }
        if (slot < 0 || slot >= 45) {
            return;
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) {
            return;
        }
        ShopManager.ShopItem item = category.items.get(clicked.getType());
        if (item == null) {
            return;
        }
        if (event.isRightClick()) {
            sellToShop(player, item);
        } else if (event.isLeftClick()) {
            buyFromShop(player, item);
        }
        shopGui.openCategory(player, category);
    }

    private void buyFromShop(Player player, ShopManager.ShopItem item) {
        if (item.buy <= 0) {
            plugin.msg(player, "&cThis item cannot be bought.");
            return;
        }
        if (!plugin.economy().withdraw(player.getUniqueId(), item.buy)) {
            plugin.msg(player, plugin.msgRaw("not-enough-money", "&cNot enough money."));
            return;
        }
        ItemStack stack = new ItemStack(item.material, item.amount);
        Items.give(player, stack);
        plugin.msg(player, "&aBought &f" + item.amount + "x " + ShopGui.pretty(item.material)
                + " &afor &e" + Fmt.money(item.buy));
    }

    private void sellToShop(Player player, ShopManager.ShopItem item) {
        double unit = plugin.shop().sellPrice(item);
        if (unit <= 0) {
            plugin.msg(player, "&cThis item cannot be sold.");
            return;
        }
        int available = countMaterial(player, item.material);
        if (available <= 0) {
            plugin.msg(player, "&cYou don't have any " + ShopGui.pretty(item.material) + ".");
            return;
        }
        removeMaterial(player, item.material, available);
        double total = unit * available;
        plugin.economy().deposit(player.getUniqueId(), total);
        plugin.msg(player, "&aSold &f" + available + "x " + ShopGui.pretty(item.material)
                + " &afor &e" + Fmt.money(total));
    }

    private void handleAuction(Player player, int page, InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot == 45 && event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.ARROW) {
            auctionGui.open(player, page - 1);
            return;
        }
        if (slot == 53 && event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.ARROW) {
            auctionGui.open(player, page + 1);
            return;
        }
        if (slot < 0 || slot >= 45) {
            return;
        }
        int index = (page - 1) * AuctionGui.PER_PAGE + slot;
        var listings = plugin.auction().all();
        if (index < 0 || index >= listings.size()) {
            return;
        }
        AuctionManager.Listing listing = listings.get(index);
        if (event.isRightClick()) {
            plugin.auction().cancel(player, listing);
        } else {
            plugin.auction().buy(player, listing);
        }
        auctionGui.open(player, page);
    }

    private void handleCrate(Player player, int slot) {
        int index = 0;
        for (CrateManager.Crate crate : plugin.crates().crates().values()) {
            if (10 + index == slot) {
                if (plugin.crates().open(player, crate)) {
                    player.closeInventory();
                } else {
                    crateGui.open(player);
                }
                return;
            }
            index++;
            if (index > 6) {
                break;
            }
        }
    }

    public static int countMaterial(Player player, Material material) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack != null && stack.getType() == material) {
                count += stack.getAmount();
            }
        }
        return count;
    }

    public static void removeMaterial(Player player, Material material, int amount) {
        int left = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && left > 0; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType() != material) {
                continue;
            }
            int take = Math.min(stack.getAmount(), left);
            stack.setAmount(stack.getAmount() - take);
            left -= take;
            if (stack.getAmount() <= 0) {
                player.getInventory().setItem(i, null);
            }
        }
    }
}
