package tin.dev.com.tss.store.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.IdentityApi;
import tin.dev.com.tss.store.dto.response.StoreProductResponse;
import tin.dev.com.tss.store.dto.response.StoreSummaryResponse;
import tin.dev.com.tss.store.entity.StoreInventory;
import tin.dev.com.tss.store.repository.StoreInventoryRepository;
import tin.dev.com.tss.store.repository.StoreRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StoreCatalogService {
    StoreRepository storeRepository;
    StoreInventoryRepository inventoryRepository;
    IdentityApi identityApi;

    @Transactional(readOnly = true)
    public StoreSummaryResponse myStore(){
        var userId = identityApi.getCurrentUserId();
        var store = storeRepository.findByOwnerId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.STORE_NOT_EXISTED));

        return new StoreSummaryResponse(store.getId(), store.getStoreName());
    }

    @Transactional(readOnly = true)
    public List<StoreProductResponse> listProducts(String storeId){
        if(!storeRepository.existsById(storeId)) throw new AppException(ErrorCode.STORE_NOT_EXISTED);

        return inventoryRepository.findByStore_Id(storeId).stream()
                .map(this::toResponse)
                .sorted(Comparator.comparing(StoreProductResponse::sku))
                .toList();
    }

    private StoreProductResponse toResponse(StoreInventory inventory){

    }

}
