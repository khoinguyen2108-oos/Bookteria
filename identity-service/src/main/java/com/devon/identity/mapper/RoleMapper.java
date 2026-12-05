package com.devon.identity.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.devon.identity.dto.request.RoleRequest;
import com.devon.identity.dto.response.RoleResponse;
import com.devon.identity.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse toRoleResponse(Role role);
}
