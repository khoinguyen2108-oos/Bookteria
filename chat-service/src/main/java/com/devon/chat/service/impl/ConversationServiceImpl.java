package com.devon.chat.service.impl;

import com.devon.chat.client.ProfileClient;
import com.devon.chat.dto.request.ConversationRequest;
import com.devon.chat.dto.response.ConversationResponse;
import com.devon.chat.entity.Conversation;
import com.devon.chat.entity.ParticipantInfo;
import com.devon.chat.exception.AppException;
import com.devon.chat.exception.ErrorCode;
import com.devon.chat.mapper.ConversationMapper;
import com.devon.chat.repository.ConversationRepository;
import com.devon.chat.service.ConversationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationServiceImpl implements ConversationService {

    private static final Logger log = LoggerFactory.getLogger(ConversationServiceImpl.class);
    ProfileClient profileClient;
    ConversationRepository conversationRepository;
    ConversationMapper conversationMapper;


    @Override
    public ConversationResponse createConversation(ConversationRequest request) {
        // Get User Info
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        var userInfoResponse = profileClient.getProfile(userId);
        var participantInfoResponse = profileClient.getProfile(request.getParticipantIds().getFirst());
        if (Objects.isNull(userInfoResponse) || Objects.isNull(participantInfoResponse)) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        var userInfo = userInfoResponse.getResult();
        var participantInfo = participantInfoResponse.getResult();

        List<String> userIds = new ArrayList<>();
        userIds.add(userId);
        userIds.add(participantInfo.getUserId());
        var sortedIds = userIds.stream().sorted().toList();
        String userIdHash = String.join("_", sortedIds); //   idUserA_idUserB
        log.info(userIdHash);

        var conversation = conversationRepository.findByParticipantsHash(userIdHash).orElseGet(() -> {
            List<ParticipantInfo> participantInfos = List.of(ParticipantInfo.builder()
                            .userId(userInfo.getUserId())
                            .lastName(userInfo.getLastName())
                            .firstNam(userInfo.getLastName())
                            .avatar(userInfo.getAvatar())
                            .username(userInfo.getUsername())
                            .build()
                    , ParticipantInfo.builder()
                            .userId(participantInfo.getUserId())
                            .lastName(participantInfo.getLastName())
                            .firstNam(participantInfo.getLastName())
                            .avatar(participantInfo.getAvatar())
                            .username(participantInfo.getUsername())
                            .build());

            Conversation newConversation = Conversation.builder()
                    .type(request.getType())
                    .participantsHash(userIdHash)
                    .participants(participantInfos)
                    .createdDate(Instant.now())
                    .modifiedDate(Instant.now())
                    .build();
            return conversationRepository.save(newConversation);
        });

        return toConversationResponse(conversation);
    }

    @Override
    public List<ConversationResponse> getMyConversation() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Conversation> conversationList = conversationRepository.findAllByParticipantUserIdsContains(userId);
        return conversationList.stream().map(this::toConversationResponse).toList();
    }

    private ConversationResponse toConversationResponse(Conversation conversation) {
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();

        ConversationResponse conversationResponse = conversationMapper.toConversationResponse(conversation);

        // Set conversation name and avatar based on the other participant
        conversation.getParticipants().stream()
                .filter(participant -> !participant.getUserId().equals(currentUserId))
                .findFirst()
                .ifPresent(participant -> {
                    conversationResponse.setConversationName(participant.getUsername());
                    conversationResponse.setConversationAvatar(participant.getAvatar());
                });
        return conversationResponse;
    }

}
