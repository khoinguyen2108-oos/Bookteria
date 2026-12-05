package com.devon.chat.service;

import com.devon.chat.dto.request.ConversationRequest;
import com.devon.chat.dto.response.ConversationResponse;

import java.util.List;

public interface ConversationService {

    ConversationResponse createConversation(ConversationRequest request);

    List<ConversationResponse> getMyConversation();
}
