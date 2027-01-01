package tin.dev.com.tss.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.store.api.dto.CreateStoreRequest;
import tin.dev.com.tss.store.dto.request.StoreUpdateRequest;
import tin.dev.com.tss.store.entity.Store;
import tin.dev.com.tss.store.mapper.StoreMapperImpl;
import tin.dev.com.tss.store.repository.StoreRepository;

class StoreServiceTest {
    private final StoreRepository repo = mock(StoreRepository.class);
    private final IdentityApi identity = mock(IdentityApi.class);
    private final StoreService service = new StoreService(repo, new StoreMapperImpl(), identity);

    @Test
    void assignsOwnerFromIdentityApi() {
        when(identity.getCurrentUserId()).thenReturn("owner");
        when(repo.save(any(Store.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.createStore(new CreateStoreRequest("Shop", null, "Hue", null, null));
        assertEquals("Shop", result.storeName());
        verify(repo).save(argThat(s -> "owner".equals(s.getOwnerId()) && "Hue".equals(s.getLocation())));
    }

    @Test
    void partialUpdatePreservesUnspecifiedFields() {
        var store = Store.builder().storeName("Shop").location("Hue").build();
        when(repo.findById("s")).thenReturn(Optional.of(store));
        when(repo.save(store)).thenReturn(store);
        var result = service.updateStore("s", new StoreUpdateRequest("New", null, null));
        assertEquals("New", result.storeName());
        assertEquals("Hue", result.location());
    }

    @Test
    void updateMissingStoreDoesNotWrite() {
        assertCode(
                ErrorCode.STORE_NOT_EXISTED,
                () -> service.updateStore("missing", new StoreUpdateRequest(null, null, null)));
        verify(repo, never()).save(any());
    }
}
