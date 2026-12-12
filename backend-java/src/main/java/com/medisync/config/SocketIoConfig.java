package com.medisync.config;

import io.socket.engineio.server.EngineIoServer;
import io.socket.engineio.server.EngineIoServerOptions;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoServer;
import io.socket.socketio.server.SocketIoSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Configures an embedded Socket.IO v4 / Engine.IO v6 server on the same HTTP port
 * as Spring Boot ({@code /socket.io/**}), matching {@code backend/socket/socket.js}.
 */
@Configuration
@EnableWebSocket
public class SocketIoConfig implements WebSocketConfigurer {

    private static final Logger log = LoggerFactory.getLogger(SocketIoConfig.class);

    @Bean
    public EngineIoServer engineIoServer() {
        EngineIoServerOptions options = EngineIoServerOptions.newFromDefault();
        // Allow all origins for Socket.IO, matching `cors: { origin: "*" }` in socket.js.
        options.setAllowedCorsOrigins(null);
        return new EngineIoServer(options);
    }

    @Bean
    public SocketIoServer socketIoServer(EngineIoServer engineIoServer) {
        SocketIoServer server = new SocketIoServer(engineIoServer);
        SocketIoNamespace rootNamespace = server.namespace("/");

        rootNamespace.on("connection", args -> {
            SocketIoSocket socket = (SocketIoSocket) args[0];
            log.info("Client connected: {}", socket.getId());

            socket.on("joinDashboard", joinArgs -> {
                socket.joinRoom("dashboardRoom");
                log.info("User joined dashboard: {}", socket.getId());
            });

            socket.on("disconnect", disconnectArgs ->
                    log.info("Client disconnected: {}", socket.getId())
            );
        });

        return server;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new EngineIoWebSocketHandler(engineIoServer()), "/socket.io/", "/socket.io")
                .setAllowedOriginPatterns("*");
    }
}
