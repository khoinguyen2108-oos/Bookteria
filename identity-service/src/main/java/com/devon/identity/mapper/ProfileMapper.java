package com.devon.identity.mapper;

import org.mapstruct.Mapper;

import com.devon.identity.dto.request.ProfileCreateRequest;
import com.devon.identity.dto.request.UserCreationRequest;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    ProfileCreateRequest toProfileCreateRequest(UserCreationRequest request);
}
