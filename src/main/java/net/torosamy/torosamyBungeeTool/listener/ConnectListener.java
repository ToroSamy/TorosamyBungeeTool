package net.torosamy.torosamyBungeeTool.listener;

import com.google.gson.JsonObject;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyBungeeTool.bridge.BridgeServer;
import net.torosamy.torosamyBungeeTool.commands.TrackCommand;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

public class ConnectListener implements Listener {

    @EventHandler
    public void onPreLogin(PreLoginEvent event) {
        PendingConnection connection = event.getConnection();
        String playerName = connection == null ? null : connection.getName();

        if (playerName == null || playerName.isEmpty()) {
            MessageUtils.INFO(ConfigManager.messages_logConnectMissingName());
            return;
        }

        MessageUtils.INFO(ConfigManager.messages_logConnectAttempt().replace("%player%", playerName));
        TrackCommand.record(playerName);
        bungee(playerName);
    }

    private void bungee(String playerName) {
        if (!ConfigManager.bridge_enabled()) {
            return;
        }

        JsonObject params = new JsonObject();
        params.addProperty("player", playerName);

        JsonObject root = new JsonObject();
        root.addProperty("plugin", "TorosamyBungeeTool:PreLoginEvent");
        root.add("params", params);

        BridgeServer.getInstance().sendRaw(root.toString());
    }
}
