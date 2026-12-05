package com.devon.chat.service;

import com.devon.chat.entity.WebSocketSession;

public interface WebSocketSessionService {
    WebSocketSession create(WebSocketSession webSocketSession);
    void deleteBySocketSessionId(String socketSessionId);
}
