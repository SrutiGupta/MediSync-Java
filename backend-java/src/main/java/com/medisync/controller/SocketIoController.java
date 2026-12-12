package com.medisync.controller;

import io.socket.engineio.server.EngineIoServer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * Handles Socket.IO HTTP long-polling requests at {@code /socket.io/**}.
 */
@RestController
public class SocketIoController {

    private final EngineIoServer engineIoServer;

    public SocketIoController(EngineIoServer engineIoServer) {
        this.engineIoServer = engineIoServer;
    }

    @RequestMapping({"/socket.io", "/socket.io/**"})
    public void handleSocketIoRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        engineIoServer.handleRequest(request, response);
    }
}
