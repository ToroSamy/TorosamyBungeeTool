package net.torosamy.torosamyBungeeTool;

import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.PluginManager;
import net.torosamy.torosamyBungeeTool.bridge.BridgeServer;
import net.torosamy.torosamyBungeeTool.commands.AdminCommand;
import net.torosamy.torosamyBungeeTool.commands.TrackCommand;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.listener.ConnectListener;
import net.torosamy.torosamyBungeeTool.listener.JoinFailureListener;
import net.torosamy.torosamyBungeeTool.listener.KickListener;
import net.torosamy.torosamyBungeeTool.listener.PingListener;
import net.torosamy.torosamyBungeeTool.listener.PlayerCountListener;
import net.torosamy.torosamyBungeeTool.motd.BackendOnlineTracker;
import net.torosamy.torosamyBungeeTool.motd.MotdManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.io.File;

public final class TorosamyBungeeTool extends Plugin {
    private static TorosamyBungeeTool instance;

    @Override
    public void onEnable() {
        instance = this;

        createFolder(getDataFolder());
        createFolder(new File(getDataFolder(), "logs"));

        ConfigManager.reload();
        MotdManager.load(ConfigManager.motds());

        PluginManager pluginManager = getProxy().getPluginManager();
        pluginManager.registerCommand(this, new AdminCommand());

        pluginManager.registerListener(this, new PingListener());
        pluginManager.registerListener(this, new PlayerCountListener());
        pluginManager.registerListener(this, new ConnectListener());
        pluginManager.registerListener(this, new KickListener(this));
        pluginManager.registerListener(this, new JoinFailureListener());

        BridgeServer.getInstance().startBridge();
        BackendOnlineTracker.start(this);

        MessageUtils.INFO(ConfigManager.messages_logPluginEnabled());
    }

    @Override
    public void onDisable() {
        BridgeServer.getInstance().stopBridge();
        TrackCommand.getInstance().save();
        MessageUtils.INFO(ConfigManager.messages_logPluginDisabled());
    }

    private void createFolder(File folder) {
        if (!folder.exists() && !folder.mkdirs()) {
            MessageUtils.WARNING(ConfigManager.messages_logCreateFolderFailed()
                    .replace("%path%", folder.getAbsolutePath()));
        }
    }

    public static TorosamyBungeeTool getInstance() {
        return instance;
    }
}