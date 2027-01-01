package tin.dev.com.tss.identity.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.dto.request.PermissionRequest;
import tin.dev.com.tss.identity.internal.entity.Permission;
import tin.dev.com.tss.identity.internal.mapper.PermissionMapperImpl;
import tin.dev.com.tss.identity.internal.repository.PermissionRepository;

class PermissionServiceTest {
    private final PermissionRepository repo = mock(PermissionRepository.class);
    private final PermissionService service = new PermissionService(repo, new PermissionMapperImpl());

    @Test
    void acceptsNewUppercasePermission() {
        when(repo.save(any(Permission.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.createPermission(new PermissionRequest("VIEW_REPORT", "Reports"));
        assertEquals("VIEW_REPORT", result.name());
        verify(repo).save(any(Permission.class));
    }

    @Test
    void rejectsMalformedPermission() {
        assertCode(ErrorCode.RBAC_INVALID, () -> service.createPermission(new PermissionRequest("bad name", null)));
        verifyNoInteractions(repo);
    }

    @Test
    void protectsRoleNamespace() {
        assertCode(ErrorCode.RBAC_RESERVED, () -> service.createPermission(new PermissionRequest("ROLE_SAMPLE", null)));
        verify(repo, never()).save(any());
    }

    @Test
    void cannotDeleteDefaultPermission() {
        assertCode(ErrorCode.RBAC_RESERVED, () -> service.deletePermission("VIEW_PRODUCT"));
        verifyNoInteractions(repo);
    }
}
