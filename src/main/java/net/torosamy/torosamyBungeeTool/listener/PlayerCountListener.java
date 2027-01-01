package net.torosamy.torosamyBungeeTool.listener;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.motd.BackendOnlineTracker;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * 覆盖 BungeeCord 对插件消息 PlayerCount 的响应,
 * 让 PlaceholderAPI 的 %bungee_total% 等占位符能包含子服假人数量.
 */
public final class PlayerCountListener implements Listener {

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!ConfigManager.onlineCount_includeFakePlayers()) {
            return;
        }
        if (!"BungeeCord".equals(event.getTag())) {
            return;
        }
        if (!(event.getSender() instanceof Server server) || !(event.getReceiver() instanceof ProxiedPlayer)) {
            return;
        }

        String subchannel;
        String target;
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(event.getData()))) {
            subchannel = in.readUTF();
            if (!"PlayerCount".equals(subchannel)) {
                return;
            }
            target = in.readUTF();
        } catch (IOException exception) {
            return;
        }

        int count;
        if ("ALL".equals(target)) {
            count = BackendOnlineTracker.isAvailable()
                    ? BackendOnlineTracker.getOnline()
                    : ProxyServer.getInstance().getOnlineCount();
        } else {
            int tracked = BackendOnlineTracker.getServerOnline(target);
            if (tracked >= 0) {
                count = tracked;
            } else {
                ServerInfo serverInfo = ProxyServer.getInstance().getServerInfo(target);
                count = serverInfo == null ? 0 : serverInfo.getPlayers().size();
            }
        }

        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeUTF("PlayerCount");
            out.writeUTF(target);
            out.writeInt(count);
            out.flush();
            server.sendData("BungeeCord", bytes.toByteArray());
        } catch (IOException ignored) {
        }

        event.setCancelled(true);
    }
}
