package net.torosamy.torosamyBungeeTool.player;

import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;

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
import java.util.logging.Level;

/**
 * 记录尝试连接代理的玩家名与时间, 可导出为日志文件.
 */
public final class PlayerTracker {
    /**
     * PreLoginEvent 在 Netty 线程触发, 命令线程会同时读取, 必须使用线程安全的 Map
     */
    private static final Map<String, Long> CONNECT_ATTEMPTS = new ConcurrentHashMap<>();

    private PlayerTracker() {
    }

    public static void record(String playerName) {
        CONNECT_ATTEMPTS.put(playerName, System.currentTimeMillis());
    }

    public static int size() {
        return CONNECT_ATTEMPTS.size();
    }

    public static Map<String, Long> snapshot() {
        return new LinkedHashMap<>(CONNECT_ATTEMPTS);
    }

    /**
     * 把当前记录写入 logs/&lt;uuid&gt;.log, 成功后清除已写出的记录 (写失败则保留).
     */
    public static void save(TorosamyBungeeTool plugin) {
        Map<String, Long> snapshot = snapshot();

        if (snapshot.isEmpty()) {
            return;
        }

        File logsDir = new File(plugin.getDataFolder(), "logs");

        if (!logsDir.exists() && !logsDir.mkdirs()) {
            plugin.getLogger().warning("无法创建日志文件夹: " + logsDir.getAbsolutePath());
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
            plugin.getLogger().log(Level.WARNING, "保存玩家记录失败", exception);
            return;
        }

        // 只移除本次已写出的记录, 期间新加入的玩家仍会保留
        snapshot.forEach(CONNECT_ATTEMPTS::remove);

        plugin.getLogger().info("已将 " + snapshot.size() + " 名玩家记录写入 " + logFile.getName());
    }
}
