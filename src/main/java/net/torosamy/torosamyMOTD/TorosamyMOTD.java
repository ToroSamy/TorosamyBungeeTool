package net.torosamy.torosamyMOTD;

import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.torosamy.torosamyMOTD.api.TorosamyMotdAPI;
import net.torosamy.torosamyMOTD.commands.ConnectCommand;
import net.torosamy.torosamyMOTD.commands.NameCommand;
import net.torosamy.torosamyMOTD.commands.ReloadCommand;
import net.torosamy.torosamyMOTD.listener.ProxyListener;

import java.io.File;

public final class TorosamyMOTD extends Plugin implements Listener {
    private static TorosamyMOTD instance;
    
    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("TorosamyMOTD 已启用!");

        TorosamyMotdAPI.loadConfig();
        File logsDir = new File(getDataFolder(), "logs");
        if (!logsDir.exists()) {
            logsDir.mkdirs();
        }
        getProxy().getPluginManager().registerCommand(this, new ReloadCommand());
        getProxy().getPluginManager().registerCommand(this, new ConnectCommand());
        getProxy().getPluginManager().registerCommand(this, new NameCommand());
        
        getProxy().getPluginManager().registerListener(this, new ProxyListener());
    }

    @Override
    public void onDisable() {
        TorosamyMotdAPI.savePlayerNames();
        getLogger().info("TorosamyMOTD 已禁用!");
    }
    
    public static TorosamyMOTD getInstance() {
        return instance;
    }
}