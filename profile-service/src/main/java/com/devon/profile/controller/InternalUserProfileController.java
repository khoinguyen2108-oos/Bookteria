package com.devon.profile.controller;

import org.springframework.web.bind.annotation.*;

import com.devon.profile.dto.ApiResponse;
import com.devon.profile.dto.request.ProfileCreateRequest;
import com.devon.profile.dto.response.UserProfileResponse;
import com.devon.profile.service.UserProfileService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InternalUserProfileController {

    UserProfileService userProfileService;

    @PostMapping("/internal/users")
    public ApiResponse<UserProfileResponse> createProfile(@RequestBody ProfileCreateRequest profileCreateRequest) {
        return ApiResponse.<UserProfileResponse>builder()
                .result(userProfileService.createProfile(profileCreateRequest))
                .build();
    }

    @GetMapping("/internal/users/{userId}")
    public ApiResponse<UserProfileResponse> getProfile(@PathVariable String userId) {
        return ApiResponse.<UserProfileResponse>builder()
                .result(userProfileService.getUserProfileByUserId(userId))
                .build();
    }
}
