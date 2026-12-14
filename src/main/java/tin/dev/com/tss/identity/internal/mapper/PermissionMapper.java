package tin.dev.com.tss.identity.internal.mapper;

import org.mapstruct.Mapper;

import tin.dev.com.tss.identity.internal.dto.request.PermissionRequest;
import tin.dev.com.tss.identity.internal.dto.response.PermissionResponse;
import tin.dev.com.tss.identity.internal.entity.Permission;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
