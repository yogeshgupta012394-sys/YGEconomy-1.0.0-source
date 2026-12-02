package com.yg.economy.command;

import com.yg.economy.YGEconomyPlugin;
import com.yg.economy.manager.JobManager;
import com.yg.economy.util.Fmt;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class JobsCommand implements CommandExecutor, TabCompleter {

    private final YGEconomyPlugin plugin;

    public JobsCommand(YGEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.msg(sender, plugin.msgRaw("player-only", "&cPlayers only."));
            return true;
        }
        if (!plugin.jobs().enabled()) {
            plugin.msg(player, "&cJobs are disabled.");
            return true;
        }
        String current = plugin.economy().account(player).job();
        if (args.length == 0) {
            plugin.msg(player, "&6&lJobs");
            for (JobManager.Job job : JobManager.Job.values()) {
                plugin.msg(player, "&e" + job.name() + " &7(" + job.display + ") &8- &a"
                        + Fmt.money(plugin.jobs().payFor(job)) + " &7per action");
                plugin.msg(player, "  &8" + job.description);
            }
            plugin.msg(player, "&7Your job: &f" + (current.isEmpty() ? "none" : current));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "join" -> {
                if (args.length < 2) {
                    plugin.msg(player, "&cUsage: /jobs join <job>");
                    return true;
                }
                JobManager.Job job = JobManager.Job.of(args[1]);
                if (job == null) {
                    plugin.msg(player, "&cUnknown job.");
                    return true;
                }
                plugin.jobs().join(player, job);
            }
            case "leave" -> plugin.jobs().leave(player);
            case "stats" -> {
                plugin.msg(player, "&6&lJob Stats");
                plugin.msg(player, "&7Current job: &f" + (current.isEmpty() ? "none" : current));
                var earnings = plugin.economy().account(player).jobEarnings();
                if (earnings.isEmpty()) {
                    plugin.msg(player, "&7No earnings yet.");
                } else {
                    for (var entry : earnings.entrySet()) {
                        plugin.msg(player, "&e" + entry.getKey() + "&7: &a" + Fmt.money(entry.getValue()));
                    }
                }
            }
            default -> plugin.msg(player, "&cUsage: /jobs [join|leave|stats] [job]");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.addAll(List.of("join", "leave", "stats"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("join")) {
            for (JobManager.Job job : JobManager.Job.values()) {
                out.add(job.name());
            }
        }
        String prefix = args[args.length - 1].toLowerCase();
        out.removeIf(value -> !value.toLowerCase().startsWith(prefix));
        return out;
    }
}
