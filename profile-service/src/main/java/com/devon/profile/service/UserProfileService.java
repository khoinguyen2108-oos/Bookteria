package com.devon.profile.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.devon.profile.dto.request.ProfileCreateRequest;
import com.devon.profile.dto.request.SearchUserRequest;
import com.devon.profile.dto.response.UserProfileResponse;

public interface UserProfileService {
    UserProfileResponse createProfile(ProfileCreateRequest profileCreateRequest);

    UserProfileResponse getUserProfile(String profileId);

    UserProfileResponse getUserProfileByUserId(String userId);

    List<UserProfileResponse> getUserProfiles();

    UserProfileResponse updateAvatar(MultipartFile file);

    UserProfileResponse getMyProfile();

    List<UserProfileResponse> search(SearchUserRequest searchUserRequest);
}
