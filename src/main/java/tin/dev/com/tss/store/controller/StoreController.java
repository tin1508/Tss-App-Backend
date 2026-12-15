package tin.dev.com.tss.store.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.identity.internal.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.product.internal.dto.response.ProductResponse;
import tin.dev.com.tss.store.dto.request.StoreUpdateRequest;
import tin.dev.com.tss.common.response.ApiResponse;
import tin.dev.com.tss.store.dto.response.StoreProductResponse;
import tin.dev.com.tss.store.dto.response.StoreResponse;
import tin.dev.com.tss.store.dto.response.StoreSummaryResponse;
import tin.dev.com.tss.store.service.StoreCatalogService;
import tin.dev.com.tss.store.service.StoreService;

@Slf4j
@RestController
@RequestMapping("/stores")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StoreController {
    StoreService storeService;
    StoreCatalogService storeCatalogService;

    @GetMapping("/me")
    ApiResponse<StoreSummaryResponse> myStore(){
        return ApiResponse.<StoreSummaryResponse>builder()
                .result(storeCatalogService.myStore())
                .build();
    }

    @GetMapping("/{storeId}/products")
    ApiResponse<List<StoreProductResponse>> listProducts(@PathVariable String storeId){
        return ApiResponse.<List<StoreProductResponse>>builder()
                .result(storeCatalogService.listProducts(storeId))
                .build();
    }
    @PostMapping
    ApiResponse<StoreResponse> createStore(@RequestBody @Valid RegisterStoreOwnerRequest request) {
        return ApiResponse.<StoreResponse>builder()
                .result(storeService.createStore(request))
                .build();
    }

    @PutMapping("/{storeId}")
    ApiResponse<StoreResponse> updateStore(@PathVariable String storeId, @RequestBody StoreUpdateRequest request) {
        return ApiResponse.<StoreResponse>builder()
                .result(storeService.updateStore(storeId, request))
                .build();
    }

    @GetMapping("/{storeId}")
    ApiResponse<StoreResponse> getStore(@PathVariable String storeId) {
        return ApiResponse.<StoreResponse>builder()
                .result(storeService.getStore(storeId))
                .build();
    }

    @GetMapping
    ApiResponse<List<StoreResponse>> getStores() {
        return ApiResponse.<List<StoreResponse>>builder()
                .result(storeService.getStores())
                .build();
    }

    @DeleteMapping("/{storeId}")
    ApiResponse<String> deleteStore(@PathVariable String storeId) {
        storeService.deleteStore(storeId);
        return ApiResponse.<String>builder().result("Store has been deleted.").build();
    }
}
