package tin.dev.com.tss.product.api;

import java.util.Collection;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.product.api.dto.ProductSummary;
import tin.dev.com.tss.product.internal.entity.Product;
import tin.dev.com.tss.product.internal.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class ProductApiImpl implements ProductApi {

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public ProductSummary getProductById(String productId) {
        return productRepository
                .findById(productId)
                .map(ProductApiImpl::toSummary)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_EXISTED));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSummary> getProductsByIds(Collection<String> productIds) {
        if (productIds == null || productIds.isEmpty()) return List.of();
        return productRepository.findAllById(productIds).stream()
                .map(ProductApiImpl::toSummary)
                .toList();
    }

    private static ProductSummary toSummary(Product p) {
        return new ProductSummary(
                p.getId(),
                p.getSku(),
                p.getProductName(),
                p.getCategoryId(),
                p.getUnit(),
                p.getDescription(),
                p.getImageUrl());
    }
}
