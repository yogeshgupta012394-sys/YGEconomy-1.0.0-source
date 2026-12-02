package com.yg.economy.listener;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.manager.JobManager;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;

/** Pays job wages on actions. */
public final class JobListener implements Listener {

    private final YGEconomyPlugin plugin;

    public JobListener(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Material type = event.getBlock().getType();
        String name = type.name();
        if (name.endsWith("_LOG") || name.endsWith("_WOOD") || name.endsWith("_STEM")) {
            plugin.jobs().reward(player, JobManager.Job.WOODCUTTING);
        } else if (name.contains("ORE") || type == Material.STONE || type == Material.DEEPSLATE) {
            plugin.jobs().reward(player, JobManager.Job.MINING);
        } else if (name.contains("WHEAT") || name.contains("CARROT") || name.contains("POTATO")
                || name.contains("BEETROOT") || name.contains("PUMPKIN") || name.contains("MELON")
                || name.contains("SUGAR_CANE") || name.contains("NETHER_WART")) {
            plugin.jobs().reward(player, JobManager.Job.FARMING);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();
        if (killer != null && !(entity instanceof Player)) {
            plugin.jobs().reward(killer, JobManager.Job.KILLING);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            plugin.jobs().reward(event.getPlayer(), JobManager.Job.FISHING);
        }
    }
}
