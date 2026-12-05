package com.devon.chat.controller;


import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import com.devon.chat.client.IdentityClient;
import com.devon.chat.dto.request.IntrospectRequest;
import com.devon.chat.entity.WebSocketSession;
import com.devon.chat.service.WebSocketSessionService;
import com.devon.chat.service.impl.IdentityService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class SocketHandler {

    SocketIOServer socketIOServer;
    IdentityService identityService;
    WebSocketSessionService webSocketSessionService;

    @OnConnect
    public void onConnect(com.corundumstudio.socketio.SocketIOClient client) {
        // Get Token from request param
        String token = client.getHandshakeData().getSingleUrlParam("token");
        log.info("Token received: {}", token);
        // Verify token
        var introspectResponse = identityService.introspect(IntrospectRequest.builder()
                .token(token)
                .build());
        if(!introspectResponse.isValid()) {
            log.error("Authentication failed for client: {}", client.getSessionId());
            client.disconnect();
        }else{
            log.info("Client connected: {}", client.getSessionId());
            WebSocketSession webSocketSession = WebSocketSession.builder()
                    .socketSessionId(client.getSessionId().toString())
                    .userId(introspectResponse.getUserId())
                    .createdAt(Instant.now())
                    .build();

            webSocketSession = webSocketSessionService.create(webSocketSession);
            log.info("WebSocketSession created with id: {}", webSocketSession.getId());
        }
    }

    @OnDisconnect
    public void onDisconnect(com.corundumstudio.socketio.SocketIOClient client) {
        log.info("Client disconnected: {}", client.getSessionId());
        webSocketSessionService.deleteBySocketSessionId(client.getSessionId().toString());
    }

    @PostConstruct
    public void startServer() {
        socketIOServer.start();
        socketIOServer.addListeners(this);
        log.info("Socket server started");
    }

    @PreDestroy
    public void stopServer() {
        socketIOServer.stop();
        log.info("Socket server stopped");
    }
}
