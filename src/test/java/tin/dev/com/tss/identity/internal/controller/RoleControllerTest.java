package tin.dev.com.tss.identity.internal.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.service.RoleService;
import tin.dev.com.tss.testing.HttpChecks;

class RoleControllerTest {
    private final RoleService service = mock(RoleService.class);
    private final HttpChecks http = new HttpChecks(new RoleController(service));

    @Test
    void emptyCollectionReturnsArray() throws Exception {
        when(service.getAll()).thenReturn(List.of());
        var result = http.call(get("/roles"), 200, "SUCCESS");
        assertTrue(result.isArray());
        assertEquals(0, result.size());
        verify(service).getAll();
    }

    @Test
    void deletingReservedNameReturnsConflict() throws Exception {
        doThrow(new AppException(ErrorCode.RBAC_RESERVED)).when(service).delete("ADMIN");
        http.call(delete("/roles/ADMIN"), 409, "RBAC_002");
    }
}
