package tin.dev.com.tss.product.api;

import java.util.Collection;
import java.util.List;

import tin.dev.com.tss.product.api.dto.ProductSummary;

public interface ProductApi {
    ProductSummary getProductById(String productId);

    List<ProductSummary> getProductsByIds(Collection<String> productIds);

    boolean existsByCategoryId(String categoryId);
}
