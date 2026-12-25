package tin.dev.com.tss.identity.internal.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import tin.dev.com.tss.identity.internal.dto.request.RoleRequest;
import tin.dev.com.tss.identity.internal.dto.response.RoleResponse;
import tin.dev.com.tss.identity.internal.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse toRoleResponse(Role role);
}
