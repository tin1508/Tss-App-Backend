package tin.dev.com.tss.product.api;

import java.util.Collection;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.category.api.CategoryApi;
import tin.dev.com.tss.category.api.dto.CategorySummary;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.product.api.dto.ProductSummary;
import tin.dev.com.tss.product.internal.entity.Product;
import tin.dev.com.tss.product.internal.repository.ProductRepository;
import tin.dev.com.tss.store.api.StoreApi;

@Service
@RequiredArgsConstructor
public class ProductApiImpl implements ProductApi {

    private final ProductRepository productRepository;
    private final StoreApi storeApi;
    private final CategoryApi categoryApi;

    @Override
    @Transactional(readOnly = true)
    public ProductSummary getProductById(String productId) {
        var store = storeApi.getCurrentStore();
        var product = productRepository
                .findByIdAndStoreId(productId, store.id())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_EXISTED));
        categoryApi.requireAccessible(product.getCategoryId(), store.ownerId());
        return toSummary(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSummary> getProductsByIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }

        var store = storeApi.getCurrentStore();

        var categoryIds = categoryApi.getAccessibleCategories(store.ownerId()).stream()
                .map(CategorySummary::id)
                .toList();

        if (categoryIds.isEmpty()) {
            return List.of();
        }

        return productRepository.findByStoreIdAndIdInAndCategoryIdIn(store.id(), productIds, categoryIds).stream()
                .map(ProductApiImpl::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCategoryId(String categoryId) {
        return productRepository.existsByCategoryId(categoryId);
    }

    private static ProductSummary toSummary(Product p) {
        return new ProductSummary(
                p.getId(),
                p.getSku(),
                p.getProductName(),
                p.getCategoryId(),
                p.getUnit(),
                p.getDescription(),
                p.getImageUrl(),
                p.getSellingPrice());
    }
}
