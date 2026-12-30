package net.torosamy.torosamyBungeeTool.listener;

import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import net.torosamy.torosamyBungeeTool.bridge.BridgeServer;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.nio.charset.StandardCharsets;

public final class BridgeListener implements Listener {
    private static final int MAX_PLUGIN_MESSAGE_BYTES = 32767;

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!ConfigManager.bridge_enabled()) {
            return;
        }
        String channel = ConfigManager.bridge_channel();
        if (channel == null || !channel.equals(event.getTag())) {
            return;
        }
        if (!(event.getSender() instanceof Server)) {
            return;
        }
        event.setCancelled(true);

        byte[] raw = event.getData();

        if (raw == null || raw.length == 0 || raw.length > MAX_PLUGIN_MESSAGE_BYTES) {
            String message = ConfigManager.messages_logBridgeInvalidPluginMessage()
                    .replace("%length%", String.valueOf(raw == null ? 0 : raw.length));
            MessageUtils.WARNING(message);
            return;
        }

        BridgeServer.getInstance().sendRaw(new String(raw, StandardCharsets.UTF_8));
    }
}
