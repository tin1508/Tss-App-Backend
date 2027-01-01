package tin.dev.com.tss.store.api;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.store.api.dto.CreateStoreRequest;
import tin.dev.com.tss.store.api.dto.StoreSummary;
import tin.dev.com.tss.store.repository.StoreRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StoreApiImpl implements StoreApi {
    tin.dev.com.tss.store.mapper.StoreMapper storeMapper;

    @Override
    @Transactional
    public void createForOwner(String ownerId, CreateStoreRequest request) {
        var store = storeMapper.toStore(request);
        store.setOwnerId(ownerId);
        storeRepository.save(store);
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public java.util.Optional<StoreSummary> lockForOwner(String ownerId) {
        return storeRepository.findLockedByOwnerId(ownerId).map(store -> new StoreSummary(store.getId(), ownerId));
    }

    IdentityApi identityApi;
    StoreRepository storeRepository;

    @Override
    public java.util.List<String> listOwnerIds() {
        return storeRepository.listOwnerIds();
    }

    @Override
    public StoreSummary getCurrentStore() {
        String owner = identityApi.getCurrentUserId();
        return storeRepository
                .findByOwnerId(owner)
                .map(s -> new StoreSummary(s.getId(), owner))
                .orElseThrow(() -> new AppException(ErrorCode.STORE_NOT_EXISTED));
    }
}
