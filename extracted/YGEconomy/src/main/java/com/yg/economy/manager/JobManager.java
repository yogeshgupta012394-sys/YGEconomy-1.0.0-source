package com.yg.economy.manager;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.util.Fmt;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Jobs - earn money by doing actions. */
public final class JobManager {

    public enum Job {
        MINING("Miner", "Break ores and stone"),
        FARMING("Farmer", "Harvest crops"),
        KILLING("Hunter", "Kill mobs"),
        FISHING("Fisher", "Catch fish"),
        WOODCUTTING("Lumberjack", "Chop logs");

        public final String display;
        public final String description;

        Job(String display, String description) {
            this.display = display;
            this.description = description;
        }

        public static Job of(String name) {
            if (name == null) {
                return null;
            }
            for (Job job : values()) {
                if (job.name().equalsIgnoreCase(name)) {
                    return job;
                }
            }
            return null;
        }
    }

    private final YGEconomyPlugin plugin;
    private final Map<String, Double> pay = new LinkedHashMap<>();
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();
    private long cooldownMillis;

    public JobManager(YGEconomyPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        pay.clear();
        cooldownMillis = plugin.config().getLong("jobs.cooldown-seconds", 1) * 1000L;
        for (Job job : Job.values()) {
            pay.put(job.name(), plugin.config().getDouble("jobs.pay." + job.name(), 1.0));
        }
    }

    public boolean enabled() {
        return plugin.config().getBoolean("jobs.enabled", true);
    }

    public double payFor(Job job) {
        return pay.getOrDefault(job.name(), 0.0);
    }

    public void join(Player player, Job job) {
        plugin.economy().account(player).job(job.name());
        plugin.msg(player, "&aYou joined the &e" + job.display + " &ajob. &7Earn "
                + Fmt.money(payFor(job)) + " per action.");
    }

    public void leave(Player player) {
        plugin.economy().account(player).job("");
        plugin.msg(player, "&eYou left your job.");
    }

    /** Pays the player for a job action, respecting the anti-spam cooldown. */
    public void reward(Player player, Job job) {
        if (!enabled() || player == null) {
            return;
        }
        String current = plugin.economy().account(player).job();
        if (!job.name().equalsIgnoreCase(current)) {
            return;
        }
        long now = System.currentTimeMillis();
        long last = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now - last < cooldownMillis) {
            return;
        }
        cooldowns.put(player.getUniqueId(), now);
        double amount = payFor(job);
        if (amount <= 0) {
            return;
        }
        plugin.economy().deposit(player.getUniqueId(), amount);
        plugin.economy().account(player).addJobEarning(job.name(), amount);
        player.sendActionBar(net.kyori.adventure.text.Component.text(
                "+" + Fmt.money(amount) + " (" + job.display + ")"));
    }
}
