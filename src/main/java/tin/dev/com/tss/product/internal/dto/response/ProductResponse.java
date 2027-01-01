package tin.dev.com.tss.product.internal.dto.response;

import java.math.BigDecimal;

public record ProductResponse(
        String id,
        String sku,
        String productName,
        String barcode,
        BigDecimal costPrice,
        BigDecimal sellingPrice,
        Integer stockQuantity,
        String unit,
        String categoryId,
        String categoryName,
        String description,
        String imageUrl,
        java.util.List<String> packaging) {
    public ProductResponse {
        packaging = packaging == null ? java.util.List.of() : java.util.List.copyOf(packaging);
    }
}
