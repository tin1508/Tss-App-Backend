package tin.dev.com.tss.store.api;

import tin.dev.com.tss.store.api.dto.CreateStoreRequest;
import tin.dev.com.tss.store.api.dto.StoreSummary;

public interface StoreApi {
    void createForOwner(String ownerId, CreateStoreRequest request);

    StoreSummary getCurrentStore();

    java.util.List<String> listOwnerIds();

    java.util.Optional<StoreSummary> lockForOwner(String ownerId);
}
