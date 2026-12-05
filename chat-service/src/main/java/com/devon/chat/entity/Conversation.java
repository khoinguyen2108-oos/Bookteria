package com.devon.chat.entity;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Document(value = "conversation")
public class Conversation {
    @MongoId
    String id;

    String type; //Direct,Group

    @Indexed(unique = true)
    String participantsHash; // idUserA_idUserB

    List<ParticipantInfo> participants;

    Instant createdDate;

    Instant modifiedDate;

}
