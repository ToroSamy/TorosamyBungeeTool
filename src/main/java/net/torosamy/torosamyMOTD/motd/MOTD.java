package net.torosamy.torosamyMOTD.motd;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.md_5.bungee.api.ChatColor; // 引入 BungeeCord 的颜色类
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.config.Configuration;
import net.torosamy.torosamyMOTD.TorosamyMOTD;
import net.torosamy.torosamyMOTD.api.TorosamyMotdAPI;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MOTD {
    private static final Pattern HEX_PATTERN = Pattern.compile("#([a-fA-F0-9]{6})");
    
    private final Favicon favicon;

    private final Component info;

    private final List<String> sample = new ArrayList<>();
    
    private final String version;
    
    private final Integer max;
    
    private final Integer online;
    
    private static final Component DEFAULT_INFO = MiniMessage.miniMessage().deserialize("<red> test1");
    
    public MOTD(Configuration config) {
        this.favicon = generateFavicon(config);
        
        this.max = config.getInt("max", -1);
        
        this.online = config.getInt("online", -1);

        this.version = serialize(config.getString("version", null));
        

        config.getStringList("sample").forEach(it-> 
                sample.add(it.replace("&", "§"))
        );

        String topLine = serialize(config.getString("info-top-line"));

        String bottomLine = serialize(config.getString("info-bottom-line"));

        if (topLine == null && bottomLine == null) {
            this.info = DEFAULT_INFO;
            return;
        }
        
        if (topLine == null) {
            this.info = MiniMessage.miniMessage().deserialize("\n"+bottomLine);
            return;
        }

        if (bottomLine == null) {
            this.info = MiniMessage.miniMessage().deserialize(topLine);
            return;
        }
        
        this.info = MiniMessage.miniMessage().deserialize(topLine + "\n" +bottomLine);
    }

    public Favicon getFavicon() {
        return favicon;
    }

    public Component getInfo() {
        return info;
    }

    public static String serialize(String message) {
        if (message == null) {
            return null;
        }
        
        return message.replaceAll("&", "§")
                .replaceAll("§0", "<black>")
                .replaceAll("§1", "<dark_blue>")
                .replaceAll("§2", "<dark_green>")
                .replaceAll("§3", "<dark_aqua>")
                .replaceAll("§4", "<dark_red>")
                .replaceAll("§5", "<dark_purple>")
                .replaceAll("§6", "<gold>")
                .replaceAll("§7", "<gray>")
                .replaceAll("§8", "<dark_gray>")
                .replaceAll("§9", "<blue>")
                .replaceAll("§a", "<green>")
                .replaceAll("§b", "<aqua>")
                .replaceAll("§c", "<red>")
                .replaceAll("§d", "<light_purple>")
                .replaceAll("§e", "<yellow>")
                .replaceAll("§f", "<white>")
                .replaceAll("§k", "<obfuscated>")
                .replaceAll("§l", "<b>")
                .replaceAll("§m", "<strikethrough>")
                .replaceAll("§n", "<u>")
                .replaceAll("§o", "<i>")
                .replaceAll("§r", "<reset>");
    }

    public static Favicon generateFavicon(Configuration config) {
        if (config == null) {
            return null;
        }

        String fileName = config.getString("image");

        if (fileName == null || fileName.isEmpty()) {
            return null;
        }

        String folderName = TorosamyMOTD.getInstance().getDataFolder() + File.separator + "favicon";

        File directory = new File(folderName);

        if (!directory.exists()) {
            directory.mkdirs();
            return null;
        }

        File iconFile = new File(directory, fileName);

        if (!iconFile.exists()) {
            return null;
        }

        try {
            BufferedImage image = ImageIO.read(iconFile);

            if (image.getWidth() != 64 || image.getHeight() != 64) {
                return null;
            }
            return Favicon.create(image);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<String> getSample() {
        return sample;
    }

    public String getVersion() {
        return version;
    }

    public Integer getMax() {
        return max;
    }

    public Integer getOnline() {
        return online;
    }
}