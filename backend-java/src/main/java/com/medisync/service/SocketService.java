package com.medisync.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoServer;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Broadcasts real-time hospital events to clients in the {@code dashboardRoom} room.
 */
@Service
public class SocketService {

    private static final String DASHBOARD_ROOM = "dashboardRoom";

    private final SocketIoServer socketIoServer;
    private final ObjectMapper objectMapper;

    public SocketService(SocketIoServer socketIoServer, ObjectMapper objectMapper) {
        this.socketIoServer = socketIoServer;
        this.objectMapper = objectMapper;
    }

    public void emitToDashboard(String event) {
        rootNamespace().broadcast(DASHBOARD_ROOM, event);
    }

    public void emitToDashboard(String event, Object payload) {
        Map<String, Object> map = objectMapper.convertValue(payload, new TypeReference<>() {});
        rootNamespace().broadcast(DASHBOARD_ROOM, event, new JSONObject(map));
    }

    private SocketIoNamespace rootNamespace() {
        return socketIoServer.namespace("/");
    }
}
