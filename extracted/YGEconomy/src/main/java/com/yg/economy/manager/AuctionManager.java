package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import com.yg.economy.util.Items;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Player auction house. */
public final class AuctionManager {

    public static final class Listing {
        public final String id;
        public final UUID seller;
        public final String sellerName;
        public final ItemStack item;
        public final double price;
        public final long expires;

        public Listing(String id, UUID seller, String sellerName, ItemStack item, double price, long expires) {
            this.id = id;
            this.seller = seller;
            this.sellerName = sellerName;
            this.item = item;
            this.price = price;
            this.expires = expires;
        }
    }

    private final YGEconomyPlugin plugin;
    private final Map<String, Listing> listings = new LinkedHashMap<>();
    private final File file;
    private double taxPercent;
    private int maxPerPlayer;
    private int durationHours;

    public AuctionManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data/auctions.yml");
        reload();
    }

    public void reload() {
        this.taxPercent = plugin.config().getDouble("auction.tax-percent", 5.0);
        this.maxPerPlayer = plugin.config().getInt("auction.max-listings-per-player", 10);
        this.durationHours = plugin.config().getInt("auction.duration-hours", 48);
    }

    public void load() {
        listings.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("listings");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(id);
            if (s == null) {
                continue;
            }
            try {
                UUID seller = UUID.fromString(s.getString("seller", ""));
                ItemStack item = s.getItemStack("item");
                if (item == null || item.getType() == Material.AIR) {
                    continue;
                }
                listings.put(id, new Listing(
                        id, seller, s.getString("seller-name", "?"), item,
                        s.getDouble("price", 0), s.getLong("expires", 0)));
            } catch (Exception ignored) {
            }
        }
        plugin.getLogger().info("[YGEconomy] Loaded " + listings.size() + " auction listing(s).");
    }

    public void save() {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (Listing listing : listings.values()) {
            String base = "listings." + listing.id;
            yaml.set(base + ".seller", listing.seller.toString());
            yaml.set(base + ".seller-name", listing.sellerName);
            yaml.set(base + ".item", listing.item);
            yaml.set(base + ".price", listing.price);
            yaml.set(base + ".expires", listing.expires);
        }
        try {
            yaml.save(file);
        } catch (Exception e) {
            plugin.getLogger().warning("[YGEconomy] Failed to save auctions: " + e.getMessage());
        }
    }

    public List<Listing> all() {
        return new ArrayList<>(listings.values());
    }

    public Listing get(String id) {
        return listings.get(id);
    }

    public int countFor(UUID seller) {
        int count = 0;
        for (Listing listing : listings.values()) {
            if (listing.seller.equals(seller)) {
                count++;
            }
        }
        return count;
    }

    public int maxPerPlayer() {
        return maxPerPlayer;
    }

    public double taxPercent() {
        return taxPercent;
    }

    public synchronized String create(Player seller, ItemStack item, double price) {
        if (!Double.isFinite(price) || price <= 0 || item == null || item.getType() == Material.AIR) {
            throw new IllegalArgumentException("Invalid auction listing");
        }
        String id;
        do {
            id = UUID.randomUUID().toString().substring(0, 8);
        } while (listings.containsKey(id));
        long expires = System.currentTimeMillis() + durationHours * 3600_000L;
        Listing listing = new Listing(id, seller.getUniqueId(), seller.getName(), item.clone(), price, expires);
        listings.put(id, listing);
        save();
        return id;
    }

    public synchronized boolean buy(Player buyer, Listing listing) {
        if (listing == null || !listings.containsKey(listing.id)) {
            return false;
        }
        if (listing.seller.equals(buyer.getUniqueId())) {
            plugin.msg(buyer, "&cYou cannot buy your own auction.");
            return false;
        }
        if (!plugin.economy().withdraw(buyer.getUniqueId(), listing.price)) {
            plugin.msg(buyer, plugin.msgRaw("not-enough-money", "&cNot enough money."));
            return false;
        }
        double tax = listing.price * (taxPercent / 100.0);
        double payout = listing.price - tax;
        plugin.economy().deposit(listing.seller, payout);

        listings.remove(listing.id);
        save();

        Items.give(buyer, listing.item);
        plugin.msg(buyer, "&aPurchased &f" + listing.item.getType().name()
                + " &afor &e" + Fmt.money(listing.price));
        Player seller = Bukkit.getPlayer(listing.seller);
        if (seller != null) {
            plugin.msg(seller, "&aYour auction sold for &e" + Fmt.money(payout)
                    + " &7(tax " + Fmt.money(tax) + ")");
        }
        return true;
    }

    public synchronized void cancel(Player player, Listing listing) {
        if (listing == null || !listings.containsKey(listing.id)) {
            return;
        }
        if (!listing.seller.equals(player.getUniqueId()) && !player.hasPermission("ygeconomy.admin")) {
            plugin.msg(player, plugin.msgRaw("no-permission", "&cNo permission."));
            return;
        }
        listings.remove(listing.id);
        save();
        Items.give(player, listing.item);
        plugin.msg(player, "&eAuction cancelled, item returned.");
    }

    public void startExpiryTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<String, Listing>> it = listings.entrySet().iterator();
            boolean changed = false;
            while (it.hasNext()) {
                Listing listing = it.next().getValue();
                if (listing.expires > 0 && listing.expires < now) {
                    it.remove();
                    changed = true;
                    Player seller = Bukkit.getPlayer(listing.seller);
                    if (seller != null) {
                        Items.give(seller, listing.item);
                        plugin.msg(seller, "&eYour auction expired, item returned.");
                    }
                }
            }
            if (changed) {
                save();
            }
        }, 20L * 60, 20L * 60);
    }
}
