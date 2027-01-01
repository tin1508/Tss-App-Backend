package tin.dev.com.tss.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.store.dto.response.StoreSummaryResponse;
import tin.dev.com.tss.store.entity.Store;
import tin.dev.com.tss.store.repository.StoreInventoryRepository;
import tin.dev.com.tss.store.repository.StoreRepository;

class StoreCatalogServiceTest {
    private final StoreRepository repo = mock(StoreRepository.class);
    private final IdentityApi identity = mock(IdentityApi.class);
    private final StoreCatalogService service =
            new StoreCatalogService(repo, mock(StoreInventoryRepository.class), identity);

    @Test
    void returnsCurrentOwnersStoreOnly() {
        when(identity.getCurrentUserId()).thenReturn("owner");
        when(repo.findByOwnerId("owner"))
                .thenReturn(
                        Optional.of(Store.builder().id("s").storeName("Shop").build()));
        assertEquals(new StoreSummaryResponse("s", "Shop"), service.myStore());
    }

    @Test
    void rejectsMissingStore() {
        when(identity.getCurrentUserId()).thenReturn("owner");
        assertCode(ErrorCode.STORE_NOT_EXISTED, service::myStore);
        verify(repo).findByOwnerId("owner");
    }
}
