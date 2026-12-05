package com.devon.chat.service.impl;


import com.devon.chat.client.IdentityClient;
import com.devon.chat.dto.request.IntrospectRequest;
import com.devon.chat.dto.response.IntrospectResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class IdentityService {

    IdentityClient identityClient;

    public IntrospectResponse introspect(IntrospectRequest request) {
        try{
            var result = identityClient.introspect(request).getResult();
            if (result == null) {
                return IntrospectResponse.builder()
                        .valid(false)
                        .build();
            }
            return result;
        }
        catch (Exception e) {
            log.error("Introspect failed: {}", e.getMessage(), e);
            return IntrospectResponse.builder()
                    .valid(false)
                    .build();
        }
    }
}
