package net.torosamy.torosamyBungeeTool.motd;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.plugin.Plugin;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 定时 ping 各子服, 缓存子服在线人数总和 (包含子服的 ServerPlayer 假人).
 */
public final class BackendOnlineTracker {
    private static final long REFRESH_INTERVAL_SECONDS = 3L;
    private static final long REFRESH_TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(10);
    private static final long STALE_NANOS = TimeUnit.SECONDS.toNanos(60);

    private static final AtomicLong GENERATION = new AtomicLong();
    private static final AtomicBoolean REFRESHING = new AtomicBoolean();
    private static final AtomicLong REFRESH_STARTED_AT = new AtomicLong();
    private static final AtomicLong LAST_SUCCESS_AT = new AtomicLong();
    private static final Set<String> FAILED_SERVERS = ConcurrentHashMap.newKeySet();
    private static final Set<String> LOGGED_SUCCESS = ConcurrentHashMap.newKeySet();
    private static final Map<String, Integer> SERVER_ONLINE = new ConcurrentHashMap<>();
    private static volatile boolean available;
    private static volatile int online;

    private BackendOnlineTracker() {
    }

    public static void start(Plugin plugin) {
        plugin.getProxy().getScheduler().schedule(plugin, BackendOnlineTracker::refresh,
                0L, REFRESH_INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    public static boolean isAvailable() {
        return available;
    }

    public static int getOnline() {
        return online;
    }

    public static int getServerOnline(String serverName) {
        Integer value = SERVER_ONLINE.get(serverName);
        return value == null ? -1 : value;
    }

    private static void refresh() {
        Collection<ServerInfo> servers = new ArrayList<>(ProxyServer.getInstance().getServers().values());
        if (servers.isEmpty()) {
            GENERATION.incrementAndGet();
            REFRESHING.set(false);
            FAILED_SERVERS.clear();
            LOGGED_SUCCESS.clear();
            SERVER_ONLINE.clear();
            LAST_SUCCESS_AT.set(0L);
            available = false;
            online = 0;
            return;
        }

        long now = System.nanoTime();
        if (!REFRESHING.compareAndSet(false, true)
                && now - REFRESH_STARTED_AT.get() < REFRESH_TIMEOUT_NANOS) {
            return;
        }
        REFRESH_STARTED_AT.set(now);

        long generation = GENERATION.incrementAndGet();
        Set<String> currentServers = ConcurrentHashMap.newKeySet();
        Set<String> reported = ConcurrentHashMap.newKeySet();
        AtomicInteger remaining = new AtomicInteger(servers.size());

        for (ServerInfo server : servers) {
            String name = server.getName();
            currentServers.add(name);
            try {
                server.ping((ping, error) ->
                        handleResult(name, ping, error, generation, reported, remaining, currentServers));
            } catch (Throwable throwable) {
                handleResult(name, null, throwable, generation, reported, remaining, currentServers);
            }
        }
    }

    private static void handleResult(
            String name,
            ServerPing ping,
            Throwable error,
            long generation,
            Set<String> reported,
            AtomicInteger remaining,
            Set<String> currentServers
    ) {
        if (GENERATION.get() != generation) {
            return;
        }

        if (error == null && ping != null && ping.getPlayers() != null) {
            SERVER_ONLINE.put(name, ping.getPlayers().getOnline());
            LAST_SUCCESS_AT.set(System.nanoTime());
            if (FAILED_SERVERS.remove(name)) {
                MessageUtils.INFO("子服 " + name + " 状态 ping 已恢复正常");
            } else if (LOGGED_SUCCESS.add(name)) {
                MessageUtils.INFO("子服 " + name + " 状态 ping 已连通, 当前在线 "
                        + SERVER_ONLINE.get(name) + " 人");
            }
            recompute(currentServers);
        } else if (!reported.contains(name) && FAILED_SERVERS.add(name)) {
            String reason = error == null ? "没有返回有效的状态响应" : String.valueOf(error.getMessage());
            MessageUtils.WARNING("子服 " + name + " 状态 ping 失败: " + reason);
        }

        if (reported.add(name)) {
            if (remaining.decrementAndGet() == 0 && GENERATION.get() == generation) {
                recompute(currentServers);
                REFRESHING.set(false);
            }
        }
    }

    private static void recompute(Set<String> currentServers) {
        SERVER_ONLINE.keySet().removeIf(name -> !currentServers.contains(name));

        int total = 0;
        for (int value : SERVER_ONLINE.values()) {
            total += value;
        }
        online = total;
        available = !SERVER_ONLINE.isEmpty()
                && System.nanoTime() - LAST_SUCCESS_AT.get() <= STALE_NANOS;
    }
}
