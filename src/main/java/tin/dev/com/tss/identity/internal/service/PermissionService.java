package tin.dev.com.tss.identity.internal.service;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.constant.PredefinedPermission;
import tin.dev.com.tss.identity.internal.dto.request.PermissionRequest;
import tin.dev.com.tss.identity.internal.dto.response.PermissionResponse;
import tin.dev.com.tss.identity.internal.entity.Permission;
import tin.dev.com.tss.identity.internal.mapper.PermissionMapper;
import tin.dev.com.tss.identity.internal.repository.PermissionRepository;

@Service
@PreAuthorize("hasAuthority('MANAGE_PERMISSION')")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PermissionService {

    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;

    @Transactional
    public PermissionResponse createPermission(PermissionRequest request) {
        if(request.name() == null || request.name().matches("[A-Z][A-Z0-9_]{1,63}")){
            throw new AppException(ErrorCode.RBAC_INVALID);
        }

        if(request.name().startsWith("ROLE_") || PredefinedPermission.ALL.contains(request.name())
                || permissionRepository.existsById(request.name()))
            throw new AppException(ErrorCode.RBAC_RESERVED);
        Permission permission = permissionMapper.toPermission(request);

        return permissionMapper.toPermissionResponse(permissionRepository.save(permission));
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toPermissionResponse)
                .toList();
    }

    @Transactional
    public void deletePermission(String permission) {
        if(PredefinedPermission.ALL.contains(permission))
            throw new AppException(ErrorCode.RBAC_RESERVED);
        permissionRepository.deleteById(permission);
    }
}
