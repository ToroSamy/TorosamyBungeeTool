package net.torosamy.torosamyMOTD.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.torosamy.torosamyMOTD.TorosamyMOTD;

public class ConnectCommand extends Command {
    public ConnectCommand() {
        super("connect");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (strings.length != 2) {
            TorosamyMOTD.getInstance().getLogger().info(
                    "§b[服务器娘]§c指令正确用法: §econnect <server_name> <player_name>"
            );
            return;
        }

        String serverName = strings[0];
        
        if (serverName == null || serverName.isEmpty()) {
            TorosamyMOTD.getInstance().getLogger().info(
                    "§b[服务器娘]§c指令正确用法: §econnect <server_name> <player_name>"
            );
            return;
        }

        ServerInfo serverInfo = TorosamyMOTD.getInstance().getProxy().getServerInfo(serverName);
        
        if (serverInfo == null) {
            TorosamyMOTD.getInstance().getLogger().info(
                    "§b[服务器娘]§c未查询到该子服务器"
            );
            return;
        }

        String playerName = strings[1];
        ProxiedPlayer player = TorosamyMOTD.getInstance().getProxy().getPlayer(playerName);
        if (player == null || !player.isConnected()) {
            TorosamyMOTD.getInstance().getLogger().info(
                    "§b[服务器娘]§c未查询到该玩家或玩家不在线"
            );
            return;
        }
        
        player.connect(serverInfo);
    }
}