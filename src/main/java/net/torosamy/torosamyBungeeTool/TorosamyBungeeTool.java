package net.torosamy.torosamyBungeeTool;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.PluginManager;
import net.md_5.bungee.config.Configuration;
import net.torosamy.torosamyBungeeTool.commands.ConnectCommand;
import net.torosamy.torosamyBungeeTool.commands.MainCommand;
import net.torosamy.torosamyBungeeTool.commands.NameCommand;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.joinfailure.JoinFailureListener;
import net.torosamy.torosamyBungeeTool.joinfailure.JoinFailureSettings;
import net.torosamy.torosamyBungeeTool.kick.KickSettings;
import net.torosamy.torosamyBungeeTool.listener.ConnectListener;
import net.torosamy.torosamyBungeeTool.listener.KickListener;
import net.torosamy.torosamyBungeeTool.listener.PingListener;
import net.torosamy.torosamyBungeeTool.message.MessageManager;
import net.torosamy.torosamyBungeeTool.motd.MotdManager;
import net.torosamy.torosamyBungeeTool.player.PlayerTracker;

import java.io.File;

public final class TorosamyBungeeTool extends Plugin {
    public static final String PERMISSION = "torosamybungeetool.admin";

    private static TorosamyBungeeTool instance;

    private volatile KickSettings kickSettings = KickSettings.disabled();

    private volatile JoinFailureSettings joinFailureSettings = JoinFailureSettings.disabled();

    @Override
    public void onEnable() {
        instance = this;

        createFolder(getDataFolder());
        createFolder(new File(getDataFolder(), "logs"));

        reloadConfig();

        PluginManager pluginManager = getProxy().getPluginManager();
        pluginManager.registerCommand(this, new MainCommand());
        pluginManager.registerCommand(this, new ConnectCommand());
        pluginManager.registerCommand(this, new NameCommand());

        pluginManager.registerListener(this, new PingListener());
        pluginManager.registerListener(this, new ConnectListener());
        pluginManager.registerListener(this, new KickListener(this));
        pluginManager.registerListener(this, new JoinFailureListener());

        getLogger().info("TorosamyBungeeTool 已启用!");
    }

    @Override
    public void onDisable() {
        PlayerTracker.save(this);
        getLogger().info("TorosamyBungeeTool 已禁用!");
    }

    public void reloadConfig() {
        Configuration configuration = ConfigManager.load(this);

        MessageManager.load(configuration);

        MotdManager.load(configuration.getSection("motds"));

        KickSettings loaded = KickSettings.from(configuration.getSection("kick"));
        this.kickSettings = loaded;

        this.joinFailureSettings = JoinFailureSettings.from(configuration.getSection("join-failure"));

        if (loaded.isEnabled() && getProxy().getServerInfo(loaded.getServerName()) == null) {
            getLogger().warning(
                    "kick.server-name 指向的服务器不存在: " + loaded.getServerName() + ", 踢出转送将不会生效"
            );
        }

        getLogger().info(
                "配置加载完成: " + MotdManager.amount() + " 个 MOTD, 踢出转送 "
                        + (loaded.isEnabled() ? "已开启 -> " + loaded.getServerName() : "已关闭")
                        + ", 进服失败统一提示 " + (joinFailureSettings.isEnabled() ? "已开启" : "已关闭")
        );
    }

    private void createFolder(File folder) {
        if (!folder.exists() && !folder.mkdirs()) {
            getLogger().warning("无法创建文件夹: " + folder.getAbsolutePath());
        }
    }

    public KickSettings getKickSettings() {
        return kickSettings;
    }

    public JoinFailureSettings getJoinFailureSettings() {
        return joinFailureSettings;
    }

    public static void sendMessage(CommandSender sender, String legacyMessage) {
        sender.sendMessage(TextComponent.fromLegacy(legacyMessage));
    }

    public static TorosamyBungeeTool getInstance() {
        return instance;
    }
}
