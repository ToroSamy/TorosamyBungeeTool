package net.torosamy.torosamyBungeeTool.motd;

import net.md_5.bungee.config.Configuration;
import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class MotdManager {
    private static final List<Motd> MOTDS = new ArrayList<>();

    private static final Random RANDOM = new Random();

    private MotdManager() {
    }

    public static Motd getRandomMotd() {
        synchronized (MOTDS) {
            if (MOTDS.isEmpty()) {
                return null;
            }

            return MOTDS.get(RANDOM.nextInt(MOTDS.size()));
        }
    }

    public static int amount() {
        synchronized (MOTDS) {
            return MOTDS.size();
        }
    }

    public static void load(Configuration motdsSection) {
        List<Motd> loaded = new ArrayList<>();

        if (motdsSection != null) {
            for (String key : motdsSection.getKeys()) {
                try {
                    Configuration section = motdsSection.getSection(key);

                    if (section == null) {
                        continue;
                    }

                    loaded.add(new Motd(section));
                } catch (Exception exception) {
                    MessageUtils.WARNING(ConfigManager.messages_logMotdLoadFailed()
                            .replace("%key%", key), exception);
                }
            }
        }

        synchronized (MOTDS) {
            MOTDS.clear();
            MOTDS.addAll(loaded);
        }

        if (loaded.isEmpty()) {
            MessageUtils.WARNING(ConfigManager.messages_logMotdEmptyConfig());
        }
    }
}
