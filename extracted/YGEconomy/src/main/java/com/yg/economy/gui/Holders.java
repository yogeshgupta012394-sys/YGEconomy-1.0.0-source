package com.yg.economy.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/** Inventory holder markers used to identify our GUIs. */
public final class Holders {

    private Holders() {
    }

    public static final class ShopMainHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static final class ShopCategoryHolder implements InventoryHolder {
        public final String category;

        public ShopCategoryHolder(String category) {
            this.category = category;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static final class AuctionHolder implements InventoryHolder {
        public final int page;

        public AuctionHolder(int page) {
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    public static final class CrateHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
