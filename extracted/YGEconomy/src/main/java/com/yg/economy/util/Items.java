package com.yg.economy.util;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** ItemStack builder. */
public final class Items {

    private Items() {
    }

    public static ItemStack make(Material material, String name, List<String> lore, boolean glow) {
        ItemStack item = new ItemStack(material == null ? Material.STONE : material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(Text.c(name));
            if (lore != null && !lore.isEmpty()) {
                meta.setLore(Text.c(lore));
            }
            if (glow) {
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DYE);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack make(Material material, String name, String... lore) {
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            lines.add(line);
        }
        return make(material, name, lines, false);
    }

    public static ItemStack filler(Material material) {
        return make(material, " ", (List<String>) null, false);
    }

    /** Adds an item to a player's inventory and drops only any true remainder. */
    public static void give(org.bukkit.entity.Player player, org.bukkit.inventory.ItemStack stack) {
        java.util.Map<Integer, org.bukkit.inventory.ItemStack> leftovers = player.getInventory().addItem(stack);
        for (org.bukkit.inventory.ItemStack leftover : leftovers.values()) {
            if (leftover != null && leftover.getAmount() > 0) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftover);
            }
        }
    }

    public static Material material(String name, Material fallback) {
        if (name == null) {
            return fallback;
        }
        try {
            return Material.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
