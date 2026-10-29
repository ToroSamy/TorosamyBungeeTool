package net.torosamy.torosamyBungeeTool.listener;

import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.player.PlayerTracker;

public class ConnectListener implements Listener {

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        PendingConnection connection = event.getConnection();
        String playerName = connection == null ? null : connection.getName();

        if (playerName == null || playerName.isEmpty()) {
            TorosamyBungeeTool.getInstance().getLogger().info("can not find player name");
            return;
        }

        TorosamyBungeeTool.getInstance().getLogger().info(playerName + " try to connect server...");
        PlayerTracker.record(playerName);
    }
}
