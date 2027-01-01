package tin.dev.com.tss.product.internal.service;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.category.api.CategoryApi;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.common.response.PagedResponse;
import tin.dev.com.tss.product.internal.dto.request.ProductCreationRequest;
import tin.dev.com.tss.product.internal.dto.request.ProductUpdateRequest;
import tin.dev.com.tss.product.internal.dto.response.ProductListResponse;
import tin.dev.com.tss.product.internal.dto.response.ProductResponse;
import tin.dev.com.tss.product.internal.entity.Product;
import tin.dev.com.tss.product.internal.mapper.ProductMapper;
import tin.dev.com.tss.product.internal.repository.CatalogReader;
import tin.dev.com.tss.product.internal.repository.ProductRepository;
import tin.dev.com.tss.store.api.StockApi;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.StoreSummary;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductService {
    ProductRepository productRepository;
    CategoryApi categoryApi;
    StoreApi storeApi;
    StockApi stockApi;
    ProductMapper productMapper;
    CatalogReader reader;

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_PRODUCT') and hasAuthority('VIEW_INVENTORY') and hasAuthority('VIEW_CATEGORY')")
    public PagedResponse<ProductListResponse> getProducts(ProductQuery q) {
        var store = storeApi.getCurrentStore();
        if (!q.categoryId().isEmpty()) categoryApi.requireAccessible(q.categoryId(), store.ownerId());
        return reader.page(store.id(), store.ownerId(), q);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VIEW_PRODUCT') and hasAuthority('VIEW_INVENTORY') and hasAuthority('VIEW_CATEGORY')")
    public ProductResponse getProduct(String id) {
        return detail(storeApi.getCurrentStore(), id);
    }

    @Transactional
    @PreAuthorize("hasAuthority('CREATE_PRODUCT') and hasAuthority('UPDATE_INVENTORY')")
    public ProductResponse createProduct(ProductCreationRequest request) {
        var store = storeApi.getCurrentStore();
        categoryApi.requireAccessible(request.categoryId(), store.ownerId());
        if (productRepository.existsBySku(request.sku())) throw new AppException(ErrorCode.PRODUCT_SKU_EXISTED);
        if (request.barcode() != null && productRepository.existsByBarcode(request.barcode())) {
            throw new AppException(ErrorCode.PRODUCT_BARCODE_EXISTED);
        }

        var product = productMapper.toProduct(request);
        product.setStoreId(store.id());
        productRepository.saveAndFlush(product);
        stockApi.open(
                store.id(),
                product.getId(),
                product.getSellingPrice(),
                request.stockQuantity().intValueExact());
        return detail(store, product.getId());
    }

    @Transactional
    @PreAuthorize(
            "hasAuthority('UPDATE_PRODUCT') and hasAuthority('UPDATE_PRODUCT_PRICE') and hasAuthority('UPDATE_INVENTORY')")
    public ProductResponse updateProduct(String id, ProductUpdateRequest request) {
        var store = storeApi.getCurrentStore();
        var product = owned(store, id);
        if (request.categoryId() != null) {
            String target = request.categoryId().strip();
            if (target.isEmpty()) throw new IllegalArgumentException("categoryId");
            categoryApi.requireAccessible(target, store.ownerId());
            product.setCategoryId(target);
        }
        if (request.sku() != null) {
            String sku = request.sku().strip();
            if (!sku.equals(product.getSku()) && productRepository.existsBySku(sku))
                throw new AppException(ErrorCode.PRODUCT_SKU_EXISTED);
            product.setSku(sku);
        }
        if (request.barcode() != null) {
            String code = request.barcode();
            if (!code.isEmpty() && !code.equals(product.getBarcode()) && productRepository.existsByBarcode(code))
                throw new AppException(ErrorCode.PRODUCT_BARCODE_EXISTED);
            product.setBarcode(code.isEmpty() ? null : code);
        }
        if (request.productName() != null)
            product.setProductName(request.productName().strip());
        if (request.costPrice() != null) product.setCostPrice(new BigDecimal(request.costPrice()));
        if (request.sellingPrice() != null) product.setSellingPrice(new BigDecimal(request.sellingPrice()));
        if (product.getSellingPrice().scale() > 2 || product.getCostPrice().scale() > 2)
            throw new IllegalArgumentException("price");
        if (product.getSku() == null
                || product.getSku().isBlank()
                || product.getProductName() == null
                || product.getProductName().length() < 3
                || product.getCostPrice().signum() < 0
                || product.getSellingPrice().signum() <= 0) throw new IllegalArgumentException("product");
        product.setUpdatedAt(Instant.now());
        Integer qty = request.stockQuantity() == null ? null : Integer.valueOf(request.stockQuantity());
        productRepository.flush();
        stockApi.update(store.id(), id, product.getSellingPrice(), qty);
        return detail(store, id);
    }

    @Transactional
    @PreAuthorize("hasAuthority('DELETE_PRODUCT') and hasAuthority('UPDATE_INVENTORY')")
    public void deleteItem(String id) {
        var store = storeApi.getCurrentStore();
        var product = owned(store, id);
        stockApi.remove(store.id(), id);
        productRepository.delete(product);
    }

    private Product owned(StoreSummary store, String id) {
        return productRepository
                .findByIdAndStoreId(id, store.id())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_EXISTED));
    }

    private ProductResponse detail(StoreSummary store, String id) {
        return reader.detail(store.id(), store.ownerId(), id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_EXISTED));
    }
}
