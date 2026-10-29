package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.kick.KickSettings;
import net.torosamy.torosamyBungeeTool.message.MessageManager;
import net.torosamy.torosamyBungeeTool.motd.MotdManager;
import net.torosamy.torosamyBungeeTool.player.PlayerTracker;

/**
 * 主指令: /tbt [reload|status] (别名 torosamybungeetool)
 */
public class MainCommand extends AdminCommand {

    public MainCommand() {
        super("tbt", "torosamybungeetool");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!hasPermission(commandSender)) {
            deny(commandSender);
            return;
        }

        String option = strings.length == 0 ? "reload" : strings[0];

        if ("reload".equalsIgnoreCase(option)) {
            TorosamyBungeeTool.getInstance().reloadConfig();

            MessageManager.send(commandSender, "reload-success",
                    "motd_amount", MotdManager.amount(),
                    "kick_status", kickStatus(TorosamyBungeeTool.getInstance().getKickSettings()));
            return;
        }

        if ("status".equalsIgnoreCase(option)) {
            KickSettings kick = TorosamyBungeeTool.getInstance().getKickSettings();

            MessageManager.send(commandSender, "status-header");
            MessageManager.send(commandSender, "status-motd-amount", "motd_amount", MotdManager.amount());
            MessageManager.send(commandSender, "status-kick", "kick_status", kickStatus(kick));
            MessageManager.send(commandSender, "status-records", "records", PlayerTracker.size());
            return;
        }

        MessageManager.send(commandSender, "main-usage");
    }

    private static String kickStatus(KickSettings kick) {
        if (!kick.isEnabled()) {
            return MessageManager.format("kick-disabled");
        }

        return MessageManager.format("kick-enabled", "server", kick.getServerName());
    }
}
