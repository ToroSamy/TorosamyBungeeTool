package net.torosamy.torosamyBungeeTool.listener;

import net.kyori.adventure.text.serializer.bungeecord.BungeeComponentSerializer;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.event.EventPriority;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.motd.BackendOnlineTracker;
import net.torosamy.torosamyBungeeTool.motd.Motd;
import net.torosamy.torosamyBungeeTool.motd.MotdManager;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

public class PingListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onProxyPing(ProxyPingEvent event) {
        ServerPing ping = event.getResponse();

        Motd motd = MotdManager.getRandomMotd();

        if (ping == null || motd == null) {
            return;
        }

        ping.setDescriptionComponent(BungeeComponentSerializer.get().serialize(motd.getInfo())[0]);

        Favicon favicon = motd.getFavicon();
        if (favicon != null) {
            ping.setFavicon(favicon);
        }

        boolean includeFakePlayers = ConfigManager.onlineCount_includeFakePlayers();
        ServerPing.Players players = ping.getPlayers();
        if (players == null && (motd.getMax() >= 0 || motd.getOnline() >= 0
                || (includeFakePlayers && BackendOnlineTracker.isAvailable()))) {
            players = new ServerPing.Players(0, 0, null);
            ping.setPlayers(players);
        }
        if (players != null) {
            if (motd.getMax() >= 0) {
                players.setMax(motd.getMax());
            }

            if (motd.getOnline() >= 0) {
                players.setOnline(motd.getOnline());
            } else if (includeFakePlayers && BackendOnlineTracker.isAvailable()) {
                players.setOnline(BackendOnlineTracker.getOnline());
            }

            List<String> sample = motd.getSample();
            if (!sample.isEmpty()) {
                ServerPing.PlayerInfo[] result = new ServerPing.PlayerInfo[sample.size()];

                for (int i = 0; i < sample.size(); i++) {
                    result[i] = new ServerPing.PlayerInfo(sample.get(i), sampleUuid(i));
                }

                players.setSample(result);
            }
        }

        ServerPing.Protocol protocol = ping.getVersion();
        String version = motd.getVersion();
        if (protocol != null && version != null && !version.isEmpty()) {
            protocol.setName(version);
        }

        event.setResponse(ping);
    }

    private static UUID sampleUuid(int index) {
        return UUID.nameUUIDFromBytes(("TorosamyBungeeTool-Sample-" + index).getBytes(StandardCharsets.UTF_8));
    }
}
