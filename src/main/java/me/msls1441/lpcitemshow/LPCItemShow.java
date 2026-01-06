package me.msls1441.lpcitemshow;

import net.luckperms.api.LuckPerms;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Listener;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Level;

public final class LPCItemShow extends JavaPlugin implements Listener, CommandExecutor {

    private static LPCItemShow instance;
    private LuckPerms luckPerms;

    @Override
    public void onEnable() {
        instance = this;
        
        // Load LuckPerms
        RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        if (provider != null) {
            this.luckPerms = provider.getProvider();
        } else {
            getLogger().log(Level.SEVERE, "LuckPerms not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        
        // Register Commands
        if (getCommand("lpcitemshow") != null) {
            getCommand("lpcitemshow").setExecutor(this);
        }

        // Register Events
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        getLogger().info("LPC-ItemShow has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("LPC-ItemShow has been disabled!");
    }

    public static LPCItemShow getInstance() {
        return instance;
    }

    public LuckPerms getLuckPerms() {
        return luckPerms;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("lpcitemshow.admin")) {
                Utils.sendMessage(sender, getConfig().getString("messages.no-permission"));
                return true;
            }
            reloadConfig();
            Utils.sendMessage(sender, getConfig().getString("messages.reload-success"));
            return true;
        }
        return false;
    }
}
