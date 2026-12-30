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
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

public class KickListener implements Listener {
    private final TorosamyBungeeTool plugin;

    private String warnedServerName;

    public KickListener(TorosamyBungeeTool plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerKick(ServerKickEvent event) {
        if (!ConfigManager.kick_enabled()) {
            return;
        }

        String serverName = ConfigManager.kick_serverName();
        ServerInfo target = plugin.getProxy().getServerInfo(serverName);

        if (target == null) {
            warnMissingServer(serverName);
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

        if (!ConfigManager.kick_showKickMessage()) {
            return;
        }

        String message = ChatColor.translateAlternateColorCodes('&', ConfigManager.kick_kickMessage()) + kickReason(event.getReason());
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
        MessageUtils.WARNING(ConfigManager.messages_logKickServerNotFound()
                .replace("%server%", serverName));
    }
}
