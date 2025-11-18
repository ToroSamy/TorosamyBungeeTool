package net.torosamy.torosamyMOTD.api;

import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;
import net.torosamy.torosamyMOTD.TorosamyMOTD;
import net.torosamy.torosamyMOTD.listener.ProxyListener;
import net.torosamy.torosamyMOTD.motd.MOTD;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TorosamyMotdAPI {
    private final static List<MOTD> MOTDS = new ArrayList<>();
    
    private final static Random RANDOM = new Random();
    
    public static MOTD getRandomMOTD() {
        if (MOTDS.isEmpty()) {
            return null;
        }
        
        int result = RANDOM.nextInt(MOTDS.size());
        return MOTDS.get(result);
    }
    
    public static int motdAmount() {
        return MOTDS.size();
    }
    
    private static boolean saveResource() {
        File folder = TorosamyMOTD.getInstance().getDataFolder();
        
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File file = new File(folder, "config.yml");

        if (file.exists()) {
            return false;
        }
        
        try(InputStream inputStream = TorosamyMOTD.getInstance().getResourceAsStream("config.yml")) {
            Files.copy(inputStream, file.toPath());
        }catch (IOException exception) {
            exception.printStackTrace();
        }
        
        return true;
    }

    public static void savePlayerNames() {
        File logsDir = new File(TorosamyMOTD.getInstance().getDataFolder(), "logs");
        
        synchronized (ProxyListener.connectPlayer) {
            if (ProxyListener.connectPlayer.isEmpty()) {
                return;
            }

            List<String> result = new ArrayList<>();
            
            ProxyListener.connectPlayer.forEach((name, time)-> result.add(name + ":" + time));
            
            try {
                Files.write(
                        new File(logsDir, UUID.randomUUID() + ".log").toPath(),
                        result,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING
                );
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    public static void loadConfig() {
        saveResource();
        MOTDS.clear();
        File file = new File(TorosamyMOTD.getInstance().getDataFolder(), "config.yml");

        try {
            Configuration configuration = ConfigurationProvider.getProvider(YamlConfiguration.class).load(file);
            Configuration motdsSection = configuration.getSection("motds");
            if (motdsSection == null) {
                return;
            }

            for (String key : motdsSection.getKeys()) {
                Configuration section = motdsSection.getSection(key);
                MOTDS.add(new MOTD(section));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
