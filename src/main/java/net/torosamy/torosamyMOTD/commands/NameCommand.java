package net.torosamy.torosamyMOTD.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;
import net.torosamy.torosamyMOTD.TorosamyMOTD;
import net.torosamy.torosamyMOTD.api.TorosamyMotdAPI;
import net.torosamy.torosamyMOTD.listener.ProxyListener;

public class NameCommand extends Command {
    public NameCommand() {
        super("name");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (strings.length != 1) {
            TorosamyMOTD.getInstance().getLogger().info(
                    "§b[服务器娘]§c指令正确用法: §ename save|look"
            );
            return;
        }

        String option = strings[0];

        if (option == null || option.isEmpty()) {
            TorosamyMOTD.getInstance().getLogger().info(
                    "§b[服务器娘]§c指令正确用法: §ename save|look"
            );
            return;
        }
        
        if ("look".equals(option)) {
            ProxyListener.connectPlayer.forEach((name, time)-> {
                ProxyServer.getInstance().getLogger().info(name + ":" + time);
            });
            return;
        }
        
        if ("save".equals(option)) {
            TorosamyMotdAPI.savePlayerNames();
            ProxyServer.getInstance().getLogger().info("§b[服务器娘]§a成功将目前尝试加入过服务器的玩家保存进新文件");
            return;
        }

        TorosamyMOTD.getInstance().getLogger().info(
                "§b[服务器娘]§c指令正确用法: §ename save|look"
        );
    }
}
