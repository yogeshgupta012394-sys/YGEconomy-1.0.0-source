package com.yg.economy;

import com.yg.economy.command.AuctionCommand;
import com.yg.economy.config.ConfigManager;
import com.yg.economy.command.BalanceCommand;
import com.yg.economy.command.BankCommand;
import com.yg.economy.command.BaltopCommand;
import com.yg.economy.command.CrateCommand;
import com.yg.economy.command.DailyCommand;
import com.yg.economy.command.EcoCommand;
import com.yg.economy.command.JobsCommand;
import com.yg.economy.command.PayCommand;
import com.yg.economy.command.SellCommand;
import com.yg.economy.command.ShopCommand;
import com.yg.economy.command.YGEcoCommand;
import com.yg.economy.gui.GuiListener;
import com.yg.economy.listener.JobListener;
import com.yg.economy.listener.PlayerListener;
import com.yg.economy.manager.AuctionManager;
import com.yg.economy.manager.BankManager;
import com.yg.economy.manager.CrateManager;
import com.yg.economy.manager.DailyManager;
import com.yg.economy.manager.EconomyManager;
import com.yg.economy.manager.JobManager;
import com.yg.economy.manager.ShopManager;
import com.yg.economy.util.Fmt;
import com.yg.economy.util.Text;
import com.yg.economy.vault.VaultEconomy;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

/**
 * YGEconomy - all-in-one economy plugin.
 */
public final class YGEconomyPlugin extends JavaPlugin {

    private ConfigManager config;
    private EconomyManager economy;
    private BankManager bank;
    private ShopManager shop;
    private AuctionManager auction;
    private CrateManager crates;
    private JobManager jobs;
    private DailyManager daily;

    @Override
    public void onEnable() {
        saveIfMissing("shop.yml");
        saveIfMissing("crates.yml");
        this.config = new ConfigManager(this);
        this.config.load();

        Fmt.configure(
                config.getString("currency.symbol", "$"),
                config.getInt("currency.decimals", 2));

        this.economy = new EconomyManager(this);
        this.economy.load();

        this.bank = new BankManager(this);
        this.shop = new ShopManager(this);
        this.auction = new AuctionManager(this);
        this.crates = new CrateManager(this);
        this.jobs = new JobManager(this);
        this.daily = new DailyManager(this);

        this.shop.load();
        this.auction.load();
        this.crates.load();

        register("bal", new BalanceCommand(this));
        register("pay", new PayCommand(this));
        register("baltop", new BaltopCommand(this));
        register("eco", new EcoCommand(this));
        register("bank", new BankCommand(this));

        GuiListener gui = new GuiListener(this);
        register("shop", new ShopCommand(this, gui));
        register("ah", new AuctionCommand(this, gui));
        register("sell", new SellCommand(this));
        register("crate", new CrateCommand(this, gui));
        register("jobs", new JobsCommand(this));
        register("daily", new DailyCommand(this));
        register("ygeco", new YGEcoCommand(this));

        getServer().getPluginManager().registerEvents(gui, this);
        getServer().getPluginManager().registerEvents(new JobListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        this.bank.startInterestTask();
        this.auction.startExpiryTask();

        int interval = config.getInt("storage.save-interval-seconds", 300);
        if (interval > 0) {
            getServer().getScheduler().runTaskTimer(this, () -> {
                economy.save();
                auction.save();
            }, interval * 20L, interval * 20L);
        }

        setupVault();

        getLogger().info("YGEconomy v" + getDescription().getVersion() + " enabled.");
        getLogger().info("Accounts: " + economy.totalAccounts()
                + " | Total money: " + Fmt.money(economy.totalMoney()));
    }

    @Override
    public void onDisable() {
        if (economy != null) {
            economy.save();
        }
        if (auction != null) {
            auction.save();
        }
        if (shop != null) {
            shop.save();
        }
        getLogger().info("YGEconomy disabled.");
    }

    private void saveIfMissing(String name) {
        File target = new File(getDataFolder(), name);
        if (!target.exists()) {
            saveResource(name, false);
        }
    }

    private void register(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Command '" + name + "' missing from plugin.yml!");
            return;
        }
        command.setExecutor(executor);
        if (executor instanceof TabCompleter completer) {
            command.setTabCompleter(completer);
        }
    }

    private void setupVault() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().info("Vault not found - running standalone.");
            return;
        }
        try {
            VaultEconomy provider = new VaultEconomy(this);
            getServer().getServicesManager().register(Economy.class, provider, this, ServicePriority.Highest);
            getLogger().info("Registered as Vault economy provider.");
        } catch (Throwable t) {
            getLogger().warning("Could not hook into Vault: " + t.getMessage());
        }
    }

    public void msg(org.bukkit.command.CommandSender sender, String message) {
        if (sender == null) {
            return;
        }
        String prefix = config.getString("messages.prefix", "&8[&6&lYG&e&lEconomy&8] &r");
        sender.sendMessage(Text.c(prefix + message));
    }

    public String msgRaw(String key, String fallback) {
        return config.getString("messages." + key, fallback);
    }

    public ConfigManager config() {
        return config;
    }

    public EconomyManager economy() {
        return economy;
    }

    public BankManager bank() {
        return bank;
    }

    public ShopManager shop() {
        return shop;
    }

    public AuctionManager auction() {
        return auction;
    }

    public CrateManager crates() {
        return crates;
    }

    public JobManager jobs() {
        return jobs;
    }

    public DailyManager daily() {
        return daily;
    }
}
