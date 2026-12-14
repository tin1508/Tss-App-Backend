package tin.dev.com.tss.product.api;


import tin.dev.com.tss.product.internal.dto.response.ProductResponse;

public interface ProductApi {
    ProductResponse getProductById(String productId);
}
