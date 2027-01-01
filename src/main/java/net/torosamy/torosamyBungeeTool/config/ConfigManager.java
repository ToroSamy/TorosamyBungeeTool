package net.torosamy.torosamyBungeeTool.config;

import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public final class ConfigManager {
    private static final String FILE_NAME = "config.yml";

    private static Configuration CONFIG = new Configuration();

    private ConfigManager() {
    }

    public static void reload() {
        try {
            CONFIG = ConfigurationProvider.getProvider(YamlConfiguration.class).load(saveDefault());
        } catch (IOException | RuntimeException exception) {
            MessageUtils.SEVERE(messages_logConfigLoadFailed(), exception);
            CONFIG = new Configuration();
        }
    }

    public static boolean bridge_enabled() {
        return CONFIG.getBoolean("bridge.enabled", true);
    }

    public static String bridge_bind() {
        return CONFIG.getString("bridge.bind", "0.0.0.0");
    }

    public static int bridge_port() {
        return CONFIG.getInt("bridge.port", 25566);
    }

    public static String bridge_token() {
        return CONFIG.getString("bridge.token", "test-bridge-token");
    }

    public static int bridge_maxConnections() {
        return CONFIG.getInt("bridge.max-connections", 1);
    }

    public static int bridge_pingIntervalSeconds() {
        return CONFIG.getInt("bridge.ping-interval-seconds", 30);
    }

    public static int bridge_maxMessageBytes() {
        return CONFIG.getInt("bridge.max-message-bytes", 65536);
    }

    public static int bridge_requestRateLimit() {
        return CONFIG.getInt("bridge.request-rate-limit", 20);
    }

    public static Configuration motds() {
        return CONFIG.getSection("motds");
    }

    public static boolean onlineCount_includeFakePlayers() {
        return CONFIG.getBoolean("online-count.include-fake-players", true);
    }

    public static boolean kick_enabled() {
        return CONFIG.getBoolean("kick.enabled", true);
    }

    public static String kick_serverName() {
        return CONFIG.getString("kick.server-name", "lobby");
    }

    public static boolean kick_showKickMessage() {
        return CONFIG.getBoolean("kick.show-kick-message", true);
    }

    public static String kick_kickMessage() {
        return CONFIG.getString("kick.kick-message", "&6你已被踢出! 原因:&4 ");
    }

    public static boolean joinFailure_enabled() {
        return CONFIG.getBoolean("join-failure.enabled", true);
    }

    public static String joinFailure_message() {
        return CONFIG.getString("join-failure.message", "&c加入失败, 请前往官网 https://www.bitlie.net 联系我们!");
    }

    public static String adminPermission() {
        return CONFIG.getString("admin-permission", "torosamybungeetool.admin");
    }

    public static List<String> help() {
        return CONFIG.getStringList("messages.help");
    }

    public static String messages_noPermission() {
        return CONFIG.getString("messages.no-permission", "&b[服务器娘]&c你没有权限执行该指令");
    }



    public static String messages_reloadSuccess() {
        return CONFIG.getString("messages.reload-success", "&b[服务器娘]&a配置已重载: &e%motd_amount% &a个 MOTD, 踢出转送 %kick_status%");
    }

    public static List<String> messages_status() {
        return CONFIG.getStringList("messages.status");
    }

    public static String messages_kickEnabled() {
        return CONFIG.getString("messages.kick-enabled", "&a已开启 &7-> &e%server%");
    }

    public static String messages_kickDisabled() {
        return CONFIG.getString("messages.kick-disabled", "&c已关闭");
    }

    public static String messages_connectUsage() {
        return CONFIG.getString("messages.connect-usage", "&b[服务器娘]&c指令正确用法: &econnect <server_name> <player_name>");
    }

    public static String messages_connectServerNotFound() {
        return CONFIG.getString("messages.connect-server-not-found", "&b[服务器娘]&c未查询到该子服务器");
    }

    public static String messages_connectPlayerNotFound() {
        return CONFIG.getString("messages.connect-player-not-found", "&b[服务器娘]&c未查询到该玩家或玩家不在线");
    }

    public static String messages_connectSending() {
        return CONFIG.getString("messages.connect-sending", "&b[服务器娘]&a正在将 &e%player% &a发送到 &e%server%");
    }

    public static String messages_trackUsage() {
        return CONFIG.getString("messages.track-usage", "&b[服务器娘]&c指令正确用法: &etbt track save|look");
    }

    public static String messages_trackLookEmpty() {
        return CONFIG.getString("messages.track-look-empty", "&b[服务器娘]&e目前没有记录到尝试连接的玩家");
    }

    public static String messages_trackLookEntry() {
        return CONFIG.getString("messages.track-look-entry", "&b[服务器娘]&e%player%&7: &f%time%");
    }

    public static String messages_trackSaveSuccess() {
        return CONFIG.getString("messages.track-save-success", "&b[服务器娘]&a已把当前记录导出到 logs 目录");
    }

    public static String messages_motdEmpty() {
        return CONFIG.getString("messages.motd-empty", "<red>TorosamyBungeeTool: 未找到可用的 MOTD 配置");
    }

    public static String messages_logPluginEnabled() {
        return CONFIG.getString("messages.log.plugin-enabled", "TorosamyBungeeTool 已启用!");
    }

    public static String messages_logPluginDisabled() {
        return CONFIG.getString("messages.log.plugin-disabled", "TorosamyBungeeTool 已禁用!");
    }

    public static String messages_logCreateFolderFailed() {
        return CONFIG.getString("messages.log.create-folder-failed", "无法创建文件夹: %path%");
    }

    public static String messages_logConfigLoadFailed() {
        return CONFIG.getString("messages.log.config-load-failed", "读取配置文件 config.yml 失败, 将使用空配置");
    }

    public static String messages_logDefaultConfigMissing() {
        return CONFIG.getString("messages.log.default-config-missing", "插件内缺少默认配置文件 %file%");
    }

    public static String messages_logDefaultConfigSaveFailed() {
        return CONFIG.getString("messages.log.default-config-save-failed", "保存默认配置文件失败");
    }

    public static String messages_logConnectMissingName() {
        return CONFIG.getString("messages.log.connect-missing-name", "can not find player name");
    }

    public static String messages_logConnectAttempt() {
        return CONFIG.getString("messages.log.connect-attempt", "%player% try to connect server...");
    }

    public static String messages_logBridgeTokenEmpty() {
        return CONFIG.getString("messages.log.bridge-token-empty", "bridge.token 为空，桥接服务未启动");
    }

    public static String messages_logBridgeStarted() {
        return CONFIG.getString("messages.log.bridge-started", "桥接 WS 服务已启动: %address%");
    }

    public static String messages_logBridgeUnauthorized() {
        return CONFIG.getString("messages.log.bridge-unauthorized", "拒绝未授权桥接连接: %address%");
    }

    public static String messages_logBridgeConnected() {
        return CONFIG.getString("messages.log.bridge-connected", "机器人已连接: %address%");
    }

    public static String messages_logBridgeBackendConnected() {
        return CONFIG.getString("messages.log.bridge-backend-connected", "子服桥接已连接: %address%");
    }

    public static String messages_logBridgeBackendClosed() {
        return CONFIG.getString("messages.log.bridge-backend-closed", "子服桥接连接关闭: %address%");
    }

    public static String messages_logBridgeClosed() {
        return CONFIG.getString("messages.log.bridge-closed", "桥接连接关闭: code=%code% reason=%reason% remote=%remote%");
    }

    public static String messages_logBridgeError() {
        return CONFIG.getString("messages.log.bridge-error", "桥接 WS 错误: %address% %error%");
    }

    public static String messages_logBridgeStopFailed() {
        return CONFIG.getString("messages.log.bridge-stop-failed", "关闭桥接服务失败: %error%");
    }

    public static String messages_logBridgeSendFailed() {
        return CONFIG.getString("messages.log.bridge-send-failed", "发送 WS 消息失败: %error%");
    }

    public static String messages_logJoinFailureInterceptFailed() {
        return CONFIG.getString("messages.log.join-failure-intercept-failed", "无法接管玩家连接通道, 进服失败统一提示将不可用");
    }

    public static String messages_logKickServerNotFound() {
        return CONFIG.getString("messages.log.kick-server-not-found", "kick.server-name 指向的服务器不存在: %server%, 踢出转送将不会生效");
    }

    public static String messages_logMotdParseFailed() {
        return CONFIG.getString("messages.log.motd-parse-failed", "MOTD 文本解析失败: %message%");
    }

    public static String messages_logMotdFaviconFolderFailed() {
        return CONFIG.getString("messages.log.motd-favicon-folder-failed", "无法创建图标文件夹: %path%");
    }

    public static String messages_logMotdFaviconMissing() {
        return CONFIG.getString("messages.log.motd-favicon-missing", "图标文件不存在: %path%");
    }

    public static String messages_logMotdFaviconInvalid() {
        return CONFIG.getString("messages.log.motd-favicon-invalid", "无法读取图标文件(格式不支持): %file%");
    }

    public static String messages_logMotdFaviconSize() {
        return CONFIG.getString("messages.log.motd-favicon-size", "图标必须是 64x64 像素: %file% (当前 %width%x%height%)");
    }

    public static String messages_logMotdFaviconLoadFailed() {
        return CONFIG.getString("messages.log.motd-favicon-load-failed", "加载图标失败: %file%");
    }

    public static String messages_logMotdLoadFailed() {
        return CONFIG.getString("messages.log.motd-load-failed", "加载 MOTD [%key%] 失败, 已跳过");
    }

    public static String messages_logMotdEmptyConfig() {
        return CONFIG.getString("messages.log.motd-empty-config", "未找到有效的 MOTD 配置, 请检查 config.yml 的 motds 段");
    }

    public static String messages_logTrackFolderFailed() {
        return CONFIG.getString("messages.log.track-folder-failed", "无法创建日志文件夹: %path%");
    }

    public static String messages_logTrackSaveFailed() {
        return CONFIG.getString("messages.log.track-save-failed", "保存玩家记录失败");
    }

    public static String messages_logTrackSaved() {
        return CONFIG.getString("messages.log.track-saved", "已将 %amount% 名玩家记录写入 %file%");
    }

    private static File saveDefault() {
        File folder = TorosamyBungeeTool.getInstance().getDataFolder();
        File file = new File(folder, FILE_NAME);

        if (file.exists()) {
            return file;
        }

        try (InputStream inputStream = TorosamyBungeeTool.getInstance().getResourceAsStream(FILE_NAME)) {
            if (inputStream == null) {
                MessageUtils.INFO(messages_logDefaultConfigMissing().replace("%file%", FILE_NAME));
                return file;
            }

            Files.copy(inputStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            MessageUtils.SEVERE(messages_logDefaultConfigSaveFailed(), exception);
        }

        return file;
    }
}