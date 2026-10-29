package net.torosamy.torosamyBungeeTool.config;

import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;

/**
 * 负责数据目录准备以及 config.yml 的读写.
 */
public final class ConfigManager {
    public static final String FILE_NAME = "config.yml";

    private ConfigManager() {
    }

    /**
     * 读取配置, 首次运行时会生成默认配置.
     *
     * @return 永远不为 null, 读取失败时返回空配置
     */
    public static Configuration load(TorosamyBungeeTool plugin) {
        File file = saveDefault(plugin);

        try {
            return ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
        } catch (IOException | RuntimeException exception) {
            plugin.getLogger().log(Level.SEVERE, "读取配置文件 config.yml 失败, 将使用空配置", exception);
            return new Configuration();
        }
    }

    private static File saveDefault(TorosamyBungeeTool plugin) {
        File folder = plugin.getDataFolder();
        File file = new File(folder, FILE_NAME);

        if (file.exists()) {
            return file;
        }

        try (InputStream inputStream = plugin.getResourceAsStream(FILE_NAME)) {
            if (inputStream == null) {
                plugin.getLogger().severe("插件内缺少默认配置文件 " + FILE_NAME);
                return file;
            }

            Files.copy(inputStream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "保存默认配置文件失败", exception);
        }

        return file;
    }
}
