package com.pluginforge.amazingrtp;

import com.pluginforge.amazingrtp.commands.RtpCommandRouter;
import com.pluginforge.amazingrtp.listeners.ActivationListener;
import com.pluginforge.amazingrtp.listeners.GuiListener;
import com.pluginforge.amazingrtp.logic.TeleportManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class AmazingRtp extends JavaPlugin {

    private static AmazingRtp instance;
    private TeleportManager teleportManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        
        this.teleportManager = new TeleportManager(this);
        
        getCommand("rtp").setExecutor(new RtpCommandRouter(this));
        getCommand("rtp").setTabCompleter(new RtpCommandRouter(this));
        
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new ActivationListener(this), this);
        
        getLogger().info("AmazingRtp has been enabled successfully.");
    }

    public static AmazingRtp getInstance() {
        return instance;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }
}
