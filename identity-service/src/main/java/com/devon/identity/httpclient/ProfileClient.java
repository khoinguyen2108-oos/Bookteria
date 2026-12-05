package com.devon.identity.httpclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.devon.identity.configuration.AuthenticationRequestInterceptor;
import com.devon.identity.dto.request.ProfileCreateRequest;
import com.devon.identity.dto.response.UserProfileResponse;

@FeignClient(
        name = "profile-service",
        url = "${api.services.profile}",
        configuration = {AuthenticationRequestInterceptor.class})
public interface ProfileClient {

    @PostMapping(value = "/internal/users", produces = MediaType.APPLICATION_JSON_VALUE)
    UserProfileResponse createProfile(@RequestBody ProfileCreateRequest profileCreateRequest);
}
