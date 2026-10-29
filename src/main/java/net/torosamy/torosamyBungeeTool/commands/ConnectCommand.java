package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.message.MessageManager;

public class ConnectCommand extends AdminCommand {

    public ConnectCommand() {
        super("connect");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!hasPermission(commandSender)) {
            deny(commandSender);
            return;
        }

        if (strings.length != 2 || strings[0].isEmpty()) {
            MessageManager.send(commandSender, "connect-usage");
            return;
        }

        ServerInfo serverInfo = TorosamyBungeeTool.getInstance().getProxy().getServerInfo(strings[0]);

        if (serverInfo == null) {
            MessageManager.send(commandSender, "connect-server-not-found");
            return;
        }

        ProxiedPlayer player = TorosamyBungeeTool.getInstance().getProxy().getPlayer(strings[1]);

        if (player == null || !player.isConnected()) {
            MessageManager.send(commandSender, "connect-player-not-found");
            return;
        }

        MessageManager.send(commandSender, "connect-sending",
                "player", player.getName(),
                "server", serverInfo.getName());
        player.connect(serverInfo);
    }
}
