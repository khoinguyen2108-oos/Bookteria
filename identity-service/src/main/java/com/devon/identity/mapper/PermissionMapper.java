package com.devon.identity.mapper;

import org.mapstruct.Mapper;

import com.devon.identity.dto.request.PermissionRequest;
import com.devon.identity.dto.response.PermissionResponse;
import com.devon.identity.entity.Permission;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
