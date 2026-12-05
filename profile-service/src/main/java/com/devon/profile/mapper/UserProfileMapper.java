package com.devon.profile.mapper;

import org.mapstruct.Mapper;

import com.devon.profile.dto.request.ProfileCreateRequest;
import com.devon.profile.dto.response.UserProfileResponse;
import com.devon.profile.entity.UserProfile;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {
    UserProfile toUserProfile(ProfileCreateRequest profileCreateRequest);

    UserProfileResponse toUserProfileResponse(UserProfile userProfile);
}
