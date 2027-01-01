package tin.dev.com.tss.store.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.store.api.dto.CreateStoreRequest;
import tin.dev.com.tss.store.entity.Store;
import tin.dev.com.tss.store.mapper.StoreMapperImpl;
import tin.dev.com.tss.store.repository.StoreRepository;

class StoreApiImplTest {
    @Test
    void registrationPersistsAllFieldsForNewOwnerWithoutRequiringLogin() {
        var stores = mock(StoreRepository.class);
        var identity = mock(IdentityApi.class);
        var api = new StoreApiImpl(new StoreMapperImpl(), identity, stores);
        var request = new CreateStoreRequest("Shop", "shop@example.org", "Hue", "8-18", "shop.png");

        api.createForOwner("owner", request);

        var captured = ArgumentCaptor.forClass(Store.class);
        verify(stores).save(captured.capture());
        var store = captured.getValue();
        assertEquals("owner", store.getOwnerId());
        assertEquals(request.storeName(), store.getStoreName());
        assertEquals(request.storeEmail(), store.getStoreEmail());
        assertEquals(request.location(), store.getLocation());
        assertEquals(request.businessHours(), store.getBusinessHours());
        assertEquals(request.storePicture(), store.getStorePicture());
        verifyNoInteractions(identity);
    }
}
