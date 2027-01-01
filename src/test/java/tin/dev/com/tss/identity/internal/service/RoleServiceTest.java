package tin.dev.com.tss.identity.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.dto.request.RoleRequest;
import tin.dev.com.tss.identity.internal.entity.Permission;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.mapper.RoleMapperImpl;
import tin.dev.com.tss.identity.internal.repository.PermissionRepository;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;

class RoleServiceTest {
    private final RoleRepository roles = mock(RoleRepository.class);
    private final PermissionRepository permissions = mock(PermissionRepository.class);
    private final RoleService service = new RoleService(roles, permissions, new RoleMapperImpl());
    private final RoleRequest input = new RoleRequest("CASHIER", "Checkout", Set.of("VIEW_PRODUCT"));

    @Test
    void linksExistingPermissions() {
        var permission = Permission.builder().name("VIEW_PRODUCT").build();
        when(permissions.findAllById(input.permissions())).thenReturn(List.of(permission));
        when(roles.save(any(Role.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.createRole(input);
        assertEquals("CASHIER", result.name());
        assertEquals("VIEW_PRODUCT", result.permissions().iterator().next().name());
    }

    @Test
    void unknownPermissionsPreventSave() {
        assertCode(ErrorCode.RBAC_INVALID, () -> service.createRole(input));
        verify(roles, never()).save(any());
    }

    @Test
    void cannotDeleteOwnerRole() {
        assertCode(ErrorCode.RBAC_RESERVED, () -> service.delete("STORE_OWNER"));
        verifyNoInteractions(roles);
    }
}
