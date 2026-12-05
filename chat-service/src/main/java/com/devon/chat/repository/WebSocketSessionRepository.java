package com.devon.chat.repository;

import com.devon.chat.entity.WebSocketSession;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface WebSocketSessionRepository extends MongoRepository<WebSocketSession, String> {

    void deleteBySocketSessionId(String socketSessionId);

    List<WebSocketSession> findAllByUserIdIn(List<String> userIds);
}
