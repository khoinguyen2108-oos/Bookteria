package com.devon.chat.mapper;


import com.devon.chat.dto.response.ConversationResponse;
import com.devon.chat.entity.Conversation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ConversationMapper {

    ConversationResponse toConversationResponse(Conversation conversation);
}
