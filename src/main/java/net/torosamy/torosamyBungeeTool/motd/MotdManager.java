package net.torosamy.torosamyBungeeTool.motd;

import net.md_5.bungee.config.Configuration;
import net.torosamy.torosamyBungeeTool.TorosamyBungeeTool;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;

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
                    TorosamyBungeeTool.getInstance().getLogger().log(
                            Level.WARNING, "加载 MOTD [" + key + "] 失败, 已跳过", exception
                    );
                }
            }
        }

        synchronized (MOTDS) {
            MOTDS.clear();
            MOTDS.addAll(loaded);
        }

        if (loaded.isEmpty()) {
            TorosamyBungeeTool.getInstance().getLogger().warning("未找到有效的 MOTD 配置, 请检查 config.yml 的 motds 段");
        }
    }
}
