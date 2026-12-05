package com.devon.chat.repository;

import com.devon.chat.entity.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends MongoRepository<Conversation, String> {

    Optional<Conversation> findByParticipantsHash(String participantsHash);


    @Query("{'participants.userId' : ?0}")
    List<Conversation> findAllByParticipantUserIdsContains(String userId);


}
