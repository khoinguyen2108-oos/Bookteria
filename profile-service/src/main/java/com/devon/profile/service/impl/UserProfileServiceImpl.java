package com.devon.profile.service.impl;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.devon.profile.client.FileClient;
import com.devon.profile.dto.request.ProfileCreateRequest;
import com.devon.profile.dto.request.SearchUserRequest;
import com.devon.profile.dto.response.UserProfileResponse;
import com.devon.profile.entity.UserProfile;
import com.devon.profile.exception.AppException;
import com.devon.profile.exception.ErrorCode;
import com.devon.profile.mapper.UserProfileMapper;
import com.devon.profile.repository.UserProfileRepository;
import com.devon.profile.service.UserProfileService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {

    UserProfileRepository userProfileRepository;

    UserProfileMapper userProfileMapper;

    FileClient fileClient;

    @Override
    public UserProfileResponse createProfile(ProfileCreateRequest profileCreateRequest) {
        UserProfile userProfile = userProfileMapper.toUserProfile(profileCreateRequest);
        userProfile = userProfileRepository.save(userProfile);
        log.info(userProfile.toString());
        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Override
    public UserProfileResponse getUserProfile(String profileId) {
        UserProfile userProfile =
                userProfileRepository.findById(profileId).orElseThrow(() -> new RuntimeException("Profile not found"));
        log.info(userProfile.toString());
        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Override
    public UserProfileResponse getUserProfileByUserId(String userId) {
        UserProfile userProfile =
                userProfileRepository.findByUserId(userId).orElseThrow(() -> new RuntimeException("Profile not found"));
        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserProfileResponse> getUserProfiles() {
        var profiles = userProfileRepository.findAll();
        return profiles.stream().map(userProfileMapper::toUserProfileResponse).toList();
    }

    @Override
    public UserProfileResponse updateAvatar(MultipartFile file) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        var profile = userProfileRepository
                .findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        var fileResponse = fileClient.uploadMedia(file);
        profile.setAvatar(fileResponse.getResult().getUrl());
        return userProfileMapper.toUserProfileResponse(userProfileRepository.save(profile));
    }

    @Override
    public UserProfileResponse getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        var profile = userProfileRepository
                .findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return userProfileMapper.toUserProfileResponse(profile);
    }

    @Override
    public List<UserProfileResponse> search(SearchUserRequest searchUserRequest) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        List<UserProfile> userProfiles = userProfileRepository.findAllByUsernameLike(searchUserRequest.getKeyword());
        return userProfiles.stream()
                .filter(userProfile -> !userId.equals(userProfile.getUserId()))
                .map(userProfileMapper::toUserProfileResponse)
                .toList();
    }
}
