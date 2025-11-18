package net.torosamy.torosamyMOTD.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.torosamy.torosamyMOTD.TorosamyMOTD;
import net.torosamy.torosamyMOTD.api.TorosamyMotdAPI;

public class ReloadCommand extends Command {
    public ReloadCommand() {
        super("motd");
    }
    
    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        TorosamyMotdAPI.loadConfig();
        TorosamyMOTD.getInstance().getLogger().info(
                "§b[服务器娘]§a插件 §eTorosamyMOTD §a成功加载§e " + TorosamyMotdAPI.motdAmount() + " §a个MOTD"
        );
    }
}
