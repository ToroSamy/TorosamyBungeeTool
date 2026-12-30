package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

public final class ConnectCommand {
    private static final ConnectCommand instance = new ConnectCommand();

    private ConnectCommand() {
    }

    public void execute(CommandSender commandSender, String[] strings) {
        if (strings.length != 3) {
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_connectUsage());
            return;
        }

        ServerInfo serverInfo = TorosamyBungeeTool.getInstance().getProxy().getServerInfo(strings[1]);

        if (serverInfo == null) {
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_connectServerNotFound());
            return;
        }

        ProxiedPlayer player = TorosamyBungeeTool.getInstance().getProxy().getPlayer(strings[2]);

        if (player == null || !player.isConnected()) {
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_connectPlayerNotFound());
            return;
        }

        String message = ConfigManager.messages_connectSending()
                .replace("%player%", player.getName())
                .replace("%server%", serverInfo.getName());
        MessageUtils.sendMessage(commandSender, message);

        player.connect(serverInfo);
    }

    public static ConnectCommand getInstance() {
        return instance;
    }
}
