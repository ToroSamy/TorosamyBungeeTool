package net.torosamy.torosamyBungeeTool.joinfailure;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.config.Configuration;

/**
 * 进服失败统一提示的配置.
 */
public final class JoinFailureSettings {
    private static final JoinFailureSettings DISABLED = new JoinFailureSettings(false, "");

    private final boolean enabled;

    private final String message;

    private JoinFailureSettings(boolean enabled, String message) {
        this.enabled = enabled;
        this.message = message;
    }

    public static JoinFailureSettings disabled() {
        return DISABLED;
    }

    public static JoinFailureSettings from(Configuration section) {
        if (section == null) {
            return DISABLED;
        }

        String message = section.getString("message", "");

        if (!section.getBoolean("enabled", true) || message == null || message.isBlank()) {
            return DISABLED;
        }

        return new JoinFailureSettings(true, ChatColor.translateAlternateColorCodes('&', message));
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * @return 已经转换过颜色代码的提示文本
     */
    public String getMessage() {
        return message;
    }
}
