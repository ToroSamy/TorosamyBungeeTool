package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.motd.MotdManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

public final class ReloadCommand {
    private static final ReloadCommand instance = new ReloadCommand();

    private ReloadCommand() {
    }

    public void execute(CommandSender commandSender, String[] strings) {
        ConfigManager.reload();
        MotdManager.load(ConfigManager.motds());

        String kickServerName = ConfigManager.kick_serverName();
        if (ConfigManager.kick_enabled()
                && TorosamyBungeeTool.getInstance().getProxy().getServerInfo(kickServerName) == null) {
            MessageUtils.WARNING(ConfigManager.messages_logKickServerNotFound()
                    .replace("%server%", kickServerName));
        }

        String message = ConfigManager.messages_reloadSuccess()
                .replace("%motd_amount%", String.valueOf(MotdManager.amount()))
                .replace("%kick_status%", StatusCommand.kickStatus());
        MessageUtils.sendMessage(commandSender, message);
    }

    public static ReloadCommand getInstance() {
        return instance;
    }
}