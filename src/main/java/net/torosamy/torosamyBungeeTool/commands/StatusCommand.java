package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.motd.MotdManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

public final class StatusCommand {
    private static final StatusCommand instance = new StatusCommand();

    private StatusCommand() {
    }

    public void execute(CommandSender commandSender, String[] strings) {
        String kickStatus = kickStatus();
        for (String line : ConfigManager.messages_status()) {
            String message = line
                    .replace("%motd_amount%", String.valueOf(MotdManager.amount()))
                    .replace("%kick_status%", kickStatus)
                    .replace("%records%", String.valueOf(TrackCommand.size()));
            MessageUtils.sendMessage(commandSender, message);
        }
    }

    public static String kickStatus() {
        if (!ConfigManager.kick_enabled()) {
            return ConfigManager.messages_kickDisabled();
        }

        return ConfigManager.messages_kickEnabled().replace("%server%", ConfigManager.kick_serverName());
    }

    public static StatusCommand getInstance() {
        return instance;
    }
}
