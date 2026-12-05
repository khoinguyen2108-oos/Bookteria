package com.devon.chat.mapper;


import com.devon.chat.dto.response.ChatMessageResponse;
import com.devon.chat.entity.ChatMessage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {
    ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage);
}
