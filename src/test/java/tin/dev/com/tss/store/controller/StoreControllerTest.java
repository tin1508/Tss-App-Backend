package tin.dev.com.tss.store.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.store.dto.response.StoreSummaryResponse;
import tin.dev.com.tss.store.service.StoreCatalogService;
import tin.dev.com.tss.store.service.StoreService;
import tin.dev.com.tss.testing.HttpChecks;

class StoreControllerTest {
    private final StoreService service = mock(StoreService.class);
    private final StoreCatalogService catalog = mock(StoreCatalogService.class);
    private final HttpChecks http = new HttpChecks(new StoreController(service, catalog));

    @Test
    void meUsesCurrentIdentity() throws Exception {
        when(catalog.myStore()).thenReturn(new StoreSummaryResponse("s", "Shop"));
        var result = http.call(get("/stores/me"), 200, "SUCCESS");
        assertEquals("s", result.path("id").asString());
        assertEquals("Shop", result.path("storeName").asString());
        verifyNoInteractions(service);
    }

    @Test
    void missingStoreReturnsNotFound() throws Exception {
        when(service.getStore("missing")).thenThrow(new AppException(ErrorCode.STORE_NOT_EXISTED));
        http.call(get("/stores/missing"), 404, "STORE_001");
    }

    @Test
    void deleteForwardsStoreId() throws Exception {
        http.call(delete("/stores/s"), 200, "SUCCESS");
        verify(service).deleteStore("s");
    }
}
