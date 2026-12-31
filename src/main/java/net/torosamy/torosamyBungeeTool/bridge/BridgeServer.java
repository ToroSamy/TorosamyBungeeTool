package net.torosamy.torosamyBungeeTool.bridge;

import net.torosamy.torosamyBungeeTool.config.ConfigManager;
import net.torosamy.torosamyBungeeTool.utils.MessageUtils;
import org.java_websocket.WebSocket;
import org.java_websocket.drafts.Draft;
import org.java_websocket.exceptions.InvalidDataException;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.handshake.ServerHandshakeBuilder;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class BridgeServer extends WebSocketServer {
    private static BridgeServer instance;

    private final Map<WebSocket, RateWindow> rateWindows = new ConcurrentHashMap<>();
    private final Set<WebSocket> backendConnections = ConcurrentHashMap.newKeySet();
    private volatile boolean started;

    private BridgeServer() {
        super(new InetSocketAddress(ConfigManager.bridge_bind(), ConfigManager.bridge_port()));
        setReuseAddr(true);
        setConnectionLostTimeout(ConfigManager.bridge_pingIntervalSeconds());
    }

    public static synchronized BridgeServer getInstance() {
        if (instance == null) {
            instance = new BridgeServer();
        }
        return instance;
    }

    public void startBridge() {
        if (!ConfigManager.bridge_enabled() || started) {
            return;
        }

        String token = ConfigManager.bridge_token();
        if (token == null || token.isBlank()) {
            MessageUtils.WARNING(ConfigManager.messages_logBridgeTokenEmpty());
            return;
        }

        started = true;
        start();
    }

    public void stopBridge() {
        if (!ConfigManager.bridge_enabled() || !started) {
            return;
        }

        started = false;

        for (WebSocket conn : new ArrayList<>(getConnections())) {
            try {
                conn.close(1001, "server stopping");
            } catch (Exception ignored) {
            }
        }

        try {
            stop(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            MessageUtils.WARNING(ConfigManager.messages_logBridgeStopFailed()
                    .replace("%error%", String.valueOf(e.getMessage())));
        }
    }

    @Override
    public void onStart() {
        MessageUtils.INFO(ConfigManager.messages_logBridgeStarted()
                .replace("%address%", String.valueOf(getAddress())));
    }

    @Override
    public ServerHandshakeBuilder onWebsocketHandshakeReceivedAsServer(WebSocket conn, Draft draft, ClientHandshake request) throws InvalidDataException {
        if (!isAuthorized(request)) {
            MessageUtils.WARNING(ConfigManager.messages_logBridgeUnauthorized()
                    .replace("%address%", String.valueOf(conn.getRemoteSocketAddress())));
            throw new InvalidDataException(403, "unauthorized");
        }
        return super.onWebsocketHandshakeReceivedAsServer(conn, draft, request);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        if (!isAuthorized(handshake)) {
            conn.close(1008, "unauthorized");
            return;
        }

        if (isBackend(handshake)) {
            backendConnections.add(conn);
            MessageUtils.INFO(ConfigManager.messages_logBridgeBackendConnected()
                    .replace("%address%", String.valueOf(conn.getRemoteSocketAddress())));
            return;
        }

        List<WebSocket> others = new ArrayList<>();
        for (WebSocket other : getConnections()) {
            if (other != conn && other.isOpen() && !backendConnections.contains(other)) {
                others.add(other);
            }
        }
        while (!others.isEmpty() && others.size() >= ConfigManager.bridge_maxConnections()) {
            others.remove(0).close(1000, "replaced by new connection");
        }

        MessageUtils.INFO(ConfigManager.messages_logBridgeConnected()
                .replace("%address%", String.valueOf(conn.getRemoteSocketAddress())));
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        if (!conn.isOpen()) {
            return;
        }
        if (message == null || message.isBlank() || message.length() > ConfigManager.bridge_maxMessageBytes()) {
            conn.close(1009, "message too large");
            return;
        }

        if (backendConnections.contains(conn)) {
            sendToRobots(message);
            return;
        }

        if (!allowRequest(conn)) {
            conn.close(1008, "request rate limit exceeded");
            return;
        }
        sendToBackends(message);
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        rateWindows.remove(conn);
        boolean backend = backendConnections.remove(conn);
        if (backend) {
            MessageUtils.INFO(ConfigManager.messages_logBridgeBackendClosed()
                    .replace("%address%", String.valueOf(conn.getRemoteSocketAddress())));
            return;
        }
        MessageUtils.INFO(ConfigManager.messages_logBridgeClosed()
                .replace("%code%", String.valueOf(code))
                .replace("%reason%", reason == null ? "" : reason)
                .replace("%remote%", String.valueOf(remote)));
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        String address = conn == null ? "" : String.valueOf(conn.getRemoteSocketAddress());
        MessageUtils.WARNING(ConfigManager.messages_logBridgeError()
                .replace("%address%", address)
                .replace("%error%", String.valueOf(ex.getMessage())));
    }

    public int getClientCount() {
        int count = 0;
        for (WebSocket conn : getConnections()) {
            if (conn.isOpen()) {
                count++;
            }
        }
        return count;
    }

    public void sendRaw(String json) {
        sendToRobots(json);
    }

    private void sendToRobots(String json) {
        if (json == null || json.isBlank()) {
            return;
        }
        for (WebSocket conn : new ArrayList<>(getConnections())) {
            if (conn.isOpen() && !backendConnections.contains(conn)) {
                sendRaw(conn, json);
            }
        }
    }

    private void sendToBackends(String json) {
        if (json == null || json.isBlank()) {
            return;
        }
        for (WebSocket conn : backendConnections) {
            if (conn.isOpen()) {
                sendRaw(conn, json);
            }
        }
    }

    private static boolean isBackend(ClientHandshake handshake) {
        String role = handshake.getFieldValue("X-Bridge-Role");
        if (role == null) {
            role = handshake.getFieldValue("x-bridge-role");
        }
        return "backend".equalsIgnoreCase(role);
    }

    private boolean isAuthorized(ClientHandshake handshake) {
        String authorization = handshake.getFieldValue("Authorization");
        if (authorization == null) {
            authorization = handshake.getFieldValue("authorization");
        }
        if (authorization == null) {
            return false;
        }
        String expected = "Bearer " + ConfigManager.bridge_token();
        return MessageDigest.isEqual(
                authorization.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8)
        );
    }

    private boolean allowRequest(WebSocket conn) {
        int limit = ConfigManager.bridge_requestRateLimit();
        if (limit <= 0) {
            return true;
        }
        long now = System.currentTimeMillis();
        RateWindow window = rateWindows.computeIfAbsent(conn, key -> new RateWindow());
        synchronized (window) {
            if (now - window.start >= 1000L) {
                window.start = now;
                window.count = 0;
            }
            return ++window.count <= limit;
        }
    }

    private void sendRaw(WebSocket conn, String json) {
        try {
            conn.send(json);
        } catch (Exception e) {
            MessageUtils.WARNING(ConfigManager.messages_logBridgeSendFailed()
                    .replace("%error%", String.valueOf(e.getMessage())));
        }
    }

    private static final class RateWindow {
        private long start;
        private int count;
    }
}
