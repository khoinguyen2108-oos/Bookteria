package com.devon.chat.service;

import com.devon.chat.dto.request.ChatMessageRequest;
import com.devon.chat.dto.response.ChatMessageResponse;

import java.util.List;

public interface ChatMessageService {

    ChatMessageResponse create(ChatMessageRequest request);

    List<ChatMessageResponse> getMessages(String conversationId);
}
