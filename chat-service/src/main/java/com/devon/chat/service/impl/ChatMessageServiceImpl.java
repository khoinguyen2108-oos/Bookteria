package com.devon.chat.service.impl;

import com.corundumstudio.socketio.SocketIOServer;
import com.devon.chat.client.ProfileClient;
import com.devon.chat.dto.request.ChatMessageRequest;
import com.devon.chat.dto.response.ChatMessageResponse;
import com.devon.chat.entity.ChatMessage;
import com.devon.chat.entity.ParticipantInfo;
import com.devon.chat.entity.WebSocketSession;
import com.devon.chat.exception.AppException;
import com.devon.chat.exception.ErrorCode;
import com.devon.chat.mapper.ChatMessageMapper;
import com.devon.chat.repository.ChatMessageRepository;
import com.devon.chat.repository.ConversationRepository;
import com.devon.chat.repository.WebSocketSessionRepository;
import com.devon.chat.service.ChatMessageService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessageServiceImpl implements ChatMessageService {

    ConversationRepository conversationRepository;
    ProfileClient profileClient;
    ChatMessageRepository chatMessageRepository;
    ChatMessageMapper chatMessageMapper;
    SocketIOServer socketIOServer;
    WebSocketSessionRepository webSocketSessionRepository;
    ObjectMapper objectMapper;

    @Override
    public ChatMessageResponse create(ChatMessageRequest request) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        var conversation = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));

        conversation.getParticipants()
                .stream()
                .filter(participantInfo -> userId.equals(participantInfo.getUserId()))
                .findAny()
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));

        var userInfoResponse = profileClient.getProfile(userId);
        if(Objects.isNull(userInfoResponse)){
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        var userInfo = userInfoResponse.getResult();

        ChatMessage chatMessage = ChatMessage.builder()
                .conversationId(request.getConversationId())
                .message(request.getMessage())
                .sender(ParticipantInfo.builder()
                        .userId(userInfo.getUserId())
                        .firstNam(userInfo.getFirstName())
                        .lastName(userInfo.getLastName())
                        .username(userInfo.getUsername())
                        .avatar(userInfo.getAvatar())
                        .build())
                .createdDate(Instant.now())
                .build();

        chatMessage = chatMessageRepository.save(chatMessage);

        List<String> userIds = conversation.getParticipants().stream()
                .map(ParticipantInfo::getUserId)
                .toList();

        Map<String,WebSocketSession> socketSessionIds = webSocketSessionRepository.findAllByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(WebSocketSession::getSocketSessionId, Function.identity())); // user nằm trong conversation

        ChatMessageResponse chatMessageResponse = chatMessageMapper.toChatMessageResponse(chatMessage);
        // Publish the message to the socket server (if needed)
        socketIOServer.getAllClients().forEach(client -> {
            var webSocketSession = socketSessionIds.get(client.getSessionId().toString());
            if(webSocketSession != null){
                String message = null;
                try {
                    chatMessageResponse.setMe(userId.equals(webSocketSession.getUserId()));
                    message = objectMapper.writeValueAsString(chatMessageResponse);
                    client.sendEvent("message", message);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        return toChatMessageResponse(chatMessage);
    }

    @Override
    public List<ChatMessageResponse> getMessages(String conversationId) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        conversationRepository.findById(conversationId)
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND))
                .getParticipants()
                .stream()
                .filter(participantInfo -> userId.equals(participantInfo.getUserId()))
                .findAny()
                .orElseThrow(() -> new AppException(ErrorCode.CONVERSATION_NOT_FOUND));

        var chatMessages = chatMessageRepository.findAllByConversationIdOrderByCreatedDateDesc(conversationId);
        return chatMessages.stream().map(this::toChatMessageResponse).toList();
    }


    private ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        ChatMessageResponse chatMessageResponse = chatMessageMapper.toChatMessageResponse(chatMessage);

        chatMessageResponse.setMe(userId.equals(chatMessage.getSender().getUserId()));
        return chatMessageResponse;
    }
}
