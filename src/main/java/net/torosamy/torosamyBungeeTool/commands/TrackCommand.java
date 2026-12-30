package net.torosamy.torosamyBungeeTool.commands;

import net.md_5.bungee.api.CommandSender;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TrackCommand {
    private static final TrackCommand instance = new TrackCommand();

    /**
     * PreLoginEvent 在 Netty 线程触发, 命令线程会同时读取, 必须使用线程安全的 Map
     */
    private static final Map<String, Long> CONNECT_ATTEMPTS = new ConcurrentHashMap<>();

    private TrackCommand() {
    }

    public static TrackCommand getInstance() {
        return instance;
    }

    public void execute(CommandSender commandSender, String[] strings) {
        if (strings.length != 2) {
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_trackUsage());
            return;
        }

        String option = strings[1];

        if ("look".equalsIgnoreCase(option)) {
            look(commandSender);
            return;
        }

        if ("save".equalsIgnoreCase(option)) {
            save();
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_trackSaveSuccess());
            return;
        }

        MessageUtils.sendMessage(commandSender, ConfigManager.messages_trackUsage());
    }

    private void look(CommandSender commandSender) {
        if (CONNECT_ATTEMPTS.isEmpty()) {
            MessageUtils.sendMessage(commandSender, ConfigManager.messages_trackLookEmpty());
            return;
        }

        new LinkedHashMap<>(CONNECT_ATTEMPTS).forEach((name, time) -> {
            String message = ConfigManager.messages_trackLookEntry()
                    .replace("%player%", name)
                    .replace("%time%", String.valueOf(time));
            MessageUtils.sendMessage(commandSender, message);
        });
    }

    public static void record(String playerName) {
        CONNECT_ATTEMPTS.put(playerName, System.currentTimeMillis());
    }

    public static int size() {
        return CONNECT_ATTEMPTS.size();
    }


    public void save() {
        Map<String, Long> snapshot = new LinkedHashMap<>(CONNECT_ATTEMPTS);

        if (snapshot.isEmpty()) {
            return;
        }

        TorosamyBungeeTool plugin = TorosamyBungeeTool.getInstance();
        File logsDir = new File(plugin.getDataFolder(), "logs");

        if (!logsDir.exists() && !logsDir.mkdirs()) {
            MessageUtils.WARNING(ConfigManager.messages_logTrackFolderFailed()
                    .replace("%path%", logsDir.getAbsolutePath()));
            return;
        }

        List<String> result = new ArrayList<>(snapshot.size());

        snapshot.forEach((name, time) -> result.add(name + ":" + time));

        File logFile = new File(logsDir, UUID.randomUUID() + ".log");

        try {
            Files.write(
                    logFile.toPath(),
                    result,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException exception) {
            MessageUtils.WARNING(ConfigManager.messages_logTrackSaveFailed(), exception);
            return;
        }

        // 只移除本次已写出的记录, 期间新加入的玩家仍会保留
        snapshot.forEach(CONNECT_ATTEMPTS::remove);

        MessageUtils.INFO(ConfigManager.messages_logTrackSaved()
                .replace("%amount%", String.valueOf(snapshot.size()))
                .replace("%file%", logFile.getName()));
    }
}