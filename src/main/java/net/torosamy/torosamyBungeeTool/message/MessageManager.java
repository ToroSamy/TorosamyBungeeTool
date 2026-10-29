package net.torosamy.torosamyBungeeTool.message;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.config.Configuration;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * config.yml 中的 messages 段, 管理所有玩家可见的提示文本.
 */
public final class MessageManager {
    public static final String SECTION = "messages";

    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();

    static {
        DEFAULTS.put("no-permission", "&b[服务器娘]&c你没有权限执行该指令");

        DEFAULTS.put("main-usage", "&b[服务器娘]&c指令正确用法: &e/tbt reload &7或 &e/tbt status");
        DEFAULTS.put("reload-success", "&b[服务器娘]&a配置已重载: &e%motd_amount% &a个 MOTD, 踢出转送 %kick_status%");
        DEFAULTS.put("status-header", "&b[服务器娘]&a当前状态:");
        DEFAULTS.put("status-motd-amount", "&7- MOTD 数量: &f%motd_amount%");
        DEFAULTS.put("status-kick", "&7- 踢出转送: &f%kick_status%");
        DEFAULTS.put("status-records", "&7- 未导出的连接记录: &f%records%");
        DEFAULTS.put("kick-enabled", "&a已开启 &7-> &e%server%");
        DEFAULTS.put("kick-disabled", "&c已关闭");

        DEFAULTS.put("connect-usage", "&b[服务器娘]&c指令正确用法: &econnect <server_name> <player_name>");
        DEFAULTS.put("connect-server-not-found", "&b[服务器娘]&c未查询到该子服务器");
        DEFAULTS.put("connect-player-not-found", "&b[服务器娘]&c未查询到该玩家或玩家不在线");
        DEFAULTS.put("connect-sending", "&b[服务器娘]&a正在将 &e%player% &a发送到 &e%server%");

        DEFAULTS.put("name-usage", "&b[服务器娘]&c指令正确用法: &ename save|look");
        DEFAULTS.put("name-look-empty", "&b[服务器娘]&e目前没有记录到尝试连接的玩家");
        DEFAULTS.put("name-look-entry", "&b[服务器娘]&e%player%&7: &f%time%");
        DEFAULTS.put("name-save-success", "&b[服务器娘]&a已把当前记录导出到 logs 目录");

        DEFAULTS.put("motd-empty", "<red>TorosamyBungeeTool: 未找到可用的 MOTD 配置");
    }

    private static volatile Map<String, String> messages = DEFAULTS;

    private MessageManager() {
    }

    /**
     * 读取 messages 段, 缺失的键回退到内置默认文本.
     */
    public static void load(Configuration configuration) {
        Map<String, String> loaded = new HashMap<>(DEFAULTS);

        Configuration section = configuration == null ? null : configuration.getSection(SECTION);

        if (section != null) {
            for (String key : section.getKeys()) {
                String value = section.getString(key);

                if (value != null) {
                    loaded.put(key, value);
                }
            }
        }

        messages = loaded;
    }

    /**
     * @return 原始文本, 未配置时返回内置默认文本
     */
    public static String get(String key) {
        return messages.getOrDefault(key, key);
    }

    /**
     * 替换 %key% 占位符并转换 &amp; 与 § 颜色代码.
     *
     * @param placeholders 成对传入的占位符名与值, 例如 "player", player.getName()
     */
    public static String format(String key, Object... placeholders) {
        String result = get(key);

        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            result = result.replace("%" + placeholders[i] + "%", String.valueOf(placeholders[i + 1]));
        }

        return ChatColor.translateAlternateColorCodes('&', result);
    }

    public static void send(CommandSender sender, String key, Object... placeholders) {
        TorosamyBungeeTool.sendMessage(sender, format(key, placeholders));
    }
}
