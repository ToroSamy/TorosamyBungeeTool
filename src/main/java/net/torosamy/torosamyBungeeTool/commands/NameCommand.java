package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.message.MessageManager;
import net.torosamy.torosamyBungeeTool.player.PlayerTracker;

import java.util.Map;

public class NameCommand extends AdminCommand {

    public NameCommand() {
        super("name");
    }

    @Override
    public void execute(CommandSender commandSender, String[] strings) {
        if (!hasPermission(commandSender)) {
            deny(commandSender);
            return;
        }

        if (strings.length != 1 || strings[0].isEmpty()) {
            MessageManager.send(commandSender, "name-usage");
            return;
        }

        String option = strings[0];

        if ("look".equalsIgnoreCase(option)) {
            Map<String, Long> attempts = PlayerTracker.snapshot();

            if (attempts.isEmpty()) {
                MessageManager.send(commandSender, "name-look-empty");
                return;
            }

            attempts.forEach((name, time) ->
                    MessageManager.send(commandSender, "name-look-entry", "player", name, "time", time)
            );
            return;
        }

        if ("save".equalsIgnoreCase(option)) {
            PlayerTracker.save(TorosamyBungeeTool.getInstance());
            MessageManager.send(commandSender, "name-save-success");
            return;
        }

        MessageManager.send(commandSender, "name-usage");
    }
}
