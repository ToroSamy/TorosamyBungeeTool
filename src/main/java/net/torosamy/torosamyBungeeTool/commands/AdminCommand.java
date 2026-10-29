package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.message.MessageManager;

/**
 * 带权限校验的命令基类.
 */
public abstract class AdminCommand extends Command {

    protected AdminCommand(String name, String... aliases) {
        super(name, null, aliases);
    }

    @Override
    public boolean hasPermission(CommandSender sender) {
        return sender.hasPermission(TorosamyBungeeTool.PERMISSION);
    }

    protected static void deny(CommandSender sender) {
        MessageManager.send(sender, "no-permission");
    }
}
