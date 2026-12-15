package tin.dev.com.tss.product.api;


import tin.dev.com.tss.product.api.dto.ProductSummary;

import java.util.Collection;
import java.util.List;

public interface ProductApi {
    ProductSummary getProductById(String productId);
    List<ProductSummary> getProductsByIds(Collection<String> productIds);
}
