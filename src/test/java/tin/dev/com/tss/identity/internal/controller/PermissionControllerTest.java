package tin.dev.com.tss.identity.internal.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.service.PermissionService;
import tin.dev.com.tss.testing.HttpChecks;

class PermissionControllerTest {
    private final PermissionService service = mock(PermissionService.class);
    private final HttpChecks http = new HttpChecks(new PermissionController(service));

    @Test
    void emptyCollectionReturnsArray() throws Exception {
        when(service.getAllPermissions()).thenReturn(List.of());
        var result = http.call(get("/permissions"), 200, "SUCCESS");
        assertTrue(result.isArray());
        assertEquals(0, result.size());
        verify(service).getAllPermissions();
    }

    @Test
    void deletingReservedNameReturnsConflict() throws Exception {
        doThrow(new AppException(ErrorCode.RBAC_RESERVED)).when(service).deletePermission("VIEW_PRODUCT");
        http.call(delete("/permissions/VIEW_PRODUCT"), 409, "RBAC_002");
    }
}
