package net.torosamy.torosamyBungeeTool.kick;

import net.md_5.bungee.config.Configuration;

/**
 * 踢出转送 (原 BungeeKick 插件) 的配置.
 */
public final class KickSettings {
    private static final KickSettings DISABLED = new KickSettings(false, "", false, "");

    private final boolean enabled;
    private final String serverName;
    private final boolean showKickMessage;
    private final String kickMessage;

    private KickSettings(boolean enabled, String serverName, boolean showKickMessage, String kickMessage) {
        this.enabled = enabled;
        this.serverName = serverName;
        this.showKickMessage = showKickMessage;
        this.kickMessage = kickMessage;
    }

    public static KickSettings disabled() {
        return DISABLED;
    }

    public static KickSettings from(Configuration section) {
        if (section == null) {
            return DISABLED;
        }

        String serverName = section.getString("server-name", "").trim();

        if (!section.getBoolean("enabled", true) || serverName.isEmpty()) {
            return DISABLED;
        }

        return new KickSettings(
                true,
                serverName,
                section.getBoolean("show-kick-message", true),
                section.getString("kick-message", "")
        );
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getServerName() {
        return serverName;
    }

    public boolean isShowKickMessage() {
        return showKickMessage;
    }

    public String getKickMessage() {
        return kickMessage;
    }
}
