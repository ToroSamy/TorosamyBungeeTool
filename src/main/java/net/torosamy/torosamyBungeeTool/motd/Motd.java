package net.torosamy.torosamyBungeeTool.motd;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.config.Configuration;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class Motd {
    private static final String LEGACY_CHARS = "0123456789abcdefklmnor";

    private static final Map<Character, String> LEGACY_TAGS = new HashMap<>();

    static {
        String[] tags = {
                "<black>", "<dark_blue>", "<dark_green>", "<dark_aqua>",
                "<dark_red>", "<dark_purple>", "<gold>", "<gray>",
                "<dark_gray>", "<blue>", "<green>", "<aqua>",
                "<red>", "<light_purple>", "<yellow>", "<white>",
                "<obfuscated>", "<b>", "<strikethrough>", "<u>",
                "<i>", "<reset>"
        };

        for (int i = 0; i < LEGACY_CHARS.length(); i++) {
            LEGACY_TAGS.put(LEGACY_CHARS.charAt(i), tags[i]);
        }
    }

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final Favicon favicon;

    private final Component info;

    private final List<String> sample = new ArrayList<>();

    private final String version;

    private final int max;

    private final int minOnline;
    private final int maxOnline;

    public Motd(Configuration config) {
        this.favicon = generateFavicon(config);

        this.max = config.getInt("max", -1);

        this.minOnline = config.getInt("min-online", -1);
        this.maxOnline = config.getInt("max-online", -1);

        // version 会作为纯文本显示在服务器列表中, 不能转换成 MiniMessage 标签
        this.version = ChatColor.translateAlternateColorCodes('&', config.getString("version", ""));

        config.getStringList("sample").forEach(it ->
                sample.add(ChatColor.translateAlternateColorCodes('&', it))
        );

        String topLine = blankToNull(legacyToMiniMessage(config.getString("info-top-line", null)));

        String bottomLine = blankToNull(legacyToMiniMessage(config.getString("info-bottom-line", null)));

        if (topLine == null && bottomLine == null) {
            this.info = deserialize(legacyToMiniMessage(ConfigManager.messages_motdEmpty()));
            return;
        }

        if (topLine == null) {
            this.info = deserialize("\n" + bottomLine);
            return;
        }

        if (bottomLine == null) {
            this.info = deserialize(topLine);
            return;
        }

        this.info = deserialize(topLine + "\n" + bottomLine);
    }

    private static Component deserialize(String message) {
        try {
            return MINI_MESSAGE.deserialize(message);
        } catch (RuntimeException exception) {
            MessageUtils.WARNING(ConfigManager.messages_logMotdParseFailed()
                    .replace("%message%", message), exception);
            return MINI_MESSAGE.deserialize(MINI_MESSAGE.escapeTags(message));
        }
    }

    private static String blankToNull(String message) {
        return message == null || message.isBlank() ? null : message;
    }

    public Favicon getFavicon() {
        return favicon;
    }

    public Component getInfo() {
        return info;
    }

    /**
     * 将 &amp; / § 传统颜色代码转换为 MiniMessage 标签, 其余文本保持不变.
     */
    public static String legacyToMiniMessage(String message) {
        if (message == null) {
            return null;
        }

        StringBuilder builder = new StringBuilder(message.length());

        for (int i = 0; i < message.length(); i++) {
            char current = message.charAt(i);

            if ((current == '&' || current == ChatColor.COLOR_CHAR) && i + 1 < message.length()) {
                String tag = LEGACY_TAGS.get(Character.toLowerCase(message.charAt(i + 1)));

                if (tag != null) {
                    builder.append(tag);
                    i++;
                    continue;
                }
            }

            builder.append(current);
        }

        return builder.toString();
    }

    public static Favicon generateFavicon(Configuration config) {
        if (config == null) {
            return null;
        }

        String fileName = config.getString("image");

        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        File directory = new File(TorosamyBungeeTool.getInstance().getDataFolder(), "favicon");

        if (!directory.exists() && !directory.mkdirs()) {
            MessageUtils.WARNING(ConfigManager.messages_logMotdFaviconFolderFailed()
                    .replace("%path%", directory.getAbsolutePath()));
            return null;
        }

        File iconFile = new File(directory, fileName);

        if (!iconFile.exists()) {
            MessageUtils.WARNING(ConfigManager.messages_logMotdFaviconMissing()
                    .replace("%path%", iconFile.getAbsolutePath()));
            return null;
        }

        try {
            BufferedImage image = ImageIO.read(iconFile);

            if (image == null) {
                MessageUtils.WARNING(ConfigManager.messages_logMotdFaviconInvalid()
                        .replace("%file%", iconFile.getName()));
                return null;
            }

            if (image.getWidth() != 64 || image.getHeight() != 64) {
                MessageUtils.WARNING(ConfigManager.messages_logMotdFaviconSize()
                        .replace("%file%", iconFile.getName())
                        .replace("%width%", String.valueOf(image.getWidth()))
                        .replace("%height%", String.valueOf(image.getHeight())));
                return null;
            }

            return Favicon.create(image);
        } catch (Exception exception) {
            MessageUtils.WARNING(ConfigManager.messages_logMotdFaviconLoadFailed()
                    .replace("%file%", iconFile.getName()), exception);
            return null;
        }
    }

    public List<String> getSample() {
        return Collections.unmodifiableList(sample);
    }

    public String getVersion() {
        return version;
    }

    public int getMax() {
        return max;
    }

    public int getOnline() {
        if (minOnline < 0 || maxOnline < 0) {
            return -1;
        }

        if (maxOnline < minOnline) {
            return -1;
        }

        return ThreadLocalRandom.current().nextInt(minOnline, maxOnline + 1);
    }

    public int getMinOnline() {
        return minOnline;
    }

    public int getMaxOnline() {
        return maxOnline;
    }
}
