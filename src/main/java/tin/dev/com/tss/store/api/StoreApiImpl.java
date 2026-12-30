package tin.dev.com.tss.store.api;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.store.api.dto.StoreSummary;
import tin.dev.com.tss.store.repository.StoreRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StoreApiImpl implements StoreApi{
    IdentityApi identityApi;
    StoreRepository storeRepository;

    @Override
    public StoreSummary getCurrentStore(){
        String owner = identityApi.getCurrentUserId();
        return storeRepository.findByOwnerId(owner)
                .map(s -> new StoreSummary(s.getId(), owner))
                .orElseThrow(() -> new AppException(ErrorCode.STORE_NOT_EXISTED));
    }
}
