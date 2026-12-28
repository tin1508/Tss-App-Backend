package tin.dev.com.tss.identity.internal.service;

import java.util.HashSet;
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
import tin.dev.com.tss.identity.internal.constant.PredefinedRolePermission;
import tin.dev.com.tss.identity.internal.dto.request.RoleRequest;
import tin.dev.com.tss.identity.internal.dto.response.RoleResponse;
import tin.dev.com.tss.identity.internal.mapper.RoleMapper;
import tin.dev.com.tss.identity.internal.repository.PermissionRepository;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('MANAGE_ROLE')")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RoleService {

    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper;

    @Transactional
    public RoleResponse createRole(RoleRequest request) {
        if (request.name() == null || !request.name().matches("[A-Z][A-Z0-9_]{1,63}"))
            throw new AppException(ErrorCode.RBAC_INVALID);

        if (roleRepository.existsById(request.name())
                || PredefinedRolePermission.DEFAULTS.containsKey(request.name()))
            throw new AppException(ErrorCode.RBAC_RESERVED);

        if (request.permissions() == null || request.permissions().stream()
                .anyMatch(p -> p == null || p.isBlank()))
            throw new AppException(ErrorCode.RBAC_INVALID);
        var role = roleMapper.toRole(request);

        var permissions = permissionRepository.findAllById(request.permissions());
        if(permissions.size() != request.permissions().size())
            throw new AppException(ErrorCode.RBAC_INVALID);
        role.setPermissions(new HashSet<>(permissions));

        role = roleRepository.save(role);
        return roleMapper.toRoleResponse(role);
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> getAll() {
        return roleRepository.findAll().stream().map(roleMapper::toRoleResponse).toList();
    }

    @Transactional
    public void delete(String role) {
        if(PredefinedRolePermission.DEFAULTS.containsKey(role))
            throw new AppException(ErrorCode.RBAC_RESERVED);
        roleRepository.deleteById(role);
    }
}
