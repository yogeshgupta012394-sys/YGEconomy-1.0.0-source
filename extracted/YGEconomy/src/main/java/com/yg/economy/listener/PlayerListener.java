package com.yg.economy.listener;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/** Creates accounts and gives starting keys on join. */
public final class PlayerListener implements Listener {

    private final YGEconomyPlugin plugin;

    public PlayerListener(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        var account = plugin.economy().account(event.getPlayer());
        account.name(event.getPlayer().getName());
        if (account.keys().isEmpty()) {
            int starting = plugin.config().getInt("crates.starting-keys", 0);
            if (starting > 0) {
                String first = plugin.crates().crates().keySet().stream().findFirst().orElse(null);
                if (first != null) {
                    account.addKeys(first, starting);
                }
            }
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (event.getPlayer().isOnline()) {
                plugin.msg(event.getPlayer(), "&7Balance: &e"
                        + Fmt.money(plugin.economy().balance(event.getPlayer().getUniqueId()))
                        + " &8| &7Type &e/ygeco &7for commands.");
            }
        }, 20L);
    }
}
