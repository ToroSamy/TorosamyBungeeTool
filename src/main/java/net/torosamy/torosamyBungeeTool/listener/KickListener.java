package net.torosamy.torosamyBungeeTool.listener;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.ServerKickEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.kick.KickSettings;

/**
 * 原 BungeeKick 插件功能: 玩家被某个子服踢出时, 改为转送到配置的目标服务器.
 */
public class KickListener implements Listener {
    private final TorosamyBungeeTool plugin;

    /**
     * 上一次告警过的目标服务器名, 用于避免刷屏
     */
    private String warnedServerName;

    public KickListener(TorosamyBungeeTool plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerKick(ServerKickEvent event) {
        KickSettings settings = plugin.getKickSettings();

        if (!settings.isEnabled()) {
            return;
        }

        ServerInfo target = plugin.getProxy().getServerInfo(settings.getServerName());

        if (target == null) {
            warnMissingServer(settings.getServerName());
            return;
        }

        warnedServerName = null;

        ProxiedPlayer player = event.getPlayer();

        if (player == null) {
            return;
        }

        // 从目标服务器被踢出时不再转送, 否则会形成无限重连
        if (target.equals(resolveKickedFrom(event))) {
            return;
        }

        event.setCancelled(true);
        event.setCancelServer(target);

        if (!settings.isShowKickMessage()) {
            return;
        }

        String message = ChatColor.translateAlternateColorCodes('&', settings.getKickMessage()) + kickReason(event.getReason());
        player.sendMessage(TextComponent.fromLegacy(message));
    }

    private ServerInfo resolveKickedFrom(ServerKickEvent event) {
        ServerInfo kickedFrom = event.getKickedFrom();

        if (kickedFrom != null) {
            return kickedFrom;
        }

        Server server = event.getPlayer().getServer();

        return server == null ? null : server.getInfo();
    }

    private static String kickReason(BaseComponent reason) {
        if (reason == null) {
            return "";
        }

        return ChatColor.stripColor(BaseComponent.toLegacyText(reason)).trim();
    }

    private void warnMissingServer(String serverName) {
        if (serverName.equals(warnedServerName)) {
            return;
        }

        warnedServerName = serverName;
        plugin.getLogger().warning("kick.server-name 指向的服务器不存在: " + serverName + ", 已跳过本次转送");
    }
}
