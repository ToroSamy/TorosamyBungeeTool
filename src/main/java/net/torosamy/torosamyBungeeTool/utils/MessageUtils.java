package net.torosamy.torosamyBungeeTool.utils;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;
import java.util.logging.Logger;

public class MessageUtils {
    public static void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(TextComponent.fromLegacy(ChatColor.translateAlternateColorCodes('&', message)));
    }

    public static void INFO(String message) {
        logger().log(Level.INFO, message);
    }

    public static void INFO(String message, @Nullable Throwable throwable) {
        logger().log(Level.INFO, message, throwable);
    }

    public static void WARNING(String message) {
        logger().log(Level.WARNING, message);
    }

    public static void WARNING(String message, @Nullable Throwable throwable) {
        logger().log(Level.WARNING, message, throwable);
    }

    public static void SEVERE(String message, @Nullable Throwable throwable) {
        logger().log(Level.SEVERE, message, throwable);
    }

    private static Logger logger() {
        return TorosamyBungeeTool.getInstance().getLogger();
    }
}