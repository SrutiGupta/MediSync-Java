package com.medisync.config;

import io.socket.engineio.server.EngineIoServer;
import io.socket.engineio.server.EngineIoWebSocket;
import io.socket.engineio.server.utils.ParseQS;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bridges Spring WebSocket sessions at {@code /socket.io/} to {@link EngineIoServer}.
 */
public class EngineIoWebSocketHandler extends AbstractWebSocketHandler {

    private static final String ATTR_ENGINE_WS = "engineIoWebSocket";

    private final EngineIoServer engineIoServer;

    public EngineIoWebSocketHandler(EngineIoServer engineIoServer) {
        this.engineIoServer = engineIoServer;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        SpringEngineIoWebSocket engineWs = new SpringEngineIoWebSocket(session);
        session.getAttributes().put(ATTR_ENGINE_WS, engineWs);
        engineIoServer.handleWebSocket(engineWs);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        SpringEngineIoWebSocket engineWs = (SpringEngineIoWebSocket) session.getAttributes().get(ATTR_ENGINE_WS);
        if (engineWs != null) {
            engineWs.emit("message", message.getPayload());
        }
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) {
        SpringEngineIoWebSocket engineWs = (SpringEngineIoWebSocket) session.getAttributes().get(ATTR_ENGINE_WS);
        if (engineWs != null) {
            ByteBuffer payload = message.getPayload();
            byte[] bytes = new byte[payload.remaining()];
            payload.get(bytes);
            engineWs.emit("message", (Object) bytes);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        SpringEngineIoWebSocket engineWs = (SpringEngineIoWebSocket) session.getAttributes().get(ATTR_ENGINE_WS);
        if (engineWs != null) {
            engineWs.emit("error", "WebSocket transport error", exception.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        SpringEngineIoWebSocket engineWs = (SpringEngineIoWebSocket) session.getAttributes().get(ATTR_ENGINE_WS);
        if (engineWs != null) {
            engineWs.emit("close");
        }
    }

    private static final class SpringEngineIoWebSocket extends EngineIoWebSocket {

        private final WebSocketSession session;
        private final Map<String, String> query;
        private final Map<String, List<String>> headers;

        private SpringEngineIoWebSocket(WebSocketSession session) {
            this.session = session;
            URI uri = session.getUri();
            String rawQuery = uri != null ? uri.getRawQuery() : null;
            this.query = rawQuery != null ? ParseQS.decode(rawQuery) : new HashMap<>();
            this.headers = new HashMap<>(session.getHandshakeHeaders());
        }

        @Override
        public Map<String, String> getQuery() {
            return query;
        }

        @Override
        public Map<String, List<String>> getConnectionHeaders() {
            return headers;
        }

        @Override
        public void write(String message) throws IOException {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(message));
            }
        }

        @Override
        public void write(byte[] message) throws IOException {
            if (session.isOpen()) {
                session.sendMessage(new BinaryMessage(message));
            }
        }

        @Override
        public void close() {
            try {
                if (session.isOpen()) {
                    session.close();
                }
            } catch (IOException ignored) {
                // Connection already closed or closing.
            }
        }
    }
}
