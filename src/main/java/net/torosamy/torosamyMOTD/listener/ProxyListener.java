package net.torosamy.torosamyMOTD.listener;

import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.event.ProxyPingEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyMOTD.api.TorosamyMotdAPI;
import net.torosamy.torosamyMOTD.motd.MOTD;
import net.kyori.adventure.text.serializer.bungeecord.BungeeComponentSerializer;

import java.util.*;

public class ProxyListener implements Listener {
    public final static Map<String, Long> connectPlayer = new HashMap<>();

    @EventHandler
    public void onServerConnect(PreLoginEvent event) {
        String playerName = event.getConnection().getName();

        if (playerName == null) {
            ProxyServer.getInstance().getLogger().info("can not find player name");
            return;
        }

        ProxyServer.getInstance().getLogger().info(playerName + " try to connect server...");
        connectPlayer.put(playerName, System.currentTimeMillis());
    }
    
    @EventHandler
    public void onProxyPing(ProxyPingEvent event) {
        ServerPing ping = event.getResponse();
        
        MOTD motd = TorosamyMotdAPI.getRandomMOTD();
        
        if (motd == null) {
            return;
        }
        
        ping.setDescriptionComponent(BungeeComponentSerializer.get().serialize(motd.getInfo())[0]);
        
        Favicon favicon = motd.getFavicon();
        if (favicon != null) {
            ping.setFavicon(favicon);
        }

        Integer max = motd.getMax();
        if (max != -1) {
            ping.getPlayers().setMax(max);
        }

        Integer online = motd.getOnline();
        if (online != -1) {
            ping.getPlayers().setOnline(online);
        }
        
        String version = motd.getVersion();
        if (version != null) {
            ping.getVersion().setName(version);
        }

        List<String> sample = motd.getSample();
        if (!sample.isEmpty()) {
            ServerPing.PlayerInfo[] result = new ServerPing.PlayerInfo[sample.size()];

            for (int i = 0; i < sample.size(); i++) {
                String it = sample.get(i);
                
                ServerPing.PlayerInfo playerInfo = new ServerPing.PlayerInfo(
                        it, 
                        String.valueOf(i)
                );
                result[i] = playerInfo;
            }
            
            ping.getPlayers().setSample(result);
        }

        event.setResponse(ping);
    }

}