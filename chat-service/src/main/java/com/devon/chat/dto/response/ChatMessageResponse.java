package com.devon.chat.dto.response;


import com.devon.chat.entity.ParticipantInfo;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessageResponse {
    String id;
    String conversationId;
    boolean me; // Danh dấu xem tin nhắn này có phải của người dùng hiện tại hay không
    String message;
    ParticipantInfo sender;
    Instant createdDate;
}
