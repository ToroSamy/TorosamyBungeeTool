package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.util.Locale;

public class AdminCommand extends Command {
    public AdminCommand() {
        super("torosamybungeetool", null, "tbt");
    }

    @Override
    public void execute(CommandSender commandSender, String[] params) {
        if (!commandSender.hasPermission(ConfigManager.adminPermission())) {
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_noPermission());
            return;
        }

        if (params.length == 0 || "help".equalsIgnoreCase(params[0])) {
            help(commandSender);
            return;
        }

        switch (params[0].toLowerCase(Locale.ROOT)) {
            case "connect" -> ConnectCommand.getInstance().execute(commandSender, params);
            case "track" -> TrackCommand.getInstance().execute(commandSender, params);
            case "status" -> StatusCommand.getInstance().execute(commandSender, params);
            case "reload" -> ReloadCommand.getInstance().execute(commandSender, params);
            default -> help(commandSender);
        }
    }

    private void help(CommandSender commandSender) {
        for (String message : ConfigManager.help()) {
            MessageUtils.sendMessage(commandSender, message);
        }
    }
}
