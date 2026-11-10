package tin.dev.com.tss.identity.mapper;

import org.mapstruct.Mapper;

import tin.dev.com.tss.identity.dto.request.PermissionRequest;
import tin.dev.com.tss.identity.dto.response.PermissionResponse;
import tin.dev.com.tss.identity.entity.Permission;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
